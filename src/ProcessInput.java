/**
 * Immutable process data entered by the user.
 * This class has no GUI code and no scheduling logic.
 */
public class ProcessInput {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    public ProcessInput(int pid, int arrivalTime, int burstTime, int priority) {
        if (pid <= 0) {
            throw new IllegalArgumentException("PID must be positive.");
        }
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("Arrival time cannot be negative.");
        }
        if (burstTime <= 0) {
            throw new IllegalArgumentException("Burst time must be greater than zero.");
        }
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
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

    /**
     * Lower number means higher priority.
     */
    public int getPriority() {
        return priority;
    }
}
