package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - ConcreteState: approved, waiting for the animal to go home.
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

    // Approved -> Completed.
    @Override
    public void complete(AdoptionRequest request) {
        request.setState(new CompletedState());
    }
}
