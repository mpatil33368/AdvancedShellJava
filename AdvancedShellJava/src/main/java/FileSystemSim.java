import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

public class FileSystemSim {
    private AuthManager auth;
    public FileSystemSim(AuthManager auth) { this.auth = auth; }

    public void touchWithPerm(String[] parts) {
        if (parts.length < 3) { System.out.println("touchperm filename perm"); return; }
        String filename = parts[1];
        String perm = parts[2]; // e.g., rwx, r--
        try {
            Files.createFile(Paths.get(filename));
            System.out.println("Created "+filename+" with perm "+perm+" (simulated)");
        } catch (Exception e) { System.out.println("touchperm: " + e.getMessage()); }
    }

    public void chmod(String[] parts) {
        if (parts.length < 3) { System.out.println("chmod file perm"); return; }
        System.out.println("chmod simulated: " + parts[1] + " -> " + parts[2]);
    }
}
