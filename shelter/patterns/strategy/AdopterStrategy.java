package shelter.patterns.strategy;

import java.util.List;

import shelter.model.User;

// STRATEGY concrete implementation for Adopter login behavior.
public class AdopterStrategy implements UserStrategy {
    private static final List<String> PERMISSIONS = List.of(
            "browse_animals",
            "submit_adoption_request",
            "view_own_requests");

    @Override
    public String getRole() {
        return "Adopter";
    }

    @Override
    public void verifyAccess(User user) {
        if (user == null || !getRole().equals(user.getRole())) {
            throw new IllegalArgumentException("This account does not have Adopter access.");
        }
        System.out.println("[Auth] Adopter login verified: " + user.getEmail());
    }

    @Override
    public String getLandingRoute() {
        return "/adopter";
    }

    @Override
    public List<String> getPermissions() {
        return PERMISSIONS;
    }
}
