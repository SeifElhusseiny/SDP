package shelter.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.model.Validator;
import shelter.patterns.factory.strategy.AbstractNotificationFactory;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.strategy.AdminStrategy;
import shelter.patterns.strategy.AdopterStrategy;
import shelter.patterns.strategy.DonorStrategy;
import shelter.patterns.strategy.UserStrategy;
import shelter.patterns.strategy.VolunteerStrategy;

public class AuthenticationService {
    private final ShelterModel model;
    private final List<AbstractNotificationFactory> notificationFactories;
    private final Map<String, UserStrategy> strategies = new LinkedHashMap<>();
    private UserStrategy userStrategy;

    public AuthenticationService(ShelterModel model, List<AbstractNotificationFactory> notificationFactories) {
        this.model = model;
        this.notificationFactories = notificationFactories;
        registerStrategy(new AdminStrategy());
        registerStrategy(new VolunteerStrategy());
        registerStrategy(new AdopterStrategy());
        registerStrategy(new DonorStrategy());
    }

    private void registerStrategy(UserStrategy strategy) {
        strategies.put(strategy.getRole(), strategy);
    }

    public void setUserStrategy(UserStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("User strategy cannot be null.");
        }
        this.userStrategy = strategy;
    }

    public void selectRole(String role) {
        UserStrategy selected = strategies.get(role);
        if (selected == null) {
            throw new IllegalArgumentException("Unsupported user role: " + role);
        }
        setUserStrategy(selected);
    }

    public List<String> getSupportedLoginRoles() {
        return new ArrayList<>(strategies.keySet());
    }

    public User login(String email, char[] password) {
        return login(email, password, null);
    }

    public User login(String email, char[] password, String expectedRole) {
        User user = findByEmail(email);
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        String role = (expectedRole != null && !expectedRole.isBlank()) ? expectedRole.trim() : user.getRole();
        selectRole(role);
        userStrategy.verifyAccess(user);
        return user;
    }

    public Map<String, Object> loginMetadata(User user) {
        selectRole(user.getRole());
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("landingRoute", userStrategy.getLandingRoute());
        metadata.put("permissions", userStrategy.getPermissions());
        return metadata;
    }

    public User signup(AbstractUserFactory userFactory, String name, String email, String phone,
            List<String> channels, char[] password) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!Validator.isValidEmail(email)) {
            throw new IllegalArgumentException(Validator.EMAIL_RULE);
        }
        if (!Validator.isValidPhone(phone)) {
            throw new IllegalArgumentException(Validator.PHONE_RULE);
        }
        if (password == null || password.length < 6) {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
        if (findByEmail(email) != null) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        if (userFactory == null || (!"Adopter".equals(userFactory.getUserType())
                && !"Donor".equals(userFactory.getUserType()))) {
            throw new IllegalArgumentException("Public signup is only available for adopters and donors.");
        }
        if (channels == null || channels.isEmpty()) {
            throw new IllegalArgumentException("Select at least one notification channel.");
        }
        List<String> supportedChannels = new java.util.ArrayList<>();
        for (AbstractNotificationFactory factory : notificationFactories) {
            supportedChannels.add(factory.getChannel());
        }
        if (!supportedChannels.containsAll(channels)) {
            throw new IllegalArgumentException("Select valid notification channels.");
        }
        User user = userFactory.createUser(model.nextUserId(), name, email, phone, channels, hash(password));
        model.addUser(user);
        return user;
    }

    public static String hash(char[] password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(new String(password).getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte value : bytes) {
                result.append(String.format("%02x", value));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private boolean matches(char[] password, String storedHash) {
        if (storedHash == null || storedHash.isEmpty()) {
            Arrays.fill(password, '\0');
            return false;
        }
        String candidate = hash(password);
        return MessageDigest.isEqual(candidate.getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }

    private User findByEmail(String email) {
        for (User user : model.getAllUsers()) {
            if (user.getEmail().equalsIgnoreCase(email.trim())) {
                return user;
            }
        }
        return null;
    }
}
