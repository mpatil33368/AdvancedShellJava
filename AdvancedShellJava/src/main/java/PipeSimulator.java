import java.io.File;
import java.util.*;

public class PipeSimulator {
    // For demo: supports simple pipeline of built-ins separated by '|'
    public void executePipeline(String line, Builtins builtins) {
        String[] stages = line.split("\\|");
        List<String> outputs = new ArrayList<>();
        String prevOutput = null;
        for (String s : stages) {
            s = s.trim();
            String[] parts = CommandParser.splitArgs(s);
            // For demo, support only 'ls' -> 'grep <pat>' style
            if (parts[0].equals("ls")) {
                StringBuilder sb = new StringBuilder();
                File dir = new File(System.getProperty("user.dir"));
                String[] list = dir.list();
                if (list != null) for (String f : list) sb.append(f).append("\n");
                prevOutput = sb.toString();
            } else if (parts[0].equals("grep")) {
                if (prevOutput == null) { System.out.println("grep: no input"); return; }
                String pat = parts.length>1 ? parts[1] : "";
                StringBuilder sb = new StringBuilder();
                for (String lineOut : prevOutput.split("\n")) {
                    if (lineOut.contains(pat)) sb.append(lineOut).append("\n");
                }
                prevOutput = sb.toString();
            } else {
                // fallback: run as builtin and print output to console (no piping)
                builtins.handleCommand(parts);
                prevOutput = null;
            }
        }
        if (prevOutput != null) System.out.println(prevOutput);
    }
}
