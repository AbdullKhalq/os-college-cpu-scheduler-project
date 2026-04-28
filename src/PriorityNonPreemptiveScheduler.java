import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PriorityNonPreemptiveScheduler extends AbstractScheduler {
    private static final Comparator<ProcessState> PRIORITY_ORDER = new Comparator<ProcessState>() {
        @Override
        public int compare(ProcessState a, ProcessState b) {
            int byPriority = Integer.compare(a.getPriority(), b.getPriority());
            if (byPriority != 0) return byPriority;

            int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
            if (byArrival != 0) return byArrival;

            return Integer.compare(a.getPid(), b.getPid());
        }
    };

    @Override
    public String getName() {
        return "Priority (Non-preemptive)";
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
            int start = time;
            time += selected.getBurstTime();
            selected.markCompleted(time);
            addProcessSegment(segments, selected, start, time);
        }

        return buildResult(getName(), states, segments);
    }

    private ProcessState findBestArrivedProcess(List<ProcessState> states, int time) {
        ProcessState best = null;
        for (ProcessState process : states) {
            if (!process.isCompleted() && process.getArrivalTime() <= time) {
                if (best == null || PRIORITY_ORDER.compare(process, best) < 0) {
                    best = process;
                }
            }
        }
        return best;
    }
}
