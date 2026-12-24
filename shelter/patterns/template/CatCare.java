package shelter.patterns.template;

import shelter.model.Animal;
import shelter.model.CareRecord;

// TEMPLATE METHOD pattern - ConcreteClass for cats.
public class CatCare extends AnimalCareTemplate {

    @Override
    protected CareRecord provideTreatment(Animal animal) {
        return new CareRecord("Cat parasite treatment", 1);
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
