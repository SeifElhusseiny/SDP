import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

import shelter.model.Animal;
import shelter.patterns.adapter.AnimalListingPublisher;
import shelter.patterns.adapter.PetPortalAdapter;
import shelter.patterns.adapter.PetPortalApi;

public class PetPortalAdapterTest {
    public static void main(String[] args) {
        RecordingApi api = new RecordingApi();
        AnimalListingPublisher publisher = new PetPortalAdapter(api);
        Animal animal = new Animal(7, "Luna", "Cat", "Siamese", 3, "Recovering");
        animal.setNeeds("Medication");
        animal.setStatus("Under treatment");

        publisher.publish(animal);
        assertEquals("Adopt Luna", api.title);
        assertEquals("Luna is a 3-year-old Siamese (Cat). Health: Recovering. Needs: Medication.",
                api.description);
        if (!Arrays.equals(new String[] {"Cat", "Siamese", "Under treatment"}, api.tags)) {
            throw new AssertionError("Unexpected tags: " + Arrays.toString(api.tags));
        }
        assertEquals(1, api.calls);

        animal.setName("Milo");
        animal.setStatus("Available");
        publisher.publish(animal);
        assertEquals("Adopt Milo", api.title);
        assertEquals("Available", api.tags[2]);
        assertEquals(2, api.calls);

        expectNullFailure(() -> new PetPortalAdapter(null));
        expectNullFailure(() -> publisher.publish(null));
        assertEquals(2, api.calls);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            new PetPortalApi().uploadListing("Title", "Description", new String[] {"Cat", "Available"});
        } finally {
            System.setOut(original);
        }
        assertEquals("[PetPortal] Title | Description | Tags: [Cat, Available]" + System.lineSeparator(),
                output.toString(StandardCharsets.UTF_8));
        System.out.println("PetPortal adapter passed.");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void expectNullFailure(Runnable action) {
        try {
            action.run();
        } catch (NullPointerException expected) {
            return;
        }
        throw new AssertionError("Expected a null argument to be rejected.");
    }

    private static class RecordingApi extends PetPortalApi {
        private String title;
        private String description;
        private String[] tags;
        private int calls;

        @Override
        public void uploadListing(String title, String description, String[] tags) {
            this.title = title;
            this.description = description;
            this.tags = tags;
            calls++;
        }
    }
}
