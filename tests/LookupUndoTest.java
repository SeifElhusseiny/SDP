import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.model.ShelterModel;
import shelter.service.LookupService;

// Run from an empty working directory: it writes ./data.
public class LookupUndoTest {
    public static void main(String[] args) throws Exception {
        ShelterModel model = ShelterModel.getInstance();
        LookupService lookups = new LookupService(model, JsonDatabase.getInstance());
        List<String> original = lookups.listValues("Species");

        expectFailure(lookups::undo, "Nothing to undo.");
        if (!lookups.history().isEmpty()) {
            throw new AssertionError("History should start empty.");
        }

        lookups.addValue("Species", Map.of("value", "Hamster"));
        lookups.updateValue("Species", 0, Map.of("value", "Puppy"));
        lookups.deleteValue("Species", 1);
        if (lookups.history().size() != 3) {
            throw new AssertionError("History should hold 3 commands.");
        }
        check(lookups.listValues("Species").equals(List.of("Puppy", "Rabbit", "Bird", "Hamster")), "after changes");

        lookups.undo();
        check(lookups.listValues("Species").equals(List.of("Puppy", "Cat", "Rabbit", "Bird", "Hamster")), "undo delete");
        lookups.undo();
        lookups.undo();
        check(lookups.listValues("Species").equals(original), "back to original");
        String saved = Files.readString(Path.of("data", "lookups.json"));
        if (!saved.contains("\"Dog\"") || saved.contains("Hamster") || saved.contains("Puppy")) {
            throw new AssertionError("Undo must be saved to lookups.json: " + saved);
        }
        expectFailure(lookups::undo, "Nothing to undo.");

        expectFailure(() -> lookups.addValue("Species", Map.of("value", "Dog")), "That value already exists.");
        if (!lookups.history().isEmpty()) {
            throw new AssertionError("Failed change must not enter history.");
        }
        System.out.println("Lookup undo passed.");
    }

    private static void check(boolean ok, String step) {
        if (!ok) {
            throw new AssertionError("Wrong table state: " + step);
        }
    }

    private static void expectFailure(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalStateException exception) {
            if (message.equals(exception.getMessage())) {
                return;
            }
            throw exception;
        }
        throw new AssertionError("Expected: " + message);
    }
}
