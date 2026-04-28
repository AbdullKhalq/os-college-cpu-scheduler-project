import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Shared helper code for scheduler implementations.
 */
public abstract class AbstractScheduler implements Scheduler {
    protected static final Comparator<ProcessState> BY_ARRIVAL_THEN_PID =
            new Comparator<ProcessState>() {
                @Override
                public int compare(ProcessState a, ProcessState b) {
                    int byArrival = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
                    if (byArrival != 0) return byArrival;
                    return Integer.compare(a.getPid(), b.getPid());
                }
            };

    @Override
    public boolean requiresQuantum() {
        return false;
    }

    @Override
    public String toString() {
        return getName();
    }

    protected List<ProcessState> copyProcesses(List<ProcessInput> processes) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("Please add at least one process.");
        }

        List<ProcessState> states = new ArrayList<ProcessState>();
        for (ProcessInput input : processes) {
            states.add(new ProcessState(input));
        }
        Collections.sort(states, BY_ARRIVAL_THEN_PID);
        return states;
    }

    protected void addSegment(List<GanttSegment> segments, int processId, String label, int start, int end) {
        if (end <= start) return;

        if (!segments.isEmpty()) {
            GanttSegment last = segments.get(segments.size() - 1);
            if (last.getProcessId() == processId && last.getEndTime() == start) {
                segments.set(
                        segments.size() - 1,
                        new GanttSegment(processId, label, last.getStartTime(), end)
                );
                return;
            }
        }
        segments.add(new GanttSegment(processId, label, start, end));
    }

    protected void addProcessSegment(List<GanttSegment> segments, ProcessState process, int start, int end) {
        addSegment(segments, process.getPid(), "P" + process.getPid(), start, end);
    }

    protected void addIdleSegment(List<GanttSegment> segments, int start, int end) {
        addSegment(segments, GanttSegment.IDLE_PROCESS_ID, "Idle", start, end);
    }

    protected ScheduleResult buildResult(String algorithmName,
                                         List<ProcessState> states,
                                         List<GanttSegment> segments) {
        List<ProcessState> sorted = new ArrayList<ProcessState>(states);
        Collections.sort(sorted, new Comparator<ProcessState>() {
            @Override
            public int compare(ProcessState a, ProcessState b) {
                return Integer.compare(a.getPid(), b.getPid());
            }
        });

        List<ProcessResult> results = new ArrayList<ProcessResult>();
        for (ProcessState state : sorted) {
            results.add(state.toResult());
        }
        return new ScheduleResult(algorithmName, results, segments);
    }

    protected boolean allCompleted(List<ProcessState> processes) {
        for (ProcessState process : processes) {
            if (!process.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    protected int nextArrivalAfter(List<ProcessState> processes, int time) {
        int next = Integer.MAX_VALUE;
        for (ProcessState process : processes) {
            if (!process.isCompleted()
                    && process.getArrivalTime() > time
                    && process.getArrivalTime() < next) {
                next = process.getArrivalTime();
            }
        }
        return next;
    }
}
