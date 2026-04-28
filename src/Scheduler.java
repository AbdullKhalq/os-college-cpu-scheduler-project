import java.util.List;

/**
 * Common interface for all CPU scheduling algorithms.
 * The GUI depends only on this interface, not on individual algorithms.
 */
public interface Scheduler {
    String getName();

    /**
     * Only Round Robin needs a quantum.
     */
    boolean requiresQuantum();

    ScheduleResult schedule(List<ProcessInput> processes, int timeQuantum);
}
