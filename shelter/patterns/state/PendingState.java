package shelter.patterns.state;

import shelter.model.AdoptionRequest;
import shelter.patterns.template.AdoptionProcesses;

// A new request waits here until an admin approves or rejects it.
public class PendingState implements AdoptionState {

    @Override
    public String getName() {
        return "Pending";
    }

    @Override
    public void approve(AdoptionRequest request) {
        // TEMPLATE METHOD: the right adoption process (standard or special care)
        // runs its fixed steps; only if all of them succeed does the state change.
        AdoptionProcesses.forAnimal(request.getAnimal()).complete(request);
        request.setState(new ApprovedState());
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
