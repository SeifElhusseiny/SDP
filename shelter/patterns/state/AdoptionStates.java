package shelter.patterns.state;

import java.util.Arrays;
import java.util.List;

// STATE pattern - helper used only when loading saved requests:
// turns the saved status text back into its state object, so the JSON format stays the same.
public final class AdoptionStates {
    private AdoptionStates() {
    }

    public static AdoptionState fromName(String name) {
        List<AdoptionState> states = Arrays.asList(new PendingState(), new ApprovedState(),
                new RejectedState(), new CompletedState());
        for (AdoptionState state : states) {
            if (state.getName().equals(name)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unknown adoption status: " + name);
    }
}
