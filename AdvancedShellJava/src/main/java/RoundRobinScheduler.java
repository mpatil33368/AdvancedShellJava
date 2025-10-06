import java.util.*;
import java.util.concurrent.*;

public class RoundRobinScheduler implements Scheduler {
    private JobManager jobs;
    private volatile boolean running = false;
    private int quantumMs;
    private ScheduledExecutorService exec;

    public RoundRobinScheduler(JobManager jobs, int quantumMs) {
        this.jobs = jobs;
        this.quantumMs = quantumMs;
    }
    public void setQuantum(int q) { this.quantumMs = q; }

    @Override
    public void start() {
        if (running) { System.out.println("RR Scheduler already running"); return; }
        running = true;
        exec = Executors.newSingleThreadScheduledExecutor();
        exec.execute(this::runLoop);
    }
    private void runLoop() {
        System.out.println("RoundRobin Scheduler started (quantum="+quantumMs+"ms)");
        while (running) {
            Collection<SimProcess> processes = jobs.getAllJobs();
            for (SimProcess p : processes) {
                if (!running) break;
                if (p.getState() == SimProcess.State.TERMINATED) continue;
                System.out.printf("RR scheduling pid=%d name=%s%n", p.getPid(), p.getName());
                // Simulate running for a quantum
                try {
                    Thread.sleep(quantumMs);
                } catch (InterruptedException e){}
            }
            try { Thread.sleep(50); } catch (InterruptedException e){}
        }
    }
    @Override
    public void stop() {
        running = false;
        if (exec != null) exec.shutdownNow();
    }
}
