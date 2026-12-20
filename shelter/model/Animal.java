package shelter.model;

import shelter.patterns.proxy.AnimalRecord;
import java.util.ArrayList;
import java.util.List;

/** REAL SUBJECT - The actual animal record. */
public class Animal implements AnimalRecord {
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

    public Animal(int id, String name, String species, String breed,
                  int age, String healthStatus) {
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
    public void setName(String name) { this.name = name; }
    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNeeds() { return needs; }
    public void setNeeds(String needs) { this.needs = needs; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public void addCareRecord(CareRecord careRecord) {
        if (careRecord != null) careRecords.add(careRecord);
    }

    public List<CareRecord> getCareRecords() {
        return new ArrayList<>(careRecords);
    }

    @Override
    public String getInfo() {
        return toString();
    }

    // Each update method delegates to its corresponding setter.
    @Override public void updateName(String name) { setName(name); }
    @Override public void updateBreed(String breed) { setBreed(breed); }
    @Override public void updateAge(int age) { setAge(age); }
    @Override public void updateHealthStatus(String healthStatus) { setHealthStatus(healthStatus); }
    @Override public void updateNeeds(String needs) { setNeeds(needs); }
    @Override public void updateStatus(String status) { setStatus(status); }
    @Override public void updateIcon(String icon) { setIcon(icon); }

    @Override
    public String toString() {
        return "Animal{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", species='" + species + '\'' +
                ", breed='" + breed + '\'' +
                ", age=" + age +
                ", healthStatus='" + healthStatus + '\'' +
                ", status='" + status + '\'' +
                ", needs='" + needs + '\'' +
                ", icon='" + icon + '\'' +
                '}';
    }
}
