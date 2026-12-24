package shelter.patterns.template;

import shelter.model.Animal;
import shelter.model.CareRecord;

// TEMPLATE METHOD pattern - ConcreteClass for dogs.
public class DogCare extends AnimalCareTemplate {

    @Override
    protected CareRecord provideTreatment(Animal animal) {
        return new CareRecord("Dog vaccination", 1);
    }

    @Override
    protected CareRecord provideFood(Animal animal) {
        return new CareRecord("Food", 2);
    }

    @Override
    protected CareRecord updateHealthStatus(Animal animal) {
        if ("Sick".equals(animal.getHealthStatus()) || "Injured".equals(animal.getHealthStatus())) {
            animal.setHealthStatus("Recovering");
        } else {
            animal.setHealthStatus("Healthy");
        }
        return new CareRecord("Grooming", 1);
    }
}
