package shelter.model;

import java.util.ArrayList;
import java.util.List;

import shelter.patterns.decorator.AddOns;
import shelter.patterns.decorator.AdoptionPackage;
import shelter.patterns.state.AdoptionState;
import shelter.patterns.state.AdoptionStates;
import shelter.patterns.state.PendingState;

// STATE pattern - the Context: approve, reject and complete are passed to the current state.
public class AdoptionRequest {
    private final int id;
    private final Adopter adopter;
    private final Animal animal;
    private final List<String> addOns;
    private final AdoptionPackage adoptionPackage;
    private AdoptionState state = new PendingState();

    // The add-on names are kept so the DECORATOR chain can be rebuilt after loading from the database.
    public AdoptionRequest(int id, Adopter adopter, Animal animal, List<String> addOns) {
        this.id = id;
        this.adopter = adopter;
        this.animal = animal;
        this.addOns = new ArrayList<>(addOns);
        this.adoptionPackage = AddOns.build(addOns);
    }

    // The current state decides what happens and moves the request to the next state.
    public void approve() {
        state.approve(this);
    }

    public void reject() {
        state.reject(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void setState(AdoptionState state) {
        this.state = state;
    }

    public int getId() { return id; }
    public Adopter getAdopter() { return adopter; }
    public Animal getAnimal() { return animal; }
    public AdoptionPackage getAdoptionPackage() { return adoptionPackage; }
    public String getStatus() { return state.getName(); }
    public List<String> getAddOns() { return new ArrayList<>(addOns); }
    // Used only when loading from JSON: restores saved status at construction time
    // without exposing a mutable public status setter that could bypass State transitions.
    public static AdoptionRequest restore(int id, Adopter adopter, Animal animal,
            List<String> addOns, String savedStatus) {
        AdoptionRequest request = new AdoptionRequest(id, adopter, animal, addOns);
        request.state = AdoptionStates.fromName(savedStatus);
        return request;
    }

    @Override
    public String toString() {
        return "#" + id + " | Adopter: " + adopter.getName() + " | Animal: " + animal.getName()
                + " | Package: " + adoptionPackage.getDescription() + " | Total: " + adoptionPackage.getCost()
                + " EGP | Status: " + getStatus();
    }
}
