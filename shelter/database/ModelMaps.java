package shelter.database;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.model.Adopter;
import shelter.model.AdoptionRequest;
import shelter.model.Animal;
import shelter.model.CareRecord;
import shelter.model.Donation;
import shelter.model.Donor;
import shelter.model.Event;
import shelter.model.User;
import shelter.model.Volunteer;
import shelter.model.VolunteerAssignment;
import shelter.patterns.observer.Observer;

// Shared conversion between model objects and plain Map/List structures.
// JsonDatabase uses it to write the JSON files and the web API uses it to
// build JSON responses, so both always agree on the same field names.
public final class ModelMaps {

    private ModelMaps() {
    }

    // ============================== MODEL TO MAP ==============================

    public static Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("role", user.getRole());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("passwordHash", user.getPasswordHash());
        map.put("channels", user.getPreferredChannels());
        map.put("emailNotifications", user.getEmailNotifications());
        map.put("phoneNotifications", user.getPhoneNotifications());
        map.put("socialMediaNotifications", user.getSocialMediaNotifications());
        map.put("inAppNotifications", user.getInAppNotifications());
        if (user instanceof Donor) {
            map.put("totalDonated", ((Donor) user).getTotalDonated());
        } else if (user instanceof Volunteer) {
            Volunteer volunteer = (Volunteer) user;
            map.put("skill", volunteer.getSkill());
            map.put("availability", volunteer.getAvailability());
            map.put("hoursWorked", volunteer.getHoursWorked());
        } else if (user instanceof Adopter) {
            map.put("homeType", ((Adopter) user).getHomeType());
        }
        return map;
    }

    // Same as userToMap but without the password hash, for API responses.
    public static Map<String, Object> userToPublicMap(User user) {
        Map<String, Object> map = new LinkedHashMap<>(userToMap(user));
        map.remove("passwordHash");
        return map;
    }

    public static Map<String, Object> animalToMap(Animal animal) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", animal.getId());
        map.put("name", animal.getName());
        map.put("species", animal.getSpecies());
        map.put("breed", animal.getBreed());
        map.put("age", animal.getAge());
        map.put("healthStatus", animal.getHealthStatus());
        map.put("status", animal.getStatus());
        map.put("needs", animal.getNeeds());
        map.put("icon", animal.getIcon());
        List<Object> care = new ArrayList<>();
        for (CareRecord record : animal.getCareRecords()) {
            Map<String, Object> recordMap = new LinkedHashMap<>();
            recordMap.put("item", record.getItem());
            recordMap.put("quantity", record.getQuantity());
            recordMap.put("date", record.getDate().toString());
            care.add(recordMap);
        }
        map.put("careRecords", care);
        return map;
    }

    public static Map<String, Object> eventToMap(Event event) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", event.getId());
        map.put("title", event.getTitle());
        map.put("category", event.getCategory());
        map.put("date", event.getDate());
        map.put("location", event.getLocation());
        map.put("capacity", event.getCapacity());
        map.put("requiredSkill", event.getRequiredSkill());
        List<Object> registered = new ArrayList<>();
        List<Object> attended = new ArrayList<>();
        for (Observer observer : event.getRegisteredUsers()) {
            User user = (User) observer;
            registered.add(user.getId());
            if (event.hasAttended(user)) {
                attended.add(user.getId());
            }
        }
        map.put("registeredUserIds", registered);
        map.put("attendedUserIds", attended);
        List<Object> assignments = new ArrayList<>();
        for (VolunteerAssignment assignment : event.getAssignments()) {
            Map<String, Object> assignmentMap = new LinkedHashMap<>();
            assignmentMap.put("volunteerId", assignment.getVolunteer().getId());
            assignmentMap.put("task", assignment.getTask());
            assignments.add(assignmentMap);
        }
        map.put("assignments", assignments);
        return map;
    }

    public static Map<String, Object> donationToMap(Donation donation) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", donation.getId());
        map.put("donorId", donation.getDonor().getId());
        map.put("type", donation.getType());
        map.put("amount", donation.getAmount());
        map.put("paymentMethod", donation.getPaymentMethod());
        map.put("date", donation.getDate().toString());
        return map;
    }

    public static Map<String, Object> adoptionToMap(AdoptionRequest request) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", request.getId());
        map.put("adopterId", request.getAdopter().getId());
        map.put("animalId", request.getAnimal().getId());
        map.put("addOns", request.getAddOns());
        map.put("status", request.getStatus());
        return map;
    }

    // ============================== VALUE HELPERS ==============================
    // Used when reading parsed JSON (data files or web request bodies).

    public static String text(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : value.toString();
    }

    public static int number(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException("Missing or invalid value for '" + key + "'.");
        }
        return ((Number) value).intValue();
    }

    public static double decimal(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException("Missing or invalid value for '" + key + "'.");
        }
        return ((Number) value).doubleValue();
    }

    public static List<String> textList(Map<String, Object> map, String key) {
        List<String> result = new ArrayList<>();
        Object value = map.get(key);
        if (value instanceof List) {
            for (Object item : (List<?>) value) {
                result.add(item.toString());
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> mapList(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof List ? (List<Map<String, Object>>) value : new ArrayList<>();
    }
}
