package shelter.patterns.template;

import shelter.model.Adopter;
import shelter.model.AdoptionRequest;
import shelter.model.Animal;
import shelter.model.CareRecord;

// Animals that are not fully healthy or have special needs: the shelter must be
// able to phone the adopter for follow-ups, a final vet check-up is recorded,
// and the adopter is reminded of the animal's needs.
public class SpecialAdoptionProcess extends AdoptionProcess {

    @Override
    protected void verifyAdopter(Adopter adopter, Animal animal) {
        if (adopter.getPhone() == null || adopter.getPhone().isBlank()) {
            throw new IllegalStateException(animal.getName()
                    + " needs special care, so the adopter must have a phone number for follow-up calls.");
        }
    }

    @Override
    protected void prepareAnimal(AdoptionRequest request) {
        request.getAnimal().addCareRecord(new CareRecord("Vet check-up", 1));
    }

    @Override
    protected void notifyAdopter(AdoptionRequest request) {
        super.notifyAdopter(request);
        Animal animal = request.getAnimal();
        String needs = animal.getNeeds() == null || animal.getNeeds().isBlank() ? "" : " Needs: " + animal.getNeeds() + ".";
        request.getAdopter().update(animal.getName() + " had a final vet check-up before going home. Health: "
                + animal.getHealthStatus() + "." + needs + " The shelter will call you for a follow-up.");
    }

    @Override
    public String getName() {
        return "Special-care adoption";
    }
}
