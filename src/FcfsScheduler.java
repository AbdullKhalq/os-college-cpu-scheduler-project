import java.util.ArrayList;
import java.util.List;

public class FcfsScheduler extends AbstractScheduler {
    @Override
    public String getName() {
        return "FCFS";
    }

    @Override
    public ScheduleResult schedule(List<ProcessInput> processes, int timeQuantum) {
        List<ProcessState> states = copyProcesses(processes);
        List<GanttSegment> segments = new ArrayList<GanttSegment>();

        int time = 0;
        for (ProcessState process : states) {
            if (time < process.getArrivalTime()) {
                addIdleSegment(segments, time, process.getArrivalTime());
                time = process.getArrivalTime();
            }

            process.markStartedIfNeeded(time);
            int start = time;
            time += process.getBurstTime();
            process.markCompleted(time);
            addProcessSegment(segments, process, start, time);
        }

        return buildResult(getName(), states, segments);
    }
}
