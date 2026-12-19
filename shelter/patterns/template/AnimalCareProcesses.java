package shelter.patterns.template;

// Picks the care process for a species.
public final class AnimalCareProcesses {

    private AnimalCareProcesses() {
    }

    public static AnimalCareProcess forSpecies(String species) {
        if ("Dog".equalsIgnoreCase(species)) {
            return new DogCareProcess();
        }
        if ("Cat".equalsIgnoreCase(species)) {
            return new CatCareProcess();
        }
        return new GeneralCareProcess();
    }
}
