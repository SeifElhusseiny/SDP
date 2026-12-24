package shelter.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.database.ModelMaps;
import shelter.model.AdoptionRequest;
import shelter.model.Animal;
import shelter.model.CareRecord;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.patterns.iterator.AnimalCollection;
import shelter.patterns.iterator.AnimalIterator;
import shelter.patterns.proxy.AnimalRecord;
import shelter.patterns.proxy.ProtectiveAnimalProxy;
import shelter.patterns.template.AnimalCareTemplate;
import shelter.patterns.template.CatCare;
import shelter.patterns.template.DogCare;
import shelter.patterns.template.GeneralCare;

// View-agnostic animal operations. The web layer calls these methods with
// values taken from request bodies; no user input is read here.
public class AnimalService {
    private final ShelterModel model;
    private final JsonDatabase database;

    public AnimalService(ShelterModel model, JsonDatabase database) {
        this.model = model;
        this.database = database;
    }

    public List<Map<String, Object>> listAll() {
        List<Map<String, Object>> result = new ArrayList<>();
        AnimalIterator animals = new AnimalCollection(model.getAllAnimals()).createIterator();
        while (animals.hasNext()) {
            result.add(ModelMaps.animalToMap(animals.next()));
        }
        return result;
    }

    public List<Map<String, Object>> listAvailable() {
        List<Map<String, Object>> result = new ArrayList<>();
        AnimalIterator animals = new AnimalCollection(model.getAllAnimals()).createAvailableIterator();
        while (animals.hasNext()) {
            result.add(ModelMaps.animalToMap(animals.next()));
        }
        return result;
    }

    public Map<String, Object> get(int id) {
        Animal animal = requireAnimal(id);
        return ModelMaps.animalToMap(animal);
    }

    public Map<String, Object> add(Map<String, Object> body) {
        String name = ServiceUtil.requireText(body, "name", "Name");
        String species = ServiceUtil.requireChoice(body, "species", model.getSpecies().getAll(), "Species");
        int age = ServiceUtil.requireInt(body, "age", 0, 40, "Age");
        String health = ServiceUtil.requireChoice(body, "healthStatus", Arrays.asList(Animal.HEALTH), "Health status");
        Animal animal = new Animal(model.nextAnimalId(), name, species, ModelMaps.text(body, "breed"), age, health);
        String needs = ModelMaps.text(body, "needs").trim();
        if (!needs.isEmpty()) {
            animal.setNeeds(needs);
        }
        animal.setIcon(ModelMaps.text(body, "icon"));
        model.addAnimal(animal);
        database.save(model);
        return ModelMaps.animalToMap(animal);
    }

    // Only the provided fields are changed; missing fields keep their value.
    // PROXY: every edit goes through ProtectiveAnimalProxy so role permissions
    // are enforced in one place without calling Animal setters directly.
    public Map<String, Object> update(int id, Map<String, Object> body, User currentUser) {
        Animal animal = requireAnimal(id);
        ProtectiveAnimalProxy proxy = new ProtectiveAnimalProxy(animal, currentUser);
        proxy.requireEditAccess();
        boolean hasName = body.containsKey("name");
        boolean hasSpecies = body.containsKey("species");
        boolean hasBreed = body.containsKey("breed");
        boolean hasAge = body.containsKey("age");
        boolean hasIcon = body.containsKey("icon");
        boolean hasStatus = body.containsKey("status");
        boolean hasHealth = body.containsKey("healthStatus");
        boolean hasNeeds = body.containsKey("needs");

        // Check admin permission before validating admin-only fields so unauthorized
        // callers always receive 403 rather than 400.
        if (hasName || hasSpecies || hasBreed || hasAge || hasIcon || hasStatus) {
            proxy.requireAdminAccess();
        }

        // Validate every provided field before mutating anything so a failed
        // update never leaves the in-memory Animal partially modified.
        String name = hasName ? ServiceUtil.requireText(body, "name", "Name") : null;
        String species = hasSpecies ? ServiceUtil.requireChoice(body, "species", model.getSpecies().getAll(), "Species") : null;
        String breed = hasBreed ? ModelMaps.text(body, "breed") : null;
        int age = hasAge ? ServiceUtil.requireInt(body, "age", 0, 40, "Age") : 0;
        String icon = hasIcon ? ModelMaps.text(body, "icon") : null;
        String status = hasStatus ? ServiceUtil.requireChoice(body, "status", Arrays.asList(Animal.STATUSES), "Status") : null;
        String health = hasHealth ? ServiceUtil.requireChoice(body, "healthStatus", Arrays.asList(Animal.HEALTH), "Health status") : null;
        String needs = hasNeeds ? ModelMaps.text(body, "needs") : null;

        AnimalRecord record = proxy;
        if (hasName) {
            record.updateName(name);
        }
        if (hasSpecies) {
            record.updateSpecies(species);
        }
        if (hasBreed) {
            record.updateBreed(breed);
        }
        if (hasAge) {
            record.updateAge(age);
        }
        if (hasIcon) {
            record.updateIcon(icon);
        }
        if (hasStatus) {
            record.updateStatus(status);
        }
        if (hasHealth) {
            record.updateHealthStatus(health);
        }
        if (hasNeeds) {
            record.updateNeeds(needs);
        }
        database.save(model);
        return ModelMaps.animalToMap(animal);
    }

