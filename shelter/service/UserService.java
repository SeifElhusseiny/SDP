package shelter.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.database.ModelMaps;
import shelter.model.AdoptionRequest;
import shelter.model.Admin;
import shelter.model.Adopter;
import shelter.model.Donation;
import shelter.model.Donor;
import shelter.model.Event;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.model.Validator;
import shelter.model.Volunteer;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.observer.DonationCenter;
import shelter.patterns.strategy.NotificationService;

// View-agnostic user operations: admin CRUD, volunteer hours/certificates,
// and the self-service profile + notification history used by every role.
public class UserService {
    public static final String[] HOME_TYPES = {"Apartment", "House with garden", "Farm"};

    private final ShelterModel model;
    private final JsonDatabase database;
    private final List<AbstractUserFactory> userFactories;
    private final NotificationService notificationService;
    private final DonationCenter donationCenter;

    public UserService(ShelterModel model, JsonDatabase database, List<AbstractUserFactory> userFactories,
            NotificationService notificationService, DonationCenter donationCenter) {
        this.model = model;
        this.database = database;
        this.userFactories = userFactories;
        this.notificationService = notificationService;
        this.donationCenter = donationCenter;
    }

    public List<String> supportedChannels() {
        return notificationService.getChannels();
    }

    public List<String> supportedRoles() {
        List<String> roles = new ArrayList<>();
        for (AbstractUserFactory userFactory : userFactories) {
            roles.add(userFactory.getUserType());
        }
        return roles;
    }

