package shelter.patterns.template;

import shelter.model.Adopter;
import shelter.model.Animal;

// Healthy animals without special needs: the adopter just needs a way to be reached.
public class StandardAdoptionProcess extends AdoptionProcess {

    @Override
    protected void verifyAdopter(Adopter adopter, Animal animal) {
        boolean hasEmail = adopter.getEmail() != null && !adopter.getEmail().isBlank();
        boolean hasPhone = adopter.getPhone() != null && !adopter.getPhone().isBlank();
        if (!hasEmail && !hasPhone) {
            throw new IllegalStateException(adopter.getName() + " has no email or phone on file.");
        }
    }

    @Override
    public String getName() {
        return "Standard adoption";
    }
}
