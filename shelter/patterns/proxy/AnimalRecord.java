package shelter.patterns.proxy;

// PROXY pattern - Subject interface shared by Animal (RealSubject) and
// ProtectiveAnimalProxy (Proxy) so clients talk to both identically.
public interface AnimalRecord {
    String getInfo();

    void updateName(String name);

    void updateSpecies(String species);

    void updateBreed(String breed);

    void updateAge(int age);

    void updateHealthStatus(String healthStatus);

    void updateNeeds(String needs);

    void updateStatus(String status);

    void updateIcon(String icon);
}
