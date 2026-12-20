package shelter.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import shelter.patterns.decorator.AddOns;
import shelter.patterns.decorator.AdoptionPackage;
import shelter.patterns.state.AdoptionState;
import shelter.patterns.state.ApprovedState;
import shelter.patterns.state.CompletedState;
import shelter.patterns.state.PendingState;
import shelter.patterns.state.RejectedState;

// STATE pattern - the Context: it holds the current AdoptionState and hands
// approve / reject / complete to it. The states move the request on themselves.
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

    // STATE - Context: each action is delegated to the current state (no messaging here).
    public void approve() {
        state.approve(this);
    }

    public void reject() {
        state.reject(this);
    }

    public void complete() {
        state.complete(this);
    }

    // Called by the states to move this request to its next state.
    public void setState(AdoptionState state) {
        this.state = state;
    }

    public int getId() { return id; }
    public Adopter getAdopter() { return adopter; }
    public Animal getAnimal() { return animal; }
    public AdoptionPackage getAdoptionPackage() { return adoptionPackage; }
    public String getStatus() { return state.getName(); }
    public List<String> getAddOns() { return new ArrayList<>(addOns); }

    // Used when loading JSON: the saved text is looked up in the map of states,
    // so the JSON format stays the same.
    public void setStatus(String status) {
        AdoptionState saved = statesByName().get(status);
        if (saved == null) {
            throw new IllegalArgumentException("Unknown adoption status: " + status);
        }
        this.state = saved;
    }

    private static Map<String, AdoptionState> statesByName() {
        Map<String, AdoptionState> states = new HashMap<>();
        for (AdoptionState each : List.of(new PendingState(), new ApprovedState(),
                new RejectedState(), new CompletedState())) {
            states.put(each.getName(), each);
        }
        return states;
    }

    @Override
    public String toString() {
        return "#" + id + " | Adopter: " + adopter.getName() + " | Animal: " + animal.getName()
                + " | Package: " + adoptionPackage.getDescription() + " | Total: " + adoptionPackage.getCost()
                + " EGP | Status: " + getStatus();
    }
}
