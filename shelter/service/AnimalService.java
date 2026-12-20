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
        return toMaps(model.getAllAnimals());
    }

    public List<Map<String, Object>> listAvailable() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Animal animal : model.getAllAnimals()) {
            if (animal.getStatus().equals("Available")) {
                result.add(ModelMaps.animalToMap(animal));
            }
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
    public Map<String, Object> update(int id, Map<String, Object> body) {
        Animal animal = requireAnimal(id);
        if (body.containsKey("name")) {
            animal.setName(ServiceUtil.requireText(body, "name", "Name"));
        }
        if (body.containsKey("species")) {
            animal.setSpecies(ServiceUtil.requireChoice(body, "species", model.getSpecies().getAll(), "Species"));
        }
        if (body.containsKey("breed")) {
            animal.setBreed(ModelMaps.text(body, "breed"));
        }
        if (body.containsKey("age")) {
            animal.setAge(ServiceUtil.requireInt(body, "age", 0, 40, "Age"));
        }
        if (body.containsKey("healthStatus")) {
            animal.setHealthStatus(ServiceUtil.requireChoice(body, "healthStatus",
                    Arrays.asList(Animal.HEALTH), "Health status"));
        }
        if (body.containsKey("needs")) {
            animal.setNeeds(ModelMaps.text(body, "needs"));
        }
        if (body.containsKey("icon")) {
            animal.setIcon(ModelMaps.text(body, "icon"));
        }
        if (body.containsKey("status")) {
            animal.setStatus(ServiceUtil.requireChoice(body, "status", Arrays.asList(Animal.STATUSES), "Status"));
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

    private List<Map<String, Object>> toMaps(List<Animal> animals) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Animal animal : animals) {
            result.add(ModelMaps.animalToMap(animal));
        }
        return result;
    }

    private List<Map<String, Object>> toCareMaps(Animal animal) {
        List<Map<String, Object>> care = new ArrayList<>();
        for (CareRecord record : animal.getCareRecords()) {
            Map<String, Object> recordMap = new java.util.LinkedHashMap<>();
            recordMap.put("item", record.getItem());
            recordMap.put("quantity", record.getQuantity());
            recordMap.put("date", record.getDate().toString());
            care.add(recordMap);
        }
        return care;
    }
}

public Animal update(int id, Map<String, Object> body, User currentUser) {
    Animal animal = shelterModel.findAnimalById(id);

    if (animal == null) {
        throw new IllegalArgumentException("Animal not found");
    }

    AnimalRecord record =
        new ProtectiveAnimalProxy(animal, currentUser);

    if (body.containsKey("name")) {
        record.updateName((String) body.get("name"));
    }

    if (body.containsKey("breed")) {
        record.updateBreed((String) body.get("breed"));
    }

    if (body.containsKey("age")) {
        record.updateAge(((Number) body.get("age")).intValue());
    }

    if (body.containsKey("healthStatus")) {
        record.updateHealthStatus((String) body.get("healthStatus"));
    }

    if (body.containsKey("needs")) {
        record.updateNeeds((String) body.get("needs"));
    }

    if (body.containsKey("status")) {
        record.updateStatus((String) body.get("status"));
    }

    if (body.containsKey("icon")) {
        record.updateIcon((String) body.get("icon"));
    }

    return animal;
}
public List<CareRecord> runCareRoutine(int id) {

    Animal animal = shelterModel.findAnimalById(id);

    if (animal == null) {
        throw new IllegalArgumentException("Animal not found");
    }

    AnimalCareTemplate routine;

    switch (animal.getSpecies().toLowerCase()) {
        case "dog":
            routine = new DogCare();
            break;

        case "cat":
            routine = new CatCare();
            break;

        default:
            routine = new GeneralCare();
            break;
    }

    List<CareRecord> records = routine.careForAnimal(animal);

    shelterModel.save();

    return records;
}
