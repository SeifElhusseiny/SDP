package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - Concrete State: approved, waiting for the adopter to take the animal home.
public class ApprovedState implements AdoptionState {
    @Override
    public String getName() {
        return "Approved";
    }

    @Override
    public void approve(AdoptionRequest request) {
        throw new IllegalStateException("This request is already " + getName() + ".");
    }

    @Override
    public void reject(AdoptionRequest request) {
        throw new IllegalStateException("This request is already " + getName() + ".");
    }

    @Override
    public void complete(AdoptionRequest request) {
        request.setState(new CompletedState());
    }
}
