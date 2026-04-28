import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Complete algorithm output: process results, Gantt segments, and averages.
 */
public class ScheduleResult {
    private final String algorithmName;
    private final List<ProcessResult> processResults;
    private final List<GanttSegment> ganttSegments;

    public ScheduleResult(String algorithmName,
                          List<ProcessResult> processResults,
                          List<GanttSegment> ganttSegments) {
        this.algorithmName = algorithmName;
        this.processResults = Collections.unmodifiableList(new ArrayList<ProcessResult>(processResults));
        this.ganttSegments = Collections.unmodifiableList(new ArrayList<GanttSegment>(ganttSegments));
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public List<ProcessResult> getProcessResults() {
        return processResults;
    }

    public List<GanttSegment> getGanttSegments() {
        return ganttSegments;
    }

    public double getAverageWaitingTime() {
        if (processResults.isEmpty()) return 0.0;
        int total = 0;
        for (ProcessResult result : processResults) {
            total += result.getWaitingTime();
        }
        return total / (double) processResults.size();
    }

    public double getAverageTurnaroundTime() {
        if (processResults.isEmpty()) return 0.0;
        int total = 0;
        for (ProcessResult result : processResults) {
            total += result.getTurnaroundTime();
        }
        return total / (double) processResults.size();
    }

    public double getAverageResponseTime() {
        if (processResults.isEmpty()) return 0.0;
        int total = 0;
        for (ProcessResult result : processResults) {
            total += result.getResponseTime();
        }
        return total / (double) processResults.size();
    }
}
