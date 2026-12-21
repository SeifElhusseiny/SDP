package shelter.patterns.state;

import shelter.model.AdoptionRequest;

// STATE pattern - Concrete State: the request is waiting for an admin.
public class PendingState implements AdoptionState {
    @Override
    public String getName() {
        return "Pending";
    }

    @Override
    public void approve(AdoptionRequest request) {
        if (!request.getAnimal().getStatus().equals("Available")) {
            throw new IllegalStateException(request.getAnimal().getName() + " is no longer available.");
        }
        request.getAnimal().setStatus("Adopted");
        request.setState(new ApprovedState());
    }

    @Override
    public void reject(AdoptionRequest request) {
        request.setState(new RejectedState());
    }

    @Override
    public void complete(AdoptionRequest request) {
        throw new IllegalStateException("This request is still " + getName() + "; approve it first.");
    }
}
