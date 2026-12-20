package shelter.patterns.strategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.model.User;

// STRATEGY pattern - the Context: holds one strategy and can switch it at runtime.
public class NotificationService {
    private final Map<String, NotificationStrategy> strategies = new LinkedHashMap<>();
    private NotificationStrategy strategy;

    public NotificationService() {
        strategies.put("Email", new EmailNotification());
        strategies.put("SMS", new SMSNotification());
        strategies.put("Social media", new SocialMediaNotification());
        strategy = strategies.get("Email");
    }

    public void setStrategy(NotificationStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Notification strategy cannot be null.");
        }
        this.strategy = strategy;
    }

    public void notify(User to, String message) {
        strategy.send(to, message);
    }

    public void sendOn(String channel, User to, String message) {
        NotificationStrategy selected = strategies.get(channel);
        if (selected == null) {
            throw new IllegalArgumentException("Unknown notification channel: " + channel);
        }
        setStrategy(selected);
        notify(to, message);
    }

    public void sendOnPreferredChannels(User to, String message) {
        for (String channel : to.getPreferredChannels()) {
            sendOn(channel, to, message);
        }
    }

    public List<String> getChannels() {
        return new ArrayList<>(strategies.keySet());
    }
}
