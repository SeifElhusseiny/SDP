package shelter.patterns.proxy;

import java.util.function.IntFunction;

import shelter.model.Animal;

// PROXY pattern - a VIRTUAL proxy. It is created with only the animal's ID;
// the animal is looked up the first time it is really needed. If the
// protection proxy in front of it refuses the call, the lookup never happens.
public class AnimalProxy implements AnimalOperations {
    private final int animalId;
    private final IntFunction<Animal> loader;
    private RealAnimalOperations real;

    public AnimalProxy(int animalId, IntFunction<Animal> loader) {
        this.animalId = animalId;
        this.loader = loader;
    }

    private RealAnimalOperations real() {
        if (real == null) {
            Animal animal = loader.apply(animalId);
            if (animal == null) {
                throw new IllegalArgumentException("No animal with that ID.");
            }
            real = new RealAnimalOperations(animal);
        }
        return real;
    }

    public boolean isLoaded() {
        return real != null;
    }

    @Override public Animal view() { return real().view(); }
    @Override public void setName(String name) { real().setName(name); }
    @Override public void setSpecies(String species) { real().setSpecies(species); }
    @Override public void setBreed(String breed) { real().setBreed(breed); }
    @Override public void setAge(int age) { real().setAge(age); }
    @Override public void setHealthStatus(String healthStatus) { real().setHealthStatus(healthStatus); }
    @Override public void setNeeds(String needs) { real().setNeeds(needs); }
    @Override public void setIcon(String icon) { real().setIcon(icon); }
    @Override public void setStatus(String status) { real().setStatus(status); }
    @Override public String recordCare(String item, int quantity) { return real().recordCare(item, quantity); }
}
