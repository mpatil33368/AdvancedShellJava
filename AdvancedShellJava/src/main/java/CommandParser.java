import java.util.ArrayList;
import java.util.List;

public class CommandParser {
    public static String[] splitArgs(String line) {
        // Very simple split — does not handle quotes robustly; acceptable for demo.
        String[] tokens = line.trim().split("\\s+");
        List<String> out = new ArrayList<>();
        for (String t : tokens) if (!t.isEmpty()) out.add(t);
        return out.toArray(new String[0]);
    }
}
