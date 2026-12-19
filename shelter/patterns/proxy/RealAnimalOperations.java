package shelter.patterns.proxy;

import shelter.model.Animal;
import shelter.patterns.template.AnimalCareProcesses;

// PROXY pattern - the "real subject": does the actual work on an Animal.
public class RealAnimalOperations implements AnimalOperations {
    private final Animal animal;

    public RealAnimalOperations(Animal animal) {
        this.animal = animal;
    }

    @Override public Animal view() { return animal; }
    @Override public void setName(String name) { animal.setName(name); }
    @Override public void setSpecies(String species) { animal.setSpecies(species); }
    @Override public void setBreed(String breed) { animal.setBreed(breed); }
    @Override public void setAge(int age) { animal.setAge(age); }
    @Override public void setHealthStatus(String healthStatus) { animal.setHealthStatus(healthStatus); }
    @Override public void setNeeds(String needs) { animal.setNeeds(needs); }
    @Override public void setIcon(String icon) { animal.setIcon(icon); }
    @Override public void setStatus(String status) { animal.setStatus(status); }

    @Override
    public String recordCare(String item, int quantity) {
        return AnimalCareProcesses.forSpecies(animal.getSpecies()).careFor(animal, item, quantity);
    }
}
