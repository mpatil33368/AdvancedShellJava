import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Builtins {
    private JobManager jobs;
    private MemoryManager mem;
    private AuthManager auth;
    private FileSystemSim fs;
    private Scheduler rrScheduler;
    private Scheduler prScheduler;
    private SyncManager sync;
    private PipeSimulator pipeSim;

    public Builtins(JobManager jobs, MemoryManager mem, AuthManager auth, FileSystemSim fs,
                    Scheduler rrScheduler, Scheduler prScheduler, SyncManager sync, PipeSimulator pipeSim) {
        this.jobs = jobs;
        this.mem = mem;
        this.auth = auth;
        this.fs = fs;
        this.rrScheduler = rrScheduler;
        this.prScheduler = prScheduler;
        this.sync = sync;
        this.pipeSim = pipeSim;
    }

    public boolean handleCommand(String[] parts) {
        String cmd = parts[0];
        try {
            switch (cmd) {
                case "help":
                    printHelp(); return true;
                case "cd":
                    changeDir(parts); return true;
                case "pwd":
                    System.out.println(System.getProperty("user.dir")); return true;
                case "exit":
                    return true;
                case "echo":
                    echo(parts); return true;
                case "clear":
                    for (int i=0;i<50;i++) System.out.println();
                    return true;
                case "ls":
                    listDir(parts); return true;
                case "cat":
                    cat(parts); return true;
                case "mkdir":
                    mkdir(parts); return true;
                case "rmdir":
                    rmdir(parts); return true;
                case "rm":
                    rm(parts); return true;
                case "touch":
                    touch(parts); return true;
                case "kill":
                    kill(parts); return true;
                case "jobs":
                    jobs.listJobs(); return true;
                case "fg":
                    fg(parts); return true;
                case "bg":
                    bg(parts); return true;
                case "scheduler":
                    schedulerCmd(parts); return true;
                case "mem":
                    memCmd(parts); return true;
                case "pc":
                    pcCmd(parts); return true;
                case "login":
                    loginCmd(parts); return true;
                case "whoami":
                    System.out.println(auth.currentUser()); return true;
                case "touchperm":
                    fs.touchWithPerm(parts); return true;
                case "chmod":
                    fs.chmod(parts); return true;
                default:
                    return false;
            }
        } catch (Exception e) {
            System.out.println("Error executing builtin: " + e.getMessage());
            e.printStackTrace();
            return true;
        }
    }

    private void printHelp() {
        System.out.println("Built-in commands: help cd pwd exit echo clear ls cat mkdir rmdir rm touch kill jobs fg bg scheduler mem pc login whoami touchperm chmod");
    }
    private void changeDir(String[] parts) {
        if (parts.length < 2) {
            System.setProperty("user.dir", System.getProperty("user.home"));
            return;
        }
        File f = new File(parts[1]);
        if (f.exists() && f.isDirectory()) System.setProperty("user.dir", f.getAbsolutePath());
        else System.out.println("cd: directory not found");
    }
    private void echo(String[] parts) {
        for (int i=1;i<parts.length;i++) System.out.print(parts[i]+" ");
        System.out.println();
    }
    private void listDir(String[] parts) {
        File dir = new File(System.getProperty("user.dir"));
        String[] items = dir.list();
        if (items == null) { System.out.println("No items"); return; }
        Arrays.sort(items);
        for (String it : items) System.out.println(it);
    }
    private void cat(String[] parts) {
        if (parts.length < 2) { System.out.println("cat: filename required"); return; }
        Path p = Paths.get(parts[1]);
        try {
            List<String> lines = Files.readAllLines(p);
            lines.forEach(System.out::println);
        } catch (IOException e) { System.out.println("cat: " + e.getMessage()); }
    }
    private void mkdir(String[] parts) {
        if (parts.length < 2) { System.out.println("mkdir: dir required"); return; }
        File d = new File(parts[1]);
        if (d.mkdirs()) System.out.println("Created "+d.getName());
        else System.out.println("mkdir failed or already exists");
    }
    private void rmdir(String[] parts) {
        if (parts.length < 2) { System.out.println("rmdir: dir required"); return; }
        File d = new File(parts[1]);
        if (d.isDirectory() && d.list().length==0 && d.delete()) System.out.println("Removed "+d.getName());
        else System.out.println("rmdir failed (not empty or doesn't exist)");
    }
    private void rm(String[] parts) {
        if (parts.length < 2) { System.out.println("rm: filename required"); return; }
        File f = new File(parts[1]);
        if (f.exists() && f.delete()) System.out.println("Deleted "+f.getName());
        else System.out.println("rm failed");
    }
    private void touch(String[] parts) {
        if (parts.length < 2) { System.out.println("touch: filename required"); return; }
        File f = new File(parts[1]);
        try { f.createNewFile(); } catch(Exception e){ System.out.println("touch error: "+e.getMessage()); }
    }
    private void kill(String[] parts) {
        if (parts.length < 2) { System.out.println("kill: pid required"); return; }
        try {
            int pid = Integer.parseInt(parts[1]);
            boolean ok = jobs.kill(pid);
            if (!ok) System.out.println("kill: no such pid");
        } catch(Exception e) { System.out.println("kill: invalid pid"); }
    }
    private void fg(String[] parts) {
        if (parts.length < 2) { System.out.println("fg: job_id required"); return; }
        try {
            int jid = Integer.parseInt(parts[1]);
            jobs.bringForeground(jid);
        } catch(Exception e){ System.out.println("fg: invalid job id"); }
    }
    private void bg(String[] parts) {
        if (parts.length < 2) { System.out.println("bg: job_id required"); return; }
        try {
            int jid = Integer.parseInt(parts[1]);
            jobs.resumeBackground(jid);
        } catch(Exception e){ System.out.println("bg: invalid job id"); }
    }
    private void schedulerCmd(String[] parts) {
        if (parts.length < 2) { System.out.println("scheduler [rr|pr] ..."); return; }
        if (parts[1].equals("rr")) {
            int q = 500;
            if (parts.length>=3) try{ q = Integer.parseInt(parts[2]); }catch(Exception e){}
            ((RoundRobinScheduler)rrScheduler).setQuantum(q);
            rrScheduler.start();
        } else if (parts[1].equals("pr")) {
            prScheduler.start();
        } else {
            System.out.println("Unknown scheduler option");
        }
    }
    private void memCmd(String[] parts) {
        // mem demo fifo <frames> <totalPages>
        if (parts.length>=2 && parts[1].equals("demo")) {
            String alg = "fifo";
            int frames = 4, total = 10;
            if (parts.length>=3) alg = parts[2];
            if (parts.length>=4) frames = Integer.parseInt(parts[3]);
            if (parts.length>=5) total = Integer.parseInt(parts[4]);
            MemoryManager demo = new MemoryManager(frames);
            demo.demo(total, alg.equals("lru"));
        } else {
            System.out.println("mem usage: mem demo [fifo|lru] <frames> <totalPages>");
        }
    }
    private void pcCmd(String[] parts) {
        if (parts.length>=2 && parts[1].equals("start")) {
            new Thread(new ProducerConsumerDemo(sync)).start();
        } else {
            System.out.println("pc start — starts producer-consumer demo");
        }
    }
    private void loginCmd(String[] parts) {
        if (parts.length < 3) { System.out.println("login username password"); return; }
        boolean ok = auth.login(parts[1], parts[2]);
        System.out.println(ok ? "Login success" : "Login failed");
    }
}
