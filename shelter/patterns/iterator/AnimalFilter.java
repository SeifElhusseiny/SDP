package shelter.patterns.iterator;

import shelter.model.Animal;

// A condition used by FilteredAnimalIterator. The static helpers build the
// filters the system needs; and() combines them (e.g. available AND dogs).
@FunctionalInterface
public interface AnimalFilter {

    boolean accepts(Animal animal);

    static AnimalFilter all() {
        return animal -> true;
    }

    static AnimalFilter byStatus(String status) {
        return animal -> animal.getStatus().equals(status);
    }

    static AnimalFilter available() {
        return byStatus("Available");
    }

    // "All", empty or null means "no species filter".
    static AnimalFilter bySpecies(String species) {
        if (isAny(species)) {
            return all();
        }
        return animal -> animal.getSpecies().equalsIgnoreCase(species);
    }

    // "All", empty or null means "no health filter".
    static AnimalFilter byHealth(String health) {
        if (isAny(health)) {
            return all();
        }
        return animal -> animal.getHealthStatus().equalsIgnoreCase(health);
    }

    default AnimalFilter and(AnimalFilter other) {
        return animal -> accepts(animal) && other.accepts(animal);
    }

    private static boolean isAny(String value) {
        return value == null || value.isBlank() || value.equalsIgnoreCase("All");
    }
}
