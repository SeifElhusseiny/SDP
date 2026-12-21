package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - Concrete State: the animal went home; nothing else can happen.
public class CompletedState implements AdoptionState {
    @Override
    public String getName() {
        return "Completed";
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
