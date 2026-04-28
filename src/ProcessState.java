/**
 * Mutable copy used internally by scheduler algorithms.
 * The GUI never touches this class.
 */
public class ProcessState {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    private int remainingTime;
    private int completionTime = -1;
    private int firstStartTime = -1;

    public ProcessState(ProcessInput input) {
        this.pid = input.getPid();
        this.arrivalTime = input.getArrivalTime();
        this.burstTime = input.getBurstTime();
        this.priority = input.getPriority();
        this.remainingTime = input.getBurstTime();
    }

    public int getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public int getFirstStartTime() {
        return firstStartTime;
    }

    public boolean isCompleted() {
        return remainingTime == 0;
    }

    public void markStartedIfNeeded(int time) {
        if (firstStartTime == -1) {
            firstStartTime = time;
        }
    }

    public void runForOneUnit() {
        if (remainingTime <= 0) {
            throw new IllegalStateException("Process is already completed.");
        }
        remainingTime--;
    }

    public void runFor(int timeUnits) {
        if (timeUnits <= 0) {
            throw new IllegalArgumentException("Run time must be positive.");
        }
        if (timeUnits > remainingTime) {
            throw new IllegalArgumentException("Cannot run longer than remaining time.");
        }
        remainingTime -= timeUnits;
    }

    public void markCompleted(int time) {
        completionTime = time;
        remainingTime = 0;
    }

    public ProcessResult toResult() {
        int turnaroundTime = completionTime - arrivalTime;
        int waitingTime = turnaroundTime - burstTime;
        int responseTime = firstStartTime - arrivalTime;
        return new ProcessResult(
                pid,
                arrivalTime,
                burstTime,
                priority,
                completionTime,
                turnaroundTime,
                waitingTime,
                responseTime
        );
    }
}
