package shelter.patterns.template;

import shelter.model.Adopter;
import shelter.model.AdoptionRequest;
import shelter.model.Animal;

// TEMPLATE METHOD pattern: the fixed steps of handing an animal over to its
// new family. complete() is final, so the order can never change; subclasses
// only fill in the steps that differ between standard and special adoptions.
public abstract class AdoptionProcess {

    // The template method.
    public final void complete(AdoptionRequest request) {
        Animal animal = request.getAnimal();
        checkAvailability(animal);
        verifyAdopter(request.getAdopter(), animal);
        prepareAnimal(request);
        handOver(animal);
        notifyAdopter(request);
    }

    // Step 1 (same for everyone): the animal must still be available.
    protected void checkAvailability(Animal animal) {
        if (!"Available".equals(animal.getStatus())) {
            throw new IllegalStateException(animal.getName() + " is no longer available.");
        }
    }

    // Step 2 (differs): what we require from the adopter.
    protected abstract void verifyAdopter(Adopter adopter, Animal animal);

    // Step 3 (hook): optional preparation before the animal leaves. Default: nothing extra.
    protected void prepareAnimal(AdoptionRequest request) {
    }

    // Step 4 (same for everyone).
    protected void handOver(Animal animal) {
        animal.setStatus("Adopted");
    }

    // Step 5 (differs): the message the adopter receives.
    protected void notifyAdopter(AdoptionRequest request) {
        request.getAdopter().update("Your adoption of " + request.getAnimal().getName() + " was approved! Total: "
                + request.getAdoptionPackage().getCost() + " EGP");
    }

    // Used in messages and by the API to show which process ran.
    public abstract String getName();
}
