package shelter.patterns.strategy;

import java.util.List;

import shelter.model.User;

// STRATEGY concrete implementation for Admin login behavior.
public class AdminStrategy implements UserStrategy {
    private static final List<String> PERMISSIONS = List.of(
            "manage_users",
            "manage_animals",
            "manage_adoptions",
            "manage_donations",
            "manage_events",
            "manage_lookups",
            "send_communications",
            "view_reports");

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public void verifyAccess(User user) {
        if (user == null || !getRole().equals(user.getRole())) {
            throw new IllegalArgumentException("This account does not have Admin access.");
        }
        System.out.println("[Auth] Admin login verified: " + user.getEmail());
    }

    @Override
    public String getLandingRoute() {
        return "/admin";
    }

    @Override
    public List<String> getPermissions() {
        return PERMISSIONS;
    }
}
