package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - the State: what an adoption request does depends on the state it is in.
// Each concrete state moves the request to the next state itself.
public interface AdoptionState {
    String getName();

    void approve(AdoptionRequest request);

    void reject(AdoptionRequest request);

    void complete(AdoptionRequest request);
}
