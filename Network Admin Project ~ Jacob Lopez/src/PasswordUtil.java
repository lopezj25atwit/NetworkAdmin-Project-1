


/**
 * 
 * @author Jacob
 *
 * @version 1.0 2025-11-24 Initial implementation
 *
 *
 * @since 1.0
 */
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

public class PasswordUtil {

    private static Map<String, String> userDB = new HashMap<>();

    static {
        // Pre-add a user for testing:
        userDB.put("alice", hash("secret"));
        userDB.put("bob", hash("password"));
        userDB.put("charlie", hash("mypass"));
    }

    public static boolean verify(String user, String password) throws Exception {
        return userDB.containsKey(user) &&
                userDB.get(user).equals(hash(password));
    }

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));

            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
