package shelter.patterns.adapter;

import java.util.Objects;

import shelter.model.Animal;

public class PetPortalAdapter implements AnimalListingPublisher {
    private final PetPortalApi api;

    public PetPortalAdapter(PetPortalApi api) {
        this.api = Objects.requireNonNull(api, "PetPortal API cannot be null.");
    }

    @Override
    public void publish(Animal animal) {
        Objects.requireNonNull(animal, "Animal cannot be null.");
        String title = "Adopt " + animal.getName();
        String description = animal.getName() + " is a " + animal.getAge() + "-year-old "
                + animal.getBreed() + " (" + animal.getSpecies() + "). Health: "
                + animal.getHealthStatus() + ". Needs: " + animal.getNeeds() + ".";
        String[] tags = {animal.getSpecies(), animal.getBreed(), animal.getStatus()};
        api.uploadListing(title, description, tags);
    }
}
