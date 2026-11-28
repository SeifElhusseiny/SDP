package shelter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.database.ModelMaps;
import shelter.model.Adopter;
import shelter.model.AdoptionRequest;
import shelter.model.Animal;
import shelter.model.ShelterModel;
import shelter.patterns.decorator.AdoptionPackage;
import shelter.patterns.decorator.BasicAdoption;
import shelter.patterns.factory.decorator.AbstractPackageAddonFactory;

// Adoptions: DECORATOR pattern - a request wraps BasicAdoption with the
// add-ons the adopter picked, and approve/reject notify the adopter.
public class AdoptionService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final List<AbstractPackageAddonFactory> addonFactories;

    public AdoptionService(ShelterModel model, JsonDatabase database,
            List<AbstractPackageAddonFactory> addonFactories) {
        this.model = model;
        this.database = database;
        this.addonFactories = addonFactories;
    }

    public List<String> supportedAddOns() {
        List<String> names = new ArrayList<>();
        for (AbstractPackageAddonFactory factory : addonFactories) {
            names.add(factory.getAddonName());
        }
        return names;
    }

    // Live price preview for the adoption wizard (no request is created).
    public Map<String, Object> packagePreview(List<String> addOns) {
        AdoptionPackage adoptionPackage = buildPackage(addOns);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("description", adoptionPackage.getDescription());
        result.put("cost", adoptionPackage.getCost());
        return result;
    }

    public List<Map<String, Object>> listAll() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AdoptionRequest request : model.getAllAdoptions()) {
            result.add(enriched(request));
        }
        return result;
    }

    public List<Map<String, Object>> listByAdopter(int adopterId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AdoptionRequest request : model.getAllAdoptions()) {
            if (request.getAdopter().getId() == adopterId) {
                result.add(enriched(request));
            }
        }
        return result;
    }

    public Map<String, Object> get(int id) {
        return enriched(requireRequest(id));
    }

    public Map<String, Object> create(int adopterId, Map<String, Object> body) {
        Adopter adopter = requireAdopter(adopterId);
        int animalId = ServiceUtil.requireInt(body, "animalId", 0, Integer.MAX_VALUE, "Animal ID");
        Animal animal = model.getAnimal(animalId);
        ServiceUtil.requireFound(animal, "No animal with that ID.");
        if (!animal.getStatus().equals("Available")) {
            throw new IllegalStateException("That animal is not available.");
        }
        List<String> addOns = ModelMaps.textList(body, "addOns");
        for (String addOn : addOns) {
            if (!supportedAddOns().contains(addOn)) {
                throw new IllegalArgumentException("Unknown adoption add-on: " + addOn);
            }
        }
        AdoptionRequest request = new AdoptionRequest(model.nextAdoptionId(), adopter, animal, addOns,
                addonFactories);
        model.addAdoption(request);
        database.save(model);
        return enriched(request);
    }

    public Map<String, Object> approve(int id) {
        AdoptionRequest request = requireRequest(id);
        if (!request.getStatus().equals("Pending")) {
            throw new IllegalStateException("This request is already " + request.getStatus() + ".");
        }
        if (!request.getAnimal().getStatus().equals("Available")) {
            throw new IllegalStateException(request.getAnimal().getName() + " is no longer available.");
        }
        request.approve();
        database.save(model);
        return enriched(request);
    }

    public Map<String, Object> reject(int id) {
        AdoptionRequest request = requireRequest(id);
        if (!request.getStatus().equals("Pending")) {
            throw new IllegalStateException("This request is already " + request.getStatus() + ".");
        }
        request.reject();
        database.save(model);
        return enriched(request);
    }

    public void delete(int id) {
        AdoptionRequest request = requireRequest(id);
        model.deleteAdoption(request.getId());
        database.save(model);
    }

    // ============================== helpers ==============================

    private AdoptionRequest requireRequest(int id) {
        AdoptionRequest request = model.getAdoption(id);
        ServiceUtil.requireFound(request, "No request with that ID.");
        return request;
    }

    private Adopter requireAdopter(int adopterId) {
        shelter.model.User user = model.getUser(adopterId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        if (!(user instanceof Adopter)) {
            throw new IllegalArgumentException("That ID is not an adopter.");
        }
        return (Adopter) user;
    }

    // DECORATOR: start with a basic adoption and wrap each add-on around it.
    private AdoptionPackage buildPackage(List<String> addOns) {
        AdoptionPackage adoptionPackage = new BasicAdoption();
        for (String addOn : addOns) {
            AbstractPackageAddonFactory factory = findAddonFactory(addOn);
            adoptionPackage = factory.addTo(adoptionPackage);
        }
        return adoptionPackage;
    }

    private AbstractPackageAddonFactory findAddonFactory(String addonName) {
        for (AbstractPackageAddonFactory factory : addonFactories) {
            if (factory.getAddonName().equals(addonName)) {
                return factory;
            }
        }
        throw new IllegalArgumentException("Unknown adoption add-on: " + addonName);
    }

    private Map<String, Object> enriched(AdoptionRequest request) {
        Map<String, Object> map = ModelMaps.adoptionToMap(request);
        map.put("adopterName", request.getAdopter().getName());
        map.put("animalName", request.getAnimal().getName());
        Map<String, Object> adoptionPackage = new LinkedHashMap<>();
        adoptionPackage.put("description", request.getAdoptionPackage().getDescription());
        adoptionPackage.put("cost", request.getAdoptionPackage().getCost());
        map.put("package", adoptionPackage);
        return map;
    }
}
