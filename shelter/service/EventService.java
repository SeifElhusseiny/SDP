package shelter.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.database.ModelMaps;
import shelter.model.Event;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.model.Volunteer;
import shelter.patterns.observer.Observer;
import shelter.patterns.strategy.NotificationService;

// Events. OBSERVER: registered users are attached to the event (the subject)
// and get its changes, cancellation and reminders in their in-app inbox.
// STRATEGY: one-to-one confirmations (ticket, volunteer task) go through
// NotificationService on the user's preferred channels.
public class EventService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final NotificationService notificationService;

    public EventService(ShelterModel model, JsonDatabase database, NotificationService notificationService) {
        this.model = model;
        this.database = database;
        this.notificationService = notificationService;
    }

    public List<String> supportedSkills() {
        List<String> skills = new ArrayList<>(model.getVolunteerSkills().getAll());
        skills.add(0, "Any");
        return skills;
    }

    public List<Map<String, Object>> listAll() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Event event : model.getAllEvents()) {
            result.add(ModelMaps.eventToMap(event));
        }
        return result;
    }

    public Map<String, Object> get(int id) {
        return ModelMaps.eventToMap(requireEvent(id));
    }

    public Map<String, Object> create(Map<String, Object> body) {
        String title = ServiceUtil.requireText(body, "title", "Title");
        String category = ServiceUtil.requireChoice(body, "category",
                model.getEventCategories().getAll(), "Category");
        String date = ServiceUtil.requireText(body, "date", "Date");
        String location = ServiceUtil.requireText(body, "location", "Location");
        int capacity = ServiceUtil.requireInt(body, "capacity", 1, 10000, "Capacity");
        String requiredSkill = ModelMaps.text(body, "requiredSkill").trim();
        if (requiredSkill.isEmpty()) {
            requiredSkill = "Any";
        } else if (!supportedSkills().contains(requiredSkill)) {
            throw new IllegalArgumentException(
                    "Skill must be one of: " + String.join(", ", supportedSkills()) + ".");
        }
        Event event = new Event(model.nextEventId(), title, category, date, location, capacity);
        event.setRequiredSkill(requiredSkill);
        model.addEvent(event);
        database.save(model);
        return ModelMaps.eventToMap(event);
    }

    // Only the provided fields are changed; missing fields keep their value.
    public Map<String, Object> update(int id, Map<String, Object> body) {
        Event event = requireEvent(id);
        if (body.containsKey("title")) {
            event.setTitle(ServiceUtil.requireText(body, "title", "Title"));
        }
        if (body.containsKey("category")) {
            event.setCategory(ServiceUtil.requireChoice(body, "category",
                    model.getEventCategories().getAll(), "Category"));
        }
        if (body.containsKey("date")) {
            event.setDate(ServiceUtil.requireText(body, "date", "Date"));
        }
        if (body.containsKey("location")) {
            event.setLocation(ServiceUtil.requireText(body, "location", "Location"));
        }
        if (body.containsKey("capacity")) {
            event.setCapacity(ServiceUtil.requireInt(body, "capacity", 1, 10000, "Capacity"));
        }
        if (body.containsKey("requiredSkill")) {
            String requiredSkill = ServiceUtil.requireText(body, "requiredSkill", "Skill");
            if (!supportedSkills().contains(requiredSkill)) {
                throw new IllegalArgumentException(
                        "Skill must be one of: " + String.join(", ", supportedSkills()) + ".");
            }
            event.setRequiredSkill(requiredSkill);
        }

        // OBSERVER: everyone registered is told about the change.
        event.notifyObservers("Update for \"" + event.getTitle() + "\": now on " + event.getDate()
                + " at " + event.getLocation() + ".");
        database.save(model);
        return ModelMaps.eventToMap(event);
    }

    public void cancel(int id) {
        Event event = requireEvent(id);
        event.notifyObservers("Sorry, \"" + event.getTitle() + "\" on " + event.getDate() + " was cancelled.");
        model.deleteEvent(event.getId());
        database.save(model);
    }

    public Map<String, Object> register(int id, int userId) {
        Event event = requireEvent(id);
        if (event.isFull()) {
            throw new IllegalStateException("Sorry, this event is full.");
        }
        User user = model.getUser(userId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        if (event.isRegistered(user)) {
            throw new IllegalStateException(user.getName() + " is already registered.");
        }
        event.attach(user);
        String ticket = event.getTicketNumber(user);
        notificationService.sendOnPreferredChannels(user, "You are registered for \"" + event.getTitle() + "\" on " + event.getDate()
                + ". Your ticket number is " + ticket + ".");
        database.save(model);
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("ticket", ticket);
        result.put("userName", user.getName());
        result.put("eventTitle", event.getTitle());
        return result;
    }

    // Volunteers whose skill matches the event are listed as recommended.
    public Map<String, Object> recommendedVolunteers(int id) {
        Event event = requireEvent(id);
        List<Map<String, Object>> matching = new ArrayList<>();
        List<Map<String, Object>> others = new ArrayList<>();
        for (User user : model.getUsersByRole("Volunteer")) {
            Volunteer volunteer = (Volunteer) user;
            Map<String, Object> map = ModelMaps.userToPublicMap(volunteer);
            if (event.getRequiredSkill().equals("Any") || volunteer.getSkill().equals(event.getRequiredSkill())) {
                matching.add(map);
            } else {
                others.add(map);
            }
        }
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("requiredSkill", event.getRequiredSkill());
        result.put("recommended", matching);
        result.put("others", others);
        return result;
    }

    public Map<String, Object> assignVolunteer(int id, Map<String, Object> body) {
        Event event = requireEvent(id);
        int volunteerId = ServiceUtil.requireInt(body, "volunteerId", 0, Integer.MAX_VALUE, "Volunteer ID");
        User user = model.getUser(volunteerId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        if (!(user instanceof Volunteer)) {
            throw new IllegalArgumentException("That ID is not a volunteer.");
        }
        Volunteer volunteer = (Volunteer) user;
        if (event.isAssigned(volunteer)) {
            throw new IllegalStateException(volunteer.getName() + " is already assigned to this event.");
        }
        String task = ServiceUtil.requireText(body, "task", "Task");
        event.assignVolunteer(volunteer, task);
        notificationService.sendOnPreferredChannels(volunteer, "You are assigned to \"" + task + "\" at \"" + event.getTitle()
                + "\" on " + event.getDate() + ".");
        database.save(model);
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("volunteerId", volunteer.getId());
        result.put("volunteerName", volunteer.getName());
        result.put("task", task);
        return result;
    }

    public Map<String, Object> markAttendance(int id, int userId) {
        Event event = requireEvent(id);
        User user = model.getUser(userId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        if (!event.isRegistered(user)) {
            throw new IllegalArgumentException("That user is not registered for this event.");
        }
        event.markAttended(user);
        database.save(model);
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("attended", event.getAttendedCount());
        result.put("registered", event.getRegisteredUsers().size());
        return result;
    }

    public void sendReminder(int id) {
        Event event = requireEvent(id);
        if (event.getRegisteredUsers().isEmpty()) {
            throw new IllegalStateException("Nobody is registered for this event yet.");
        }
        event.notifyObservers("Reminder: \"" + event.getTitle() + "\" is on " + event.getDate()
                + " at " + event.getLocation() + ". See you there!");
        database.save(model);
    }

    // Registered users with ticket numbers and attendance state, for the UI.
    public List<Map<String, Object>> registrations(int id) {
        Event event = requireEvent(id);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Observer observer : event.getRegisteredUsers()) {
            User user = (User) observer;
            Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("userId", user.getId());
            row.put("name", user.getName());
            row.put("role", user.getRole());
            row.put("ticket", event.getTicketNumber(user));
            row.put("attended", event.hasAttended(user));
            result.add(row);
        }
        return result;
    }

    private Event requireEvent(int id) {
        Event event = model.getEvent(id);
        ServiceUtil.requireFound(event, "No event with that ID.");
        return event;
    }
}
