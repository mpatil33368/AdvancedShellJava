import java.util.concurrent.atomic.AtomicInteger;

public class SimProcess {
    private static final AtomicInteger PID_GEN = new AtomicInteger(1000);
    private int pid;
    private String name;
    private int durationMs;
    private volatile boolean killed = false;
    private Thread worker;
    private int priority = 1;
    private int jid = -1;

    public enum State { NEW, RUNNING, STOPPED, TERMINATED }
    private State state = State.NEW;

    public SimProcess(String name, int durationMs, int priority) {
        this.pid = PID_GEN.getAndIncrement();
        this.name = name;
        this.durationMs = durationMs;
        this.priority = priority;
    }

    public int getPid(){ return pid; }
    public String getName(){ return name; }
    public int getPriority(){ return priority; }
    public int getJid(){ return jid; }
    public void setJid(int jid){ this.jid = jid; }
    public State getState(){ return state; }

    public void start() {
        worker = new Thread(() -> {
            state = State.RUNNING;
            try {
                int elapsed = 0;
                while (elapsed < durationMs && !killed) {
                    Thread.sleep(100);
                    elapsed += 100;
                }
            } catch (InterruptedException e){}
            state = killed ? State.TERMINATED : State.TERMINATED;
            System.out.printf("Process %d (%s) terminated%n", pid, name);
        }, "proc-" + pid);
        worker.start();
    }

    public void startAndWait() {
        start();
        try { worker.join(); } catch (InterruptedException e) {}
    }

    public void resumeInBackground() {
        if (state == State.STOPPED) {
            start();
        } else {
            System.out.println("Process not stopped; cannot bg");
        }
    }

    public void kill() {
        killed = true;
        if (worker != null) worker.interrupt();
        state = State.TERMINATED;
    }
}
