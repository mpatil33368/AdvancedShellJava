import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class PriorityScheduler implements Scheduler {
    private JobManager jobs;
    private AtomicBoolean running = new AtomicBoolean(false);

    public PriorityScheduler(JobManager jobs) {
        this.jobs = jobs;
    }

    @Override
    public void start() {
        if (!running.compareAndSet(false, true)) { System.out.println("Priority scheduler already running"); return; }
        new Thread(this::runLoop, "priority-sched").start();
    }
    private void runLoop() {
        System.out.println("Priority Scheduler started (preemptive)");
        while (running.get()) {
            Collection<SimProcess> procs = jobs.getAllJobs();
            SimProcess highest = null;
            for (SimProcess p : procs) {
                if (p.getState()==SimProcess.State.TERMINATED) continue;
                if (highest==null || p.getPriority() > highest.getPriority()) highest = p;
            }
            if (highest != null) {
                System.out.printf("Running highest priority pid=%d (%s) pri=%d%n", highest.getPid(), highest.getName(), highest.getPriority());
                try { Thread.sleep(200); } catch (InterruptedException e) {}
            } else {
                try { Thread.sleep(200); } catch (InterruptedException e) {}
            }
        }
    }
    @Override
    public void stop() { running.set(false); }
}
