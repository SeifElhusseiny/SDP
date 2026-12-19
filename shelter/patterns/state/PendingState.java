package shelter.patterns.state;

import shelter.model.AdoptionRequest;
import shelter.model.Animal;

// A new request waits here until an admin approves or rejects it.
public class PendingState implements AdoptionState {

    @Override
    public String getName() {
        return "Pending";
    }

    @Override
    public void approve(AdoptionRequest request) {
        Animal animal = request.getAnimal();
        if (!animal.getStatus().equals("Available")) {
            throw new IllegalStateException(animal.getName() + " is no longer available.");
        }
        animal.setStatus("Adopted");
        request.setState(new ApprovedState());
        request.getAdopter().update("Your adoption of " + animal.getName() + " was approved! Total: "
                + request.getAdoptionPackage().getCost() + " EGP");
    }

    @Override
    public void reject(AdoptionRequest request) {
        request.setState(new RejectedState());
        request.getAdopter().update("Sorry, your adoption request for " + request.getAnimal().getName()
                + " was rejected.");
    }

    @Override
    public boolean isFinal() {
        return false;
    }
}
