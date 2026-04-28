import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The only place where scheduler implementations are registered.
 * To add another algorithm, create a class that implements Scheduler,
 * then add it to this list. The GUI does not need to change.
 */
public final class SchedulerRegistry {
    private SchedulerRegistry() {
    }

    public static List<Scheduler> getSchedulers() {
        List<Scheduler> schedulers = new ArrayList<Scheduler>();
        schedulers.add(new FcfsScheduler());
        schedulers.add(new SjfScheduler());
        schedulers.add(new SrtfScheduler());
        schedulers.add(new RoundRobinScheduler());
        schedulers.add(new PriorityNonPreemptiveScheduler());
        schedulers.add(new PriorityPreemptiveScheduler(false, 5));
        schedulers.add(new PriorityPreemptiveScheduler(true, 5));
        return Collections.unmodifiableList(schedulers);
    }
}
