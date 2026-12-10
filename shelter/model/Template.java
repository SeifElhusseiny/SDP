
package shelter.model;

// ==========================================
// TEMPLATE METHOD 1: ANIMAL CARE
// ==========================================

abstract class AnimalCareTemplate {

    // Template Method: Defines the fixed care workflow.
    public final void careForAnimal(Animal animal) {

        System.out.println("\n=== Animal Care Process ===");

        examineAnimal(animal);

        provideTreatment(animal);

        provideFood(animal);

        updateHealthStatus(animal);

        System.out.println("Animal care completed successfully!");
    }

    protected void examineAnimal(Animal animal) {
        System.out.println("Examining: " + animal.getName());
        System.out.println("Current health: " + animal.getHealthStatus());
    }

    // Different animals may need different treatments.
    protected abstract void provideTreatment(Animal animal);

    protected void provideFood(Animal animal) {
        System.out.println("Providing food for " + animal.getName());
    }

    protected abstract void updateHealthStatus(Animal animal);
}


// Dog care implementation
class DogCare extends AnimalCareTemplate {

    @Override
    protected void provideTreatment(Animal animal) {
        System.out.println("Providing vaccination and medical treatment for dog.");
    }

    @Override
    protected void updateHealthStatus(Animal animal) {
        animal.setHealthStatus("Recovering");
        System.out.println("Dog health status updated.");
    }
}


// Cat care implementation
class CatCare extends AnimalCareTemplate {

    @Override
    protected void provideTreatment(Animal animal) {
        System.out.println("Providing parasite treatment and examination for cat.");
    }

    @Override
    protected void updateHealthStatus(Animal animal) {
        animal.setHealthStatus("Healthy");
        System.out.println("Cat health status updated.");
    }
}


// ==========================================
// TEMPLATE METHOD 2: ANIMAL ADOPTION
// ==========================================

abstract class AnimalAdoptionTemplate {

    // Template Method: Defines the adoption workflow.
    public final void adoptAnimal(Animal animal, String adopterName) {

        System.out.println("\n=== Animal Adoption Process ===");

        checkAvailability(animal);

        verifyAdopter(adopterName);

        prepareAnimal(animal);

        completeAdoption(animal);

        System.out.println("Adoption process completed!");
    }

    protected void checkAvailability(Animal animal) {

        if (!"Available".equals(animal.getStatus())) {
            throw new IllegalStateException(
                "Animal is not available for adoption."
            );
        }

        System.out.println("Animal is available for adoption.");
    }

    // Different adoption types may have different verification rules.
    protected abstract void verifyAdopter(String adopterName);

    protected void prepareAnimal(Animal animal) {
        System.out.println("Preparing " + animal.getName() + " for adoption.");
    }

    protected void completeAdoption(Animal animal) {
        animal.setStatus("Adopted");
        System.out.println("Animal status changed to Adopted.");
    }
}


// Standard adoption implementation
class StandardAdoption extends AnimalAdoptionTemplate {

    @Override
    protected void verifyAdopter(String adopterName) {

        if (adopterName == null || adopterName.isBlank()) {
            throw new IllegalArgumentException(
                "Adopter name is required."
            );
        }

        System.out.println(
            "Verifying adopter: " + adopterName
        );
    }
}


// Special adoption implementation
class SpecialAdoption extends AnimalAdoptionTemplate {

    @Override
    protected void verifyAdopter(String adopterName) {

        if (adopterName == null || adopterName.isBlank()) {
            throw new IllegalArgumentException(
                "Adopter information is required."
            );
        }

        System.out.println(
            "Performing additional adopter verification for: "
            + adopterName
        );

        System.out.println("Checking special adoption requirements.");
    }
}


// ==========================================
// MAIN CLASS - TESTING BOTH TEMPLATES
// ==========================================

public class AnimalTemplates {

    public static void main(String[] args) {

        // Create animals
        Animal dog = new Animal(
            1, "Buddy", "Dog", "Golden Retriever", 3, "Sick"
        );

        Animal cat = new Animal(
            2, "Luna", "Cat", "Persian", 2, "Recovering"
        );

        // ----------------------------------
        // TEST 1: ANIMAL CARE TEMPLATE
        // ----------------------------------

        AnimalCareTemplate dogCare = new DogCare();
        AnimalCareTemplate catCare = new CatCare();

        dogCare.careForAnimal(dog);
        catCare.careForAnimal(cat);

        // ----------------------------------
        // TEST 2: ANIMAL ADOPTION TEMPLATE
        // ----------------------------------

        AnimalAdoptionTemplate standardAdoption =
            new StandardAdoption();

        AnimalAdoptionTemplate specialAdoption =
            new SpecialAdoption();

        standardAdoption.adoptAnimal(dog, "Huss");

        specialAdoption.adoptAnimal(cat, "Moaz");
    }
}
