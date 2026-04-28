import java.util.ArrayList;
import java.util.List;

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

        int time = 0;
        while (!allCompleted(states)) {
            ProcessState selected = findBestArrivedProcess(states, time);

            if (selected == null) {
                int nextArrival = nextArrivalAfter(states, time);
                addIdleSegment(segments, time, nextArrival);
                time = nextArrival;
                continue;
            }

            selected.markStartedIfNeeded(time);
            addProcessSegment(segments, selected, time, time + 1);
            selected.runForOneUnit();
            time++;

            if (selected.isCompleted()) {
                selected.markCompleted(time);
            }
        }

        return buildResult(getName(), states, segments);
    }

    private ProcessState findBestArrivedProcess(List<ProcessState> states, int time) {
        ProcessState best = null;
        for (ProcessState process : states) {
            if (!process.isCompleted() && process.getArrivalTime() <= time) {
                if (best == null || compareByEffectivePriority(process, best, time) < 0) {
                    best = process;
                }
            }
        }
        return best;
    }

    /**
     * Lower priority value is treated as higher priority.
     * Aging gradually improves the effective priority of waiting processes.
     */
    private int effectivePriority(ProcessState process, int time) {
        if (!agingEnabled) {
            return process.getPriority();
        }
        int waitedTime = Math.max(0, time - process.getArrivalTime());
        return process.getPriority() - (waitedTime / agingInterval);
    }

    private int compareByEffectivePriority(ProcessState a, ProcessState b, int time) {
        int byPriority = Integer.compare(effectivePriority(a, time), effectivePriority(b, time));
        if (byPriority != 0) return byPriority;

        int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
        if (byArrival != 0) return byArrival;

        return Integer.compare(a.getPid(), b.getPid());
    }
}
