import java.util.HashMap;
import java.util.Map;

public class AuthManager {
    private Map<String, String> users = new HashMap<>();
    private Map<String, String> roles = new HashMap<>();
    private String current = "guest";

    public AuthManager() {
        users.put("admin","admin123");
        roles.put("admin","admin");
        users.put("alice","alicepw");
        roles.put("alice","standard");
        users.put("bob","bobpw");
        roles.put("bob","standard");
    }

    public boolean login(String u, String pw) {
        if (users.containsKey(u) && users.get(u).equals(pw)) {
            current = u;
            return true;
        }
        return false;
    }
    public String currentUser(){ return current; }
    public String getRole(String user){ return roles.getOrDefault(user,"standard"); }
    public String getPrompt(){ return current + "@shell$ "; }
}
