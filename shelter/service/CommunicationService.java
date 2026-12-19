package shelter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.model.Animal;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.patterns.factory.strategy.AbstractNotificationFactory;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.strategy.SocialMediaNotification;
import shelter.patterns.iterator.AnimalFilter;
import shelter.patterns.iterator.AnimalIterator;

// Admin communication tools: STRATEGY pattern (the same message can go out
// through Email, SMS or Social media) plus social-media outreach posts.
public class CommunicationService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final List<AbstractNotificationFactory> notificationFactories;
    private final List<AbstractUserFactory> userFactories;

    public CommunicationService(ShelterModel model, JsonDatabase database,
            List<AbstractNotificationFactory> notificationFactories,
            List<AbstractUserFactory> userFactories) {
        this.model = model;
        this.database = database;
        this.notificationFactories = notificationFactories;
        this.userFactories = userFactories;
    }

    public List<String> supportedChannels() {
        List<String> channels = new ArrayList<>();
        for (AbstractNotificationFactory factory : notificationFactories) {
            channels.add(factory.getChannel());
        }
        return channels;
    }

    // Direct message to one user on one chosen channel.
    public Map<String, Object> messageUser(int userId, Map<String, Object> body) {
        User user = model.getUser(userId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        String channel = requireChannel(body);
        String message = ServiceUtil.requireText(body, "message", "Message");
        user.notifyOnChannel(channel, message);
        database.save(model);
        return result(user.getName(), 1);
    }

    // Broadcast to a whole role; each user receives it on their preferred channels.
    public Map<String, Object> messageRole(Map<String, Object> body) {
        String role = ServiceUtil.requireText(body, "role", "Role");
        if (!supportedRoles().contains(role)) {
            throw new IllegalArgumentException("Unknown role: " + role);
        }
        List<User> recipients = model.getUsersByRole(role);
        if (recipients.isEmpty()) {
            throw new IllegalArgumentException("There are no " + role + "s yet.");
        }
        String message = ServiceUtil.requireText(body, "message", "Message");
        for (User user : recipients) {
            user.update(message);
        }
        database.save(model);
        return result("all " + role + "s", recipients.size());
    }

    // Broadcast to everyone subscribed to one channel.
    public Map<String, Object> messageChannel(Map<String, Object> body) {
        String channel = requireChannel(body);
        List<User> recipients = channelSubscribers(channel);
        if (recipients.isEmpty()) {
            throw new IllegalArgumentException("There are no users subscribed to " + channel + ".");
        }
        String message = ServiceUtil.requireText(body, "message", "Message");
        for (User user : recipients) {
            user.notifyOnChannel(channel, message);
        }
        database.save(model);
        return result(channel + " subscribers", recipients.size());
    }

    // Custom public post: published on the page and sent to social-media subscribers.
    public Map<String, Object> publishPost(Map<String, Object> body) {
        String post = ServiceUtil.requireText(body, "message", "Post");
        int delivered = publish(post);
        database.save(model);
        return result("social media", delivered);
    }

    // Outreach: one public post per animal waiting for a home.
    public Map<String, Object> postAvailableAnimals() {
        int posted = 0;
        int delivered = 0;
        // ITERATOR pattern: walk only the available animals.
        AnimalIterator iterator = model.getAnimalCollection().createIterator(AnimalFilter.available());
        while (iterator.hasNext()) {
            Animal animal = iterator.next();
            delivered += publish("Meet " + animal.getName() + ", a " + animal.getAge() + "-year-old "
                    + animal.getBreed() + " (" + animal.getSpecies()
                    + ") looking for a loving home! #AdoptDontShop");
            posted++;
        }
        if (posted > 0) {
            database.save(model);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recipient", "social media");
        result.put("posted", posted);
        result.put("delivered", delivered);
        return result;
    }

    // ============================== helpers ==============================

    private String requireChannel(Map<String, Object> body) {
        String channel = ServiceUtil.requireText(body, "channel", "Channel");
        if (!supportedChannels().contains(channel)) {
            throw new IllegalArgumentException(
                    "Channel must be one of: " + String.join(", ", supportedChannels()) + ".");
        }
        return channel;
    }

    private List<String> supportedRoles() {
        List<String> roles = new ArrayList<>();
        for (AbstractUserFactory userFactory : userFactories) {
            roles.add(userFactory.getUserType());
        }
        return roles;
    }

    private List<User> channelSubscribers(String channel) {
        List<User> subscribers = new ArrayList<>();
        for (User user : model.getAllUsers()) {
            if (user.getPreferredChannels().contains(channel)) {
                subscribers.add(user);
            }
        }
        return subscribers;
    }

    // Publishes the post on the shelter page and notifies the subscribers.
    private int publish(String post) {
        new SocialMediaNotification().postToPage(post);
        List<User> recipients = channelSubscribers("Social media");
        for (User recipient : recipients) {
            recipient.notifyOnChannel("Social media", post);
        }
        return recipients.size();
    }

    private Map<String, Object> result(String recipient, int delivered) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recipient", recipient);
        result.put("delivered", delivered);
        return result;
    }
}
