package shelter.patterns.proxy;

import shelter.model.Animal;
import shelter.model.User;

// PROXY pattern - Protection Proxy for Animal.
// Enforces role-based write permissions before delegating to the real Animal:
//   - Admin: may update every field.
//   - Volunteer: may update only health status and needs.
//   - Everyone else: read-only (throws SecurityException on any update).
public class ProtectiveAnimalProxy implements AnimalRecord {
    private final Animal animal;
    private final User currentUser;

    public ProtectiveAnimalProxy(Animal animal, User currentUser) {
        this.animal = animal;
        this.currentUser = currentUser;
    }

    private boolean isAdmin() {
        return currentUser != null && "Admin".equals(currentUser.getRole());
    }

    private boolean isVolunteer() {
        return currentUser != null && "Volunteer".equals(currentUser.getRole());
    }

    private void requireAdmin() {
        if (!isAdmin()) {
            if (isVolunteer()) {
                throw new SecurityException("Access denied: volunteers can only update health status and needs.");
            }
            throw new SecurityException("Access denied: only admins can modify animal details.");
        }
    }

    private void requireAdminOrVolunteer() {
        if (!isAdmin() && !isVolunteer()) {
            throw new SecurityException("Access denied: only admins and volunteers can update animal health or needs.");
        }
    }

    public void requireEditAccess() {
        requireAdminOrVolunteer();
    }

    public void requireAdminAccess() {
        requireAdmin();
    }

    @Override
    public String getInfo() {
        return animal.getInfo();
    }

    @Override
    public void updateName(String name) {
        requireAdmin();
        animal.updateName(name);
    }

    @Override
    public void updateSpecies(String species) {
        requireAdmin();
        animal.updateSpecies(species);
    }

    @Override
    public void updateBreed(String breed) {
        requireAdmin();
        animal.updateBreed(breed);
    }

    @Override
    public void updateAge(int age) {
        requireAdmin();
        animal.updateAge(age);
    }

    @Override
    public void updateHealthStatus(String healthStatus) {
        requireAdminOrVolunteer();
        animal.updateHealthStatus(healthStatus);
    }

    @Override
    public void updateNeeds(String needs) {
        requireAdminOrVolunteer();
        animal.updateNeeds(needs);
    }

    @Override
    public void updateStatus(String status) {
        requireAdmin();
        animal.updateStatus(status);
    }

    @Override
    public void updateIcon(String icon) {
        requireAdmin();
        animal.updateIcon(icon);
    }
}
