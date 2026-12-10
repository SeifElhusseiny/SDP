
package shelter.model;

public class ProtectiveAnimalProxy {

    private final Animal animal;
    private final User currentUser;

    public ProtectiveAnimalProxy(Animal animal, User currentUser) {
        this.animal = animal;
        this.currentUser = currentUser;
    }

    // Check whether the current user is an Admin.
    private boolean isAdmin() {
        return currentUser != null &&
                "Admin".equals(currentUser.getRole());
    }

    // Only Admins can modify animal information.
    private void checkPermission() {
        if (!isAdmin()) {
            throw new SecurityException(
                    "Access Denied! Only Admins can modify animal information."
            );
        }
    }

    // Everyone can view animal information.
    public String getAnimalInfo() {
        return animal.toString();
    }

    public void updateName(String name) {
        checkPermission();
        animal.setName(name);
    }

    public void updateHealthStatus(String healthStatus) {
        checkPermission();
        animal.setHealthStatus(healthStatus);
    }

    public void updateStatus(String status) {
        checkPermission();
        animal.setStatus(status);
    }

    public void updateNeeds(String needs) {
        checkPermission();
        animal.setNeeds(needs);
    }

    public void updateAge(int age) {
        checkPermission();
        animal.setAge(age);
    }
}
