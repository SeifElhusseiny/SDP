package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// Final state: the request was turned down.
public class RejectedState implements AdoptionState {

    @Override
    public String getName() {
        return "Rejected";
    }

    @Override
    public void approve(AdoptionRequest request) {
        throw new IllegalStateException("This request is already Rejected and cannot be approved.");
    }

    @Override
    public void reject(AdoptionRequest request) {
        throw new IllegalStateException("This request is already Rejected.");
    }
}
