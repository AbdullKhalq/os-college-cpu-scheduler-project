/**
 * One visual segment in the Gantt chart.
 * processId = -1 is used for idle CPU time.
 */
public class GanttSegment {
    public static final int IDLE_PROCESS_ID = -1;

    private final int processId;
    private final String label;
    private final int startTime;
    private final int endTime;

    public GanttSegment(int processId, String label, int startTime, int endTime) {
        if (endTime < startTime) {
            throw new IllegalArgumentException("End time cannot be before start time.");
        }
        this.processId = processId;
        this.label = label;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getProcessId() {
        return processId;
    }

    public String getLabel() {
        return label;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public int getDuration() {
        return endTime - startTime;
    }
}
