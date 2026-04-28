import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SrtfScheduler extends AbstractScheduler {
    private static final Comparator<ProcessState> SRTF_ORDER = new Comparator<ProcessState>() {
        @Override
        public int compare(ProcessState a, ProcessState b) {
            int byRemaining = Integer.compare(a.getRemainingTime(), b.getRemainingTime());
            if (byRemaining != 0) return byRemaining;

            int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
            if (byArrival != 0) return byArrival;

            return Integer.compare(a.getPid(), b.getPid());
        }
    };

    @Override
    public String getName() {
        return "SRTF (Preemptive SJF)";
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
                if (best == null || SRTF_ORDER.compare(process, best) < 0) {
                    best = process;
                }
            }
        }
        return best;
    }
}
