package shelter.patterns.proxy;

import shelter.model.Animal;

// PROXY pattern - the "subject" interface. The service only talks to this
// interface, so it cannot tell whether it holds the real animal or a proxy
// in front of it.
public interface AnimalOperations {

    Animal view();

    void setName(String name);

    void setSpecies(String species);

    void setBreed(String breed);

    void setAge(int age);

    void setHealthStatus(String healthStatus);

    void setNeeds(String needs);

    void setIcon(String icon);

    void setStatus(String status);

    // Records care through the TEMPLATE METHOD care process; returns its summary.
    String recordCare(String item, int quantity);
}
