package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// Final state: the animal has gone home, nothing can change any more.
public class ApprovedState implements AdoptionState {

    @Override
    public String getName() {
        return "Approved";
    }

    @Override
    public void approve(AdoptionRequest request) {
        throw new IllegalStateException("This request is already Approved.");
    }

    @Override
    public void reject(AdoptionRequest request) {
        throw new IllegalStateException("This request is already Approved and cannot be rejected.");
    }
}
