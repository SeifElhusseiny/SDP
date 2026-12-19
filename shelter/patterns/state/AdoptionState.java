package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern: an adoption request behaves differently depending on its
// current state. Each state decides what approve() and reject() do, so the
// request itself never needs an if/else chain over a status string.
public interface AdoptionState {

    // Name shown in the UI and saved in the JSON database ("Pending", ...).
    String getName();

    void approve(AdoptionRequest request);

    void reject(AdoptionRequest request);

    // Only a pending request can still change.
    default boolean isFinal() {
        return true;
    }
}
