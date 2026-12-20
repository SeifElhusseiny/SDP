package shelter.patterns.state;

import shelter.model.AdoptionRequest;
import shelter.model.Animal;

// STATE pattern - ConcreteState: waiting for the admin's decision.
public class PendingState implements AdoptionState {
    @Override
    public String getName() {
        return "Pending";
    }

    // Pending -> Approved, and the animal becomes "Adopted".
    @Override
    public void approve(AdoptionRequest request) {
        Animal animal = request.getAnimal();
        if (!animal.getStatus().equals("Available")) {
            throw new IllegalStateException(animal.getName() + " is no longer available.");
        }
        animal.setStatus("Adopted");
        request.setState(new ApprovedState());
    }

    // Pending -> Rejected.
    @Override
    public void reject(AdoptionRequest request) {
        request.setState(new RejectedState());
    }

    // A request must be approved before it can be completed.
    @Override
    public void complete(AdoptionRequest request) {
        throw new IllegalStateException("This request is already " + getName() + ".");
    }
}
