package shelter.model;

import java.util.ArrayList;
import java.util.List;

import shelter.patterns.decorator.AdoptionPackage;
import shelter.patterns.decorator.BasicAdoption;
import shelter.patterns.factory.decorator.AbstractPackageAddonFactory;
import shelter.patterns.state.AdoptionState;
import shelter.patterns.state.AdoptionStates;
import shelter.patterns.state.PendingState;

public class AdoptionRequest {
    private final int id;
    private final Adopter adopter;
    private final Animal animal;
    private final List<String> addOns;
    private final AdoptionPackage adoptionPackage;
    // STATE pattern: the current state object decides what approve/reject do.
    private AdoptionState state = new PendingState();

    // The add-on names are kept so the DECORATOR chain can be rebuilt after loading from the database.
    public AdoptionRequest(int id, Adopter adopter, Animal animal, List<String> addOns,
            List<AbstractPackageAddonFactory> addonFactories) {
        this.id = id;
        this.adopter = adopter;
        this.animal = animal;
        this.addOns = new ArrayList<>(addOns);
        AdoptionPackage builtPackage = new BasicAdoption();
        for (String addOn : addOns) {
            builtPackage = findAddonFactory(addonFactories, addOn).addTo(builtPackage);
        }
        this.adoptionPackage = builtPackage;
    }

    private AbstractPackageAddonFactory findAddonFactory(List<AbstractPackageAddonFactory> addonFactories,
            String addonName) {
        for (AbstractPackageAddonFactory factory : addonFactories) {
            if (factory.getAddonName().equals(addonName)) {
                return factory;
            }
        }
        throw new IllegalArgumentException("Unknown adoption add-on: " + addonName);
    }

    // Both calls are delegated to the current state.
    public void approve() {
        state.approve(this);
    }

    public void reject() {
        state.reject(this);
    }

    public AdoptionState getState() { return state; }
    public void setState(AdoptionState state) { this.state = state; }
    public boolean isPending() { return !state.isFinal(); }

    public int getId() { return id; }
    public Adopter getAdopter() { return adopter; }
    public Animal getAnimal() { return animal; }
    public AdoptionPackage getAdoptionPackage() { return adoptionPackage; }
    public String getStatus() { return state.getName(); }
    public List<String> getAddOns() { return new ArrayList<>(addOns); }
    // Used when loading from the database: rebuilds the matching state object.
    public void setStatus(String status) { this.state = AdoptionStates.fromName(status); }

    @Override
    public String toString() {
        return "#" + id + " | Adopter: " + adopter.getName() + " | Animal: " + animal.getName()
                + " | Package: " + adoptionPackage.getDescription() + " | Total: " + adoptionPackage.getCost()
                + " EGP | Status: " + getStatus();
    }
}
