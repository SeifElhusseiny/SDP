package shelter.patterns.template;

import shelter.model.Animal;

// Picks the adoption process that fits the animal.
public final class AdoptionProcesses {

    private AdoptionProcesses() {
    }

    public static AdoptionProcess forAnimal(Animal animal) {
        boolean hasNeeds = animal.getNeeds() != null && !animal.getNeeds().isBlank()
                && !animal.getNeeds().equals("-") && !animal.getNeeds().equalsIgnoreCase("none");
        if (hasNeeds || !"Healthy".equals(animal.getHealthStatus())) {
            return new SpecialAdoptionProcess();
        }
        return new StandardAdoptionProcess();
    }
}
