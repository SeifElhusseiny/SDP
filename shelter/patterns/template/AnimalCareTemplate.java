package shelter.patterns.template;

import java.util.ArrayList;
import java.util.List;

import shelter.model.Animal;
import shelter.model.CareRecord;

// TEMPLATE METHOD pattern - AbstractClass.
// Fixes the animal care routine skeleton in one final method; subclasses
// supply the species-specific treatment and health-status update steps.
public abstract class AnimalCareTemplate {

    // Template method: fixed workflow executed in exact order.
    public final List<CareRecord> careForAnimal(Animal animal) {
        List<CareRecord> records = new ArrayList<>();
        recordStep(animal, records, examine(animal));
        recordStep(animal, records, provideTreatment(animal));
        recordStep(animal, records, provideFood(animal));
        recordStep(animal, records, updateHealthStatus(animal));
        return records;
    }

    protected CareRecord examine(Animal animal) {
        return new CareRecord("Vet check-up", 1);
    }

    protected abstract CareRecord provideTreatment(Animal animal);

    protected CareRecord provideFood(Animal animal) {
        return new CareRecord("Food", 1);
    }

    protected abstract CareRecord updateHealthStatus(Animal animal);

    private void recordStep(Animal animal, List<CareRecord> records, CareRecord record) {
        if (record != null) {
            animal.addCareRecord(record);
            records.add(record);
        }
    }
}
