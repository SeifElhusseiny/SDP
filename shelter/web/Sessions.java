package shelter.web;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import shelter.model.User;

// Cookie-based login sessions for the web app. A random session ID is
// stored in the browser's cookie; the matching user is looked up here.
public class Sessions {
    public static final String COOKIE_NAME = "SID";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, User> sessions = new ConcurrentHashMap<>();

    public String create(User user) {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        StringBuilder token = new StringBuilder();
        for (byte value : bytes) {
            token.append(String.format("%02x", value));
        }
        sessions.put(token.toString(), user);
        return token.toString();
    }

    public User find(String token) {
        return token == null ? null : sessions.get(token);
    }

    public void remove(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}
