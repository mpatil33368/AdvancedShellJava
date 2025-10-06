import java.util.Scanner;

public class MainShell {


    public static void main(String[] args) {
        System.out.println("AdvancedShellJava - Java OS Simulation");
        System.out.println("Type 'help' for commands. Using Java implementation.");
        Scanner scanner = new Scanner(System.in);

        AuthManager auth = new AuthManager();
        FileSystemSim fs = new FileSystemSim(auth);
        JobManager jobs = new JobManager();
        MemoryManager mem = new MemoryManager(4); // default 4 frames
        Scheduler rrScheduler = new RoundRobinScheduler(jobs, 500); // quantum 500ms default
        Scheduler prScheduler = new PriorityScheduler(jobs);
        SyncManager sync = new SyncManager();
        PipeSimulator pipeSim = new PipeSimulator();

        Builtins builtins = new Builtins(jobs, mem, auth, fs, rrScheduler, prScheduler, sync, pipeSim);

        while (true) {
            System.out.print(auth.getPrompt());
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] parts = CommandParser.splitArgs(line);
            String cmd = parts[0];

            // built-in dispatcher
            boolean handled = builtins.handleCommand(parts);
            if (handled) {
                if (cmd.equals("exit")) break;
                continue;
            }

            // not builtin: attempt to parse pipeline or run simulation command
            if (line.contains("|")) {
                pipeSim.executePipeline(line, builtins);
                continue;
            }

            // Simulated external commands: we support a few simulated commands like sleepsim, cpusim
            if (cmd.equals("sleepsim")) {
                int dur = 2000;
                if (parts.length > 1) try { dur = Integer.parseInt(parts[1]) * 1000; } catch(Exception e){}
                SimProcess p = new SimProcess("sleepsim", dur, 1);
                if (line.endsWith("&")) {
                    jobs.addBackgroundJob(p);
                    p.start();
                    System.out.printf("Started background job [%d] %s%n", p.getPid(), p.getName());
                } else {
                    p.startAndWait();
                }
                continue;
            }

            System.out.println("Unknown command (or not implemented): " + cmd);
        }

        System.out.println("Exiting shell. Bye!");
        scanner.close();
    }
}
