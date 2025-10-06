import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class JobManager {
    private Map<Integer, SimProcess> jobs = new HashMap<>();
    private Map<Integer, Integer> jobToPid = new HashMap<>();
    private AtomicInteger nextJ = new AtomicInteger(1);

    public synchronized int addBackgroundJob(SimProcess p) {
        int jid = nextJ.getAndIncrement();
        p.setJid(jid);
        jobs.put(jid, p);
        return jid;
    }
    public synchronized void removeJob(int jid) {
        jobs.remove(jid);
    }
    public synchronized void listJobs() {
        System.out.println("JobID\tPID\tName\tState");
        for (Map.Entry<Integer, SimProcess> e : jobs.entrySet()) {
            SimProcess p = e.getValue();
            System.out.printf("%d\t%d\t%s\t%s%n", e.getKey(), p.getPid(), p.getName(), p.getState());
        }
    }
    public synchronized boolean kill(int pid) {
        for (SimProcess p : jobs.values()) {
            if (p.getPid() == pid) { p.kill(); jobs.values().remove(p); return true; }
        }
        return false;
    }
    public synchronized void bringForeground(int jid) {
        SimProcess p = jobs.get(jid);
        if (p == null) { System.out.println("fg: no such job"); return; }
        System.out.printf("Bringing job %d to foreground (pid %d)%n", jid, p.getPid());
        p.startAndWait();
        jobs.remove(jid);
    }
    public synchronized void resumeBackground(int jid) {
        SimProcess p = jobs.get(jid);
        if (p == null) { System.out.println("bg: no such job"); return; }
        p.resumeInBackground();
    }
    public synchronized Collection<SimProcess> getAllJobs() {
        return new ArrayList<>(jobs.values());
    }

    public synchronized void addBackgroundJob(SimProcess p, boolean print) {
        int jid = addBackgroundJob(p);
        p.setJid(jid);
        p.start();
        if (print) System.out.printf("Started background job [%d] %s%n", p.getPid(), p.getName());
    }
}
