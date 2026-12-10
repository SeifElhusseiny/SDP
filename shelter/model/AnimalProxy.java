
package shelter.model;

public class AnimalProxy {

    private Animal realAnimal;

    private final int id;
    private final String name;
    private final String species;
    private final String breed;
    private final int age;
    private final String healthStatus;

    public AnimalProxy(int id, String name, String species,
                       String breed, int age, String healthStatus) {

        this.id = id;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.healthStatus = healthStatus;
    }

    // Create the real Animal only when needed.
    private Animal getRealAnimal() {
        if (realAnimal == null) {
            realAnimal = new Animal(
                    id, name, species, breed, age, healthStatus
            );

            System.out.println("Loading animal information...");
        }

        return realAnimal;
    }

    public String getName() {
        return getRealAnimal().getName();
    }

    public String getSpecies() {
        return getRealAnimal().getSpecies();
    }

    public String getHealthStatus() {
        return getRealAnimal().getHealthStatus();
    }

    public Animal getAnimal() {
        return getRealAnimal();
    }
}
