package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - the State: one class per stage of an adoption request.
// Each state decides what approve / reject / complete do, and moves the request
// to the next state itself with request.setState(...).
public interface AdoptionState {
    String getName();

    void approve(AdoptionRequest request);

    void reject(AdoptionRequest request);

    void complete(AdoptionRequest request);
}