    public List<Map<String, Object>> listAll() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (User user : model.getAllUsers()) {
            result.add(ModelMaps.userToPublicMap(user));
        }
        return result;
    }

    public List<Map<String, Object>> listByRole(String role) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (User user : model.getUsersByRole(role)) {
            result.add(ModelMaps.userToPublicMap(user));
        }
        return result;
    }

    public Map<String, Object> get(int id) {
        return ModelMaps.userToPublicMap(requireUser(id));
    }

    public Map<String, Object> add(Map<String, Object> body) {
        String role = ServiceUtil.requireText(body, "role", "Role");
        AbstractUserFactory userFactory = findUserFactory(role);
        String name = ServiceUtil.requireText(body, "name", "Name");
        String email = requireValidEmail(body);
        String phone = requireValidPhone(body);
        List<String> channels = requireChannels(body);
        requireUniqueEmail(email, -1);

        String passwordHash = null;
        String password = ModelMaps.text(body, "password").trim();
        if (!password.isEmpty()) {
            if (password.length() < 6) {
                throw new IllegalArgumentException("Password must contain at least 6 characters.");
            }
            passwordHash = AuthenticationService.hash(password.toCharArray());
        }

        User user = userFactory.createUser(model.nextUserId(), name, email, phone, channels, passwordHash);
        applyRoleDetails(user, body, true);
        model.addUser(user);
        if (user instanceof Admin) {
            donationCenter.attach(user);
        }
        database.save(model);
        return ModelMaps.userToPublicMap(user);
    }

    // Only the provided fields are changed; missing fields keep their value.
    public Map<String, Object> update(int id, Map<String, Object> body) {
        User user = requireUser(id);
        if (body.containsKey("name")) {
            user.setName(ServiceUtil.requireText(body, "name", "Name"));
        }
        if (body.containsKey("email")) {
            String email = requireValidEmail(body);
            requireUniqueEmail(email, id);
            user.setEmail(email);
        }
        if (body.containsKey("phone")) {
            user.setPhone(requireValidPhone(body));
        }
        if (body.containsKey("channels")) {
            user.setPreferredChannels(requireChannels(body));
        }
        if (body.containsKey("password")) {
            String password = ModelMaps.text(body, "password").trim();
            if (!password.isEmpty()) {
                if (password.length() < 6) {
                    throw new IllegalArgumentException("Password must contain at least 6 characters.");
                }
                user.setPasswordHash(AuthenticationService.hash(password.toCharArray()));
            }
        }
        applyRoleDetails(user, body, false);
        database.save(model);
        return ModelMaps.userToPublicMap(user);
    }

    public void delete(int id) {
        User user = requireUser(id);
        // Donation and adoption records must keep their donor / adopter.
        for (Donation donation : model.getAllDonations()) {
            if (donation.getDonor() == user) {
                throw new IllegalStateException("Cannot delete " + user.getName() + ": they have donation records.");
            }
        }
        for (AdoptionRequest request : model.getAllAdoptions()) {
            if (request.getAdopter() == user) {
                throw new IllegalStateException("Cannot delete " + user.getName() + ": they have adoption requests.");
            }
        }
        for (Event event : model.getAllEvents()) {
            event.removeUser(user);
        }
        if (user instanceof Admin) {
            donationCenter.detach(user);
        }
        model.deleteUser(user.getId());
        database.save(model);
    }

    public Map<String, Object> logHours(int id, Map<String, Object> body) {
        Volunteer volunteer = requireVolunteer(id);
        double hours = ServiceUtil.requirePositiveDouble(body, "hours", "Hours worked");
        volunteer.logHours(hours);
        database.save(model);
        return ModelMaps.userToPublicMap(volunteer);
    }

    public String certificate(int id) {
        Volunteer volunteer = requireVolunteer(id);
        if (volunteer.getHoursWorked() == 0) {
            throw new IllegalArgumentException(volunteer.getName() + " has no logged hours yet. Log hours first.");
        }
        return volunteer.generateCertificate();
    }

    // Self-service profile update (all fields required, like the settings form).
    public Map<String, Object> updateProfile(int id, Map<String, Object> body) {
        User user = requireUser(id);
        String name = ServiceUtil.requireText(body, "name", "Name");
        String email = requireValidEmail(body);
        requireUniqueEmail(email, id);
        String phone = requireValidPhone(body);
        user.setPreferredChannels(requireChannels(body));
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        if (user instanceof Adopter) {
            ((Adopter) user).setHomeType(ServiceUtil.requireChoice(body, "homeType",
                    Arrays.asList(HOME_TYPES), "Home type"));
        }
        database.save(model);
        return ModelMaps.userToPublicMap(user);
    }

    // The logged-in user's notification history, grouped by channel.
    public Map<String, Object> notifications(int id) {
        User user = requireUser(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("email", user.getEmailNotifications());
        result.put("sms", user.getPhoneNotifications());
        result.put("social", user.getSocialMediaNotifications());
        result.put("inApp", user.getInAppNotifications());
        return result;
    }

    // ============================== helpers ==============================

    private User requireUser(int id) {
        User user = model.getUser(id);
        ServiceUtil.requireFound(user, "No user with that ID.");
        return user;
    }

    private Volunteer requireVolunteer(int id) {
        User user = requireUser(id);
        if (!(user instanceof Volunteer)) {
            throw new IllegalArgumentException("That ID is not a volunteer.");
        }
        return (Volunteer) user;
    }

    private AbstractUserFactory findUserFactory(String role) {
        for (AbstractUserFactory userFactory : userFactories) {
            if (userFactory.getUserType().equals(role)) {
                return userFactory;
            }
        }
        throw new IllegalArgumentException("Unknown user role: " + role);
    }

    private String requireValidEmail(Map<String, Object> body) {
        String email = ServiceUtil.requireText(body, "email", "Email");
        if (!Validator.isValidEmail(email)) {
            throw new IllegalArgumentException(Validator.EMAIL_RULE);
        }
        return email;
    }

    private String requireValidPhone(Map<String, Object> body) {
        String phone = ServiceUtil.requireText(body, "phone", "Phone");
        if (!Validator.isValidPhone(phone)) {
            throw new IllegalArgumentException(Validator.PHONE_RULE);
        }
        return phone;
    }

    private void requireUniqueEmail(String email, int exceptUserId) {
        for (User existing : model.getAllUsers()) {
            if (existing.getId() != exceptUserId && existing.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalStateException("An account with this email already exists.");
            }
        }
    }

    private List<String> requireChannels(Map<String, Object> body) {
        List<String> channels = ModelMaps.textList(body, "channels");
        if (channels.isEmpty()) {
            throw new IllegalArgumentException("Select at least one notification channel.");
        }
        if (!supportedChannels().containsAll(channels)) {
            throw new IllegalArgumentException("Select valid notification channels.");
        }
        return channels;
    }

    // Volunteer skill/availability and adopter home type. When creating, the
    // role-specific fields are required; when updating they are optional.
    private void applyRoleDetails(User user, Map<String, Object> body, boolean creating) {
        if (user instanceof Volunteer) {
            Volunteer volunteer = (Volunteer) user;
            if (body.containsKey("skill")) {
                volunteer.setSkill(ServiceUtil.requireChoice(body, "skill",
                        model.getVolunteerSkills().getAll(), "Skill"));
            } else if (creating) {
                volunteer.setSkill(ServiceUtil.requireChoice(body, "skill",
                        model.getVolunteerSkills().getAll(), "Skill"));
            }
            if (body.containsKey("availability")) {
                volunteer.setAvailability(ServiceUtil.requireText(body, "availability", "Availability"));
            } else if (creating) {
                volunteer.setAvailability(ServiceUtil.requireText(body, "availability", "Availability"));
            }
        } else if (user instanceof Adopter) {
            if (body.containsKey("homeType") || creating) {
                ((Adopter) user).setHomeType(ServiceUtil.requireChoice(body, "homeType",
                        Arrays.asList(HOME_TYPES), "Home type"));
            }
        }
    }
}
