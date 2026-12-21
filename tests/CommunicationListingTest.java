import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import shelter.database.JsonDatabase;
import shelter.model.Adopter;
import shelter.model.Animal;
import shelter.model.ShelterModel;
import shelter.patterns.adapter.PetPortalAdapter;
import shelter.patterns.adapter.PetPortalApi;
import shelter.patterns.strategy.NotificationService;
import shelter.service.CommunicationService;

public class CommunicationListingTest {
    public static void main(String[] args) {
        if (Files.exists(Path.of("data"))) {
            throw new IllegalStateException("Run this test from an empty temporary directory.");
        }

        ShelterModel model = ShelterModel.getInstance();
        JsonDatabase database = JsonDatabase.getInstance();
        CommunicationService service = new CommunicationService(model, database,
                new NotificationService(), List.of(), new PetPortalAdapter(new PetPortalApi()));

        assertResult(service.postAvailableAnimals(), 0, 0);

        Adopter subscriber = new Adopter(1, "Subscriber", "subscriber@example.com", "123", List.of("Social media"));
        model.addUser(subscriber);
        model.addAnimal(new Animal(1, "Luna", "Cat", "Siamese", 3, "Healthy"));
        Animal unavailable = new Animal(2, "Max", "Dog", "Mixed", 5, "Recovering");
        unavailable.setStatus("Under treatment");
        model.addAnimal(unavailable);
        model.addAnimal(new Animal(3, "Milo", "Dog", "Mixed", 2, "Healthy"));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        Map<String, Object> result;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            result = service.postAvailableAnimals();
        } finally {
            System.setOut(original);
        }
        assertResult(result, 2, 2);
        List<String> listings = output.toString(StandardCharsets.UTF_8).lines()
                .filter(line -> line.startsWith("[PetPortal]")).toList();
        if (listings.size() != 2 || !listings.get(0).contains("Adopt Luna")
                || !listings.get(1).contains("Adopt Milo")
                || listings.stream().anyMatch(line -> line.contains("Max"))) {
            throw new AssertionError("Unexpected portal listings: " + listings);
        }
        if (subscriber.getSocialMediaNotifications().size() != 2) {
            throw new AssertionError("Existing social-media notifications were not delivered.");
        }

        CommunicationService failingService = new CommunicationService(model, database,
                new NotificationService(), List.of(), animal -> {
                    throw new IllegalStateException("Publishing failed");
                });
        try {
            failingService.postAvailableAnimals();
            throw new AssertionError("Publisher failures must propagate.");
        } catch (IllegalStateException expected) {
            if (!"Publishing failed".equals(expected.getMessage())) {
                throw expected;
            }
        }
        System.out.println("Communication listing integration passed.");
    }

    private static void assertResult(Map<String, Object> result, int posted, int delivered) {
        if (!Objects.equals(result.get("recipient"), "social media")
                || !Objects.equals(result.get("posted"), posted)
                || !Objects.equals(result.get("delivered"), delivered)) {
            throw new AssertionError("Unexpected result: " + result);
        }
    }
}