    public void delete(int id) {
        Animal animal = requireAnimal(id);
        for (AdoptionRequest request : model.getAllAdoptions()) {
            if (request.getAnimal() == animal) {
                throw new IllegalStateException("Cannot delete " + animal.getName() + ": it has adoption requests.");
            }
        }
        model.deleteAnimal(animal.getId());
        database.save(model);
    }

    public Map<String, Object> recordCare(int id, Map<String, Object> body) {
        Animal animal = requireAnimal(id);
        String item = ServiceUtil.requireChoice(body, "item", model.getCareTypes().getAll(), "Care/resource type");
        int quantity = ServiceUtil.requireInt(body, "quantity", 1, 1000, "Quantity");
        animal.addCareRecord(new CareRecord(item, quantity));
        database.save(model);
        return ModelMaps.animalToMap(animal);
    }

    // TEMPLATE METHOD: selects the species-specific care routine and runs its fixed workflow.
    public Map<String, Object> runCareRoutine(int id) {
        Animal animal = requireAnimal(id);
        AnimalCareTemplate routine = pickCareRoutine(animal.getSpecies());
        List<CareRecord> added = routine.careForAnimal(animal);
        database.save(model);
        Map<String, Object> result = ModelMaps.animalToMap(animal);
        result.put("addedCareRecords", toCareMaps(added));
        return result;
    }

    private AnimalCareTemplate pickCareRoutine(String species) {
        if ("Dog".equalsIgnoreCase(species)) {
            return new DogCare();
        }
        if ("Cat".equalsIgnoreCase(species)) {
            return new CatCare();
        }
        return new GeneralCare();
    }

    public Map<String, Object> careHistory(int id) {
        Animal animal = requireAnimal(id);
        Map<String, Object> result = ModelMaps.animalToMap(animal);
        result.put("careRecords", toCareMaps(animal));
        return result;
    }

    private Animal requireAnimal(int id) {
        Animal animal = model.getAnimal(id);
        ServiceUtil.requireFound(animal, "No animal with that ID.");
        return animal;
    }

    private List<Map<String, Object>> toCareMaps(Animal animal) {
        return toCareMaps(animal.getCareRecords());
    }

    private List<Map<String, Object>> toCareMaps(List<CareRecord> records) {
        List<Map<String, Object>> care = new ArrayList<>();
        for (CareRecord record : records) {
            Map<String, Object> recordMap = new java.util.LinkedHashMap<>();
            recordMap.put("item", record.getItem());
            recordMap.put("quantity", record.getQuantity());
            recordMap.put("date", record.getDate().toString());
            care.add(recordMap);
        }
        return care;
    }
}
