package shelter.patterns.proxy;

import shelter.model.Animal;
import shelter.model.User;

// PROXY pattern - a PROTECTION proxy. Checks the current user's role before
// passing each call on:
//   - everyone may view an animal
//   - admins and volunteers may record care
//   - only admins may change the animal's details
public class ProtectiveAnimalProxy implements AnimalOperations {
    private final AnimalOperations target;
    private final User currentUser;

    public ProtectiveAnimalProxy(AnimalOperations target, User currentUser) {
        this.target = target;
        this.currentUser = currentUser;
    }

    private String role() {
        return currentUser == null ? "" : currentUser.getRole();
    }

    private void requireAdmin() {
        if (!"Admin".equals(role())) {
            throw new SecurityException("Access denied: only admins can change animal details.");
        }
    }

    private void requireCarer() {
        if (!"Admin".equals(role()) && !"Volunteer".equals(role())) {
            throw new SecurityException("Access denied: only admins and volunteers can record care.");
        }
    }

    @Override public Animal view() { return target.view(); }

    @Override public void setName(String name) { requireAdmin(); target.setName(name); }
    @Override public void setSpecies(String species) { requireAdmin(); target.setSpecies(species); }
    @Override public void setBreed(String breed) { requireAdmin(); target.setBreed(breed); }
    @Override public void setAge(int age) { requireAdmin(); target.setAge(age); }
    @Override public void setHealthStatus(String healthStatus) { requireAdmin(); target.setHealthStatus(healthStatus); }
    @Override public void setNeeds(String needs) { requireAdmin(); target.setNeeds(needs); }
    @Override public void setIcon(String icon) { requireAdmin(); target.setIcon(icon); }
    @Override public void setStatus(String status) { requireAdmin(); target.setStatus(status); }

    @Override
    public String recordCare(String item, int quantity) {
        requireCarer();
        return target.recordCare(item, quantity);
    }
}
