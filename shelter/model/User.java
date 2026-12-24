package shelter.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.patterns.observer.Observer;

// Parent of every person in the system. Observer updates are stored in the in-app inbox.
public abstract class User implements Observer {
    private static final List<String> SUPPORTED_CHANNELS =
            Arrays.asList("Email", "SMS", "Social media");

    private final int id;
    private String name;
    private String email;
    private String phone;
    private List<String> preferredChannels;
    private final Map<String, List<String>> messages = new LinkedHashMap<>();
    private String passwordHash = "";

    public User(int id, String name, String email, String phone, List<String> preferredChannels) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        messages.put("Email", new ArrayList<>());
        messages.put("SMS", new ArrayList<>());
        messages.put("Social media", new ArrayList<>());
        messages.put("In-app", new ArrayList<>());
        this.preferredChannels = atLeastOneChannel(preferredChannels);
    }

    // A user always has at least one channel (Email by default).
    private static List<String> atLeastOneChannel(List<String> channels) {
        List<String> result = new ArrayList<>(channels);
        if (result.isEmpty()) {
            result.add("Email");
        }
        return result;
    }

    public abstract String getRole();

    public abstract String getLandingRoute();

    public abstract List<String> getPermissions();

    public void verifyRoleAccess(String expectedRole) {
        if (expectedRole != null && !expectedRole.isBlank() && !getRole().equals(expectedRole.trim())) {
            throw new IllegalArgumentException("This account does not have " + expectedRole.trim() + " access.");
        }
        System.out.println("[Auth] " + getRole() + " login verified: " + email);
    }

    // Role-specific details, shown after the common fields.
    public String getExtraDetails() {
        return "";
    }

    @Override
    public void update(String message) { addMessage("In-app", message); }

    public void addMessage(String channel, String message) {
        List<String> channelMessages = messages.get(channel);
        if (channelMessages == null) {
            throw new IllegalArgumentException("Unknown notification channel: " + channel);
        }
        channelMessages.add(message);
    }

    private List<String> getMessages(String channel) {
        return new ArrayList<>(messages.get(channel));
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<String> getPreferredChannels() { return new ArrayList<>(preferredChannels); }
    public String getPasswordHash() { return passwordHash; }
    public List<String> getEmailNotifications() { return getMessages("Email"); }
    public List<String> getPhoneNotifications() { return getMessages("SMS"); }
    public List<String> getSocialMediaNotifications() { return getMessages("Social media"); }
    public List<String> getInAppNotifications() { return getMessages("In-app"); }

    public List<String> getNotifications() {
        List<String> allNotifications = new ArrayList<>();
        for (List<String> channelMessages : messages.values()) {
            allNotifications.addAll(channelMessages);
        }
        return allNotifications;
    }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash == null ? "" : passwordHash; }

    public void setEmailNotifications(List<String> notifications) { setMessages("Email", notifications); }
    public void setPhoneNotifications(List<String> notifications) { setMessages("SMS", notifications); }
    public void setSocialMediaNotifications(List<String> notifications) { setMessages("Social media", notifications); }
    public void setInAppNotifications(List<String> notifications) { setMessages("In-app", notifications); }

    public void setNotifications(List<String> notifications) {
        for (List<String> channelMessages : messages.values()) {
            channelMessages.clear();
        }
        if (notifications == null) {
            return;
        }
        for (String channel : preferredChannels) {
            messages.get(channel).addAll(notifications);
        }
    }

    private void setMessages(String channel, List<String> notifications) {
        List<String> channelMessages = messages.get(channel);
        channelMessages.clear();
        if (notifications != null) {
            channelMessages.addAll(notifications);
        }
    }

    public void setPreferredChannels(List<String> preferredChannels) {
        for (String channel : preferredChannels) {
            if (!SUPPORTED_CHANNELS.contains(channel)) {
                throw new IllegalArgumentException("Unknown notification channel: " + channel);
            }
        }
        this.preferredChannels = atLeastOneChannel(preferredChannels);
    }

    @Override
    public String toString() {
        return "#" + id + " | " + getRole() + " | " + name + " | " + email + " | " + phone
                + " | Notify by: " + String.join(", ", preferredChannels) + getExtraDetails();
    }
}
