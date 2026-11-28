package shelter.service;

import java.util.List;
import java.util.Map;

import shelter.database.ModelMaps;

// Shared request validation helpers for the services.
// Every failure throws IllegalArgumentException with a message that the
// web layer forwards to the frontend, or IllegalStateException for
// conflicts with the current state of the data.
final class ServiceUtil {

    private ServiceUtil() {
    }

    static void requireFound(Object entity, String message) {
        if (entity == null) {
            throw new IllegalArgumentException(message);
        }
    }

    static String requireText(Map<String, Object> body, String field, String label) {
        String value = ModelMaps.text(body, field).trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value;
    }

    static String requireChoice(Map<String, Object> body, String field, List<String> options, String label) {
        String value = requireText(body, field, label);
        if (!options.contains(value)) {
            throw new IllegalArgumentException(label + " must be one of: " + String.join(", ", options) + ".");
        }
        return value;
    }

    static int requireInt(Map<String, Object> body, String field, int min, int max, String label) {
        Object value = body.get(field);
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(label + " is required and must be a number.");
        }
        int intValue = ((Number) value).intValue();
        if (intValue < min || intValue > max) {
            throw new IllegalArgumentException(label + " must be between " + min + " and " + max + ".");
        }
        return intValue;
    }

    static double requirePositiveDouble(Map<String, Object> body, String field, String label) {
        Object value = body.get(field);
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(label + " is required and must be a number.");
        }
        double doubleValue = ((Number) value).doubleValue();
        if (doubleValue <= 0) {
            throw new IllegalArgumentException(label + " must be greater than zero.");
        }
        return doubleValue;
    }
}
