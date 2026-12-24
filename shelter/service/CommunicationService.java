package shelter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import shelter.database.JsonDatabase;
import shelter.model.Animal;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.patterns.adapter.AnimalListingPublisher;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.iterator.AnimalCollection;
import shelter.patterns.iterator.AnimalIterator;
import shelter.patterns.strategy.NotificationService;

// Admin communication tools: STRATEGY pattern (the same message can go out
// through Email, SMS or Social media) plus social-media outreach posts.
public class CommunicationService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final NotificationService notificationService;
    private final List<AbstractUserFactory> userFactories;
    private final AnimalListingPublisher animalListingPublisher;

    public CommunicationService(ShelterModel model, JsonDatabase database,
            NotificationService notificationService,
            List<AbstractUserFactory> userFactories, AnimalListingPublisher animalListingPublisher) {
        this.model = model;
        this.database = database;
        this.notificationService = notificationService;
        this.userFactories = userFactories;
        this.animalListingPublisher = Objects.requireNonNull(animalListingPublisher,
                "Animal listing publisher cannot be null.");
    }

    public List<String> supportedChannels() {
        return notificationService.getChannels();
    }

    // Direct message to one user on one chosen channel.
    public Map<String, Object> messageUser(int userId, Map<String, Object> body) {
        User user = model.getUser(userId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        String channel = requireChannel(body);
        String message = ServiceUtil.requireText(body, "message", "Message");
        notificationService.sendOn(channel, user, message);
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
            notificationService.sendOnPreferredChannels(user, message);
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
            notificationService.sendOn(channel, user, message);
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
        AnimalIterator available = new AnimalCollection(model.getAllAnimals()).createAvailableIterator();
        while (available.hasNext()) {
            Animal animal = available.next();
            animalListingPublisher.publish(animal);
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
        System.out.println("[Shelter page] " + post);
        List<User> recipients = channelSubscribers("Social media");
        for (User recipient : recipients) {
            notificationService.sendOn("Social media", recipient, post);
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
