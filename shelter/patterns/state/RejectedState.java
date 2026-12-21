package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - Concrete State: the request was turned down; nothing else can happen.
public class RejectedState implements AdoptionState {
    @Override
    public String getName() {
        return "Rejected";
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
        throw new IllegalStateException("This request is already " + getName() + ".");
    }
}
