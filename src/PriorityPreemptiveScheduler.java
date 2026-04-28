import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PriorityPreemptiveScheduler extends AbstractScheduler {
    private final boolean agingEnabled;
    private final int agingInterval;

    public PriorityPreemptiveScheduler(boolean agingEnabled, int agingInterval) {
        this.agingEnabled = agingEnabled;
        this.agingInterval = agingInterval <= 0 ? 1 : agingInterval;
    }

    @Override
    public String getName() {
        if (agingEnabled) {
            return "Priority (Preemptive + Aging)";
        }
        return "Priority (Preemptive)";
    }

    @Override
    public ScheduleResult schedule(List<ProcessInput> processes, int timeQuantum) {
        List<ProcessState> states = copyProcesses(processes);
        List<GanttSegment> segments = new ArrayList<GanttSegment>();

        // Tracks how long each process has waited in the ready queue without running.
        // This is different from time - arrivalTime, because the running process should not age.
        Map<Integer, Integer> waitingAges = new HashMap<Integer, Integer>();
        for (ProcessState process : states) {
            waitingAges.put(process.getPid(), 0);
        }

        int time = 0;
        while (!allCompleted(states)) {
            ProcessState selected = findBestArrivedProcess(states, time, waitingAges);

            if (selected == null) {
                int nextArrival = nextArrivalAfter(states, time);
                addIdleSegment(segments, time, nextArrival);
                time = nextArrival;
                continue;
            }

            selected.markStartedIfNeeded(time);
            addProcessSegment(segments, selected, time, time + 1);
            selected.runForOneUnit();

            // Only processes that are ready but NOT running should age.
            // The process that got CPU time has its waiting age reset.
            if (agingEnabled) {
                updateWaitingAges(states, selected, time, waitingAges);
            }

            time++;

            if (selected.isCompleted()) {
                selected.markCompleted(time);
            }
        }

        return buildResult(getName(), states, segments);
    }

    private void updateWaitingAges(List<ProcessState> states,
                                   ProcessState selected,
                                   int time,
                                   Map<Integer, Integer> waitingAges) {
        for (ProcessState process : states) {
            if (process.isCompleted()) {
                waitingAges.put(process.getPid(), 0);
                continue;
            }

            if (process.getPid() == selected.getPid()) {
                waitingAges.put(process.getPid(), 0);
                continue;
            }

            if (process.getArrivalTime() <= time) {
                int currentAge = waitingAges.get(process.getPid());
                waitingAges.put(process.getPid(), currentAge + 1);
            }
        }
    }

    private ProcessState findBestArrivedProcess(List<ProcessState> states,
                                                int time,
                                                Map<Integer, Integer> waitingAges) {
        ProcessState best = null;
        for (ProcessState process : states) {
            if (!process.isCompleted() && process.getArrivalTime() <= time) {
                if (best == null || compareByEffectivePriority(process, best, waitingAges) < 0) {
                    best = process;
                }
            }
        }
        return best;
    }

    /**
     * Lower priority value is treated as higher priority.
     * With aging enabled, a waiting process gets a better effective priority
     * every agingInterval time units it spends waiting in the ready queue.
     */
    private int effectivePriority(ProcessState process, Map<Integer, Integer> waitingAges) {
        if (!agingEnabled) {
            return process.getPriority();
        }

        int waitedTime = waitingAges.get(process.getPid());
        int agingBonus = waitedTime / agingInterval;
        return process.getPriority() - agingBonus;
    }

    private int compareByEffectivePriority(ProcessState a,
                                           ProcessState b,
                                           Map<Integer, Integer> waitingAges) {
        int byPriority = Integer.compare(effectivePriority(a, waitingAges), effectivePriority(b, waitingAges));
        if (byPriority != 0) return byPriority;

        int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
        if (byArrival != 0) return byArrival;

        return Integer.compare(a.getPid(), b.getPid());
    }
}
