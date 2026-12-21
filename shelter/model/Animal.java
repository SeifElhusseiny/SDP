package shelter.model;

import java.util.ArrayList;
import java.util.List;

import shelter.patterns.proxy.AnimalRecord;

// The shelter's beneficiaries (PROXY RealSubject: implements AnimalRecord).
public class Animal implements AnimalRecord {
    public static final String[] STATUSES = {"Available", "Under treatment", "Adopted"};
    public static final String[] HEALTH = {"Healthy", "Sick", "Injured", "Recovering"};

    private final int id;
    private String name;
    private String species;
    private String breed;
    private int age;
    private String healthStatus;
    private String status;
    private String needs = "None";
    private String icon;
    private final List<CareRecord> careRecords = new ArrayList<>();

    public Animal(int id, String name, String species, String breed, int age, String healthStatus) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.healthStatus = healthStatus;
        this.status = "Available";
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getSpecies() { return species; }
    public String getBreed() { return breed; }
    public int getAge() { return age; }
    public String getHealthStatus() { return healthStatus; }
    public String getStatus() { return status; }

    public String getNeeds() { return needs; }
    public void setNeeds(String needs) { this.needs = needs; }

    // Optional emoji avatar chosen by the admin; blank means "use the species icon".
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = (icon == null || icon.isBlank()) ? null : icon.trim(); }

    // Tracks the resources and services this animal received.
    public void addCareRecord(CareRecord record) { careRecords.add(record); }
    public List<CareRecord> getCareRecords() { return new ArrayList<>(careRecords); }

    public void setName(String name) { this.name = name; }
    public void setSpecies(String species) { this.species = species; }
    public void setBreed(String breed) { this.breed = breed; }
    public void setAge(int age) { this.age = age; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public void setStatus(String status) { this.status = status; }

    // ---------- AnimalRecord (Proxy RealSubject) ----------
    @Override
    public String getInfo() { return toString(); }
    @Override
    public void updateName(String name) { setName(name); }
    @Override
    public void updateSpecies(String species) { setSpecies(species); }
    @Override
    public void updateBreed(String breed) { setBreed(breed); }
    @Override
    public void updateAge(int age) { setAge(age); }
    @Override
    public void updateHealthStatus(String healthStatus) { setHealthStatus(healthStatus); }
    @Override
    public void updateNeeds(String needs) { setNeeds(needs); }
    @Override
    public void updateStatus(String status) { setStatus(status); }
    @Override
    public void updateIcon(String icon) { setIcon(icon); }

    @Override
    public String toString() {
        return "#" + id + " | " + name + " | " + species + " (" + breed + ") | Age: " + age
                + " | Health: " + healthStatus + " | Needs: " + needs + " | Status: " + status;
    }
}
