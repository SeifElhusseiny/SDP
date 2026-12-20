package shelter.patterns.strategy;

import java.util.List;

import shelter.model.User;

// STRATEGY concrete implementation for Volunteer login behavior.
public class VolunteerStrategy implements UserStrategy {
    private static final List<String> PERMISSIONS = List.of(
            "view_events",
            "view_animals",
            "record_care",
            "log_hours",
            "view_certificate");

    @Override
    public String getRole() {
        return "Volunteer";
    }

    @Override
    public void verifyAccess(User user) {
        if (user == null || !getRole().equals(user.getRole())) {
            throw new IllegalArgumentException("This account does not have Volunteer access.");
        }
        System.out.println("[Auth] Volunteer login verified: " + user.getEmail());
    }

    @Override
    public String getLandingRoute() {
        return "/volunteer";
    }

    @Override
    public List<String> getPermissions() {
        return PERMISSIONS;
    }
}
