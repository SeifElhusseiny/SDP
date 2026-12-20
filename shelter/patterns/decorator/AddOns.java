package shelter.patterns.decorator;

import java.util.Arrays;
import java.util.List;

// DECORATOR pattern - the one place where the decorator chain is built.
// It starts with a BasicAdoption and wraps one decorator for each add-on picked.
public final class AddOns {
    private AddOns() {
    }

    public static List<String> names() {
        return Arrays.asList("Vaccination", "Microchip", "Neutering", "Starter kit");
    }

    public static AdoptionPackage build(List<String> addOns) {
        AdoptionPackage adoptionPackage = new BasicAdoption();
        for (String addOn : addOns) {
            switch (addOn) {
                case "Vaccination":
                    adoptionPackage = new VaccinationDecorator(adoptionPackage);
                    break;
                case "Microchip":
                    adoptionPackage = new MicrochipDecorator(adoptionPackage);
                    break;
                case "Neutering":
                    adoptionPackage = new NeuteringDecorator(adoptionPackage);
                    break;
                case "Starter kit":
                    adoptionPackage = new StarterKitDecorator(adoptionPackage);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown adoption add-on: " + addOn);
            }
        }
        return adoptionPackage;
    }
}
