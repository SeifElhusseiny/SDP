package shelter.patterns.adapter;

import shelter.model.Animal;

public interface AnimalListingPublisher {
    void publish(Animal animal);
}
