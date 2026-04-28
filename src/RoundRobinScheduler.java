import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class RoundRobinScheduler extends AbstractScheduler {
    @Override
    public String getName() {
        return "Round Robin";
    }

    @Override
    public boolean requiresQuantum() {
        return true;
    }

    @Override
    public ScheduleResult schedule(List<ProcessInput> processes, int timeQuantum) {
        if (timeQuantum <= 0) {
            throw new IllegalArgumentException("Round Robin quantum must be greater than zero.");
        }

        List<ProcessState> states = copyProcesses(processes);
        List<GanttSegment> segments = new ArrayList<GanttSegment>();
        Queue<ProcessState> readyQueue = new ArrayDeque<ProcessState>();

        int time = 0;
        int nextIndex = 0;
        int completed = 0;

        while (completed < states.size()) {
            nextIndex = addArrivedProcesses(states, readyQueue, nextIndex, time);

            if (readyQueue.isEmpty()) {
                ProcessState next = states.get(nextIndex);
                addIdleSegment(segments, time, next.getArrivalTime());
                time = next.getArrivalTime();
                nextIndex = addArrivedProcesses(states, readyQueue, nextIndex, time);
            }

            ProcessState current = readyQueue.remove();
            current.markStartedIfNeeded(time);

            int start = time;
            int runTime = Math.min(timeQuantum, current.getRemainingTime());
            current.runFor(runTime);
            time += runTime;
            addProcessSegment(segments, current, start, time);

            nextIndex = addArrivedProcesses(states, readyQueue, nextIndex, time);

            if (current.isCompleted()) {
                current.markCompleted(time);
                completed++;
            } else {
                readyQueue.add(current);
            }
        }

        return buildResult(getName(), states, segments);
    }

    private int addArrivedProcesses(List<ProcessState> states,
                                    Queue<ProcessState> readyQueue,
                                    int startIndex,
                                    int time) {
        int index = startIndex;
        while (index < states.size() && states.get(index).getArrivalTime() <= time) {
            readyQueue.add(states.get(index));
            index++;
        }
        return index;
    }
}
