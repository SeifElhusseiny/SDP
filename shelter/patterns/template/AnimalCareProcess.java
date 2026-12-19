package shelter.patterns.template;

import shelter.model.Animal;
import shelter.model.CareRecord;

// TEMPLATE METHOD pattern: recording care for an animal always follows the
// same steps; each species fills in its own advice.
public abstract class AnimalCareProcess {

    // The template method. Returns a short summary for the person who recorded the care.
    public final String careFor(Animal animal, String item, int quantity) {
        recordCare(animal, item, quantity);
        String healthChange = updateHealthStatus(animal, item);
        return "Recorded " + quantity + " x " + item + " for " + animal.getName() + "." + healthChange
                + " Tip: " + careTip(item);
    }

    // Step 1 (same for everyone).
    protected void recordCare(Animal animal, String item, int quantity) {
        animal.addCareRecord(new CareRecord(item, quantity));
    }

    // Step 2 (hook): medical care moves a sick or injured animal to "Recovering".
    protected String updateHealthStatus(Animal animal, String item) {
        boolean medical = item.equals("Medicine") || item.equals("Vaccine") || item.equals("Vet check-up");
        String health = animal.getHealthStatus();
        if (medical && (health.equals("Sick") || health.equals("Injured"))) {
            animal.setHealthStatus("Recovering");
            return " Health changed from " + health + " to Recovering.";
        }
        return "";
    }

    // Step 3 (differs per species).
    protected abstract String careTip(String item);
}
