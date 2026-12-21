import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import shelter.database.Json;
import shelter.database.JsonDatabase;
import shelter.model.Adopter;
import shelter.model.AdoptionRequest;
import shelter.model.Animal;
import shelter.model.ShelterModel;
import shelter.patterns.strategy.NotificationService;
import shelter.service.AdoptionService;

public class AdoptionNotificationPersistenceTest {
    public static void main(String[] args) throws Exception {
        if (Files.exists(Path.of("data"))) {
            throw new IllegalStateException("Run this test from an empty temporary directory.");
        }

        ShelterModel model = ShelterModel.getInstance();
        JsonDatabase database = JsonDatabase.getInstance();
        Adopter adopter = new Adopter(1, "Adopter", "adopter@example.com", "01012345678",
                List.of("Email", "SMS"));
        Animal approvedAnimal = new Animal(1, "Max", "Dog", "Mixed", 2, "Healthy");
        Animal rejectedAnimal = new Animal(2, "Luna", "Cat", "Mixed", 2, "Healthy");
        model.addUser(adopter);
        model.addAnimal(approvedAnimal);
        model.addAnimal(rejectedAnimal);
        model.addAdoption(new AdoptionRequest(1, adopter, approvedAnimal, List.of()));
        model.addAdoption(new AdoptionRequest(2, adopter, rejectedAnimal, List.of()));

        AdoptionService service = new AdoptionService(model, database, new NotificationService());
        service.approve(1);
        assertSavedNotification("Your adoption of Max was approved");
        service.reject(2);
        assertSavedNotification("your adoption request for Luna was rejected");
        System.out.println("Adoption notification persistence passed.");
    }

    private static void assertSavedNotification(String expected) throws Exception {
        Object parsed = Json.parse(Files.readString(Path.of("data", "users.json")));
        if (!(parsed instanceof List<?>)) {
            throw new AssertionError("Saved users must be a list.");
        }
        List<?> users = (List<?>) parsed;
        if (users.size() != 1 || !(users.get(0) instanceof Map<?, ?>)) {
            throw new AssertionError("Expected one saved adopter.");
        }
        Map<?, ?> user = (Map<?, ?>) users.get(0);
        for (String channel : List.of("emailNotifications", "phoneNotifications")) {
            Object value = user.get(channel);
            if (!(value instanceof List<?>)
                    || ((List<?>) value).stream().noneMatch(message -> message.toString().contains(expected))) {
                throw new AssertionError("Missing saved " + channel + " message: " + expected);
            }
        }
    }
}
