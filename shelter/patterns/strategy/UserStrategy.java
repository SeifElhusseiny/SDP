package shelter.patterns.strategy;

import java.util.List;

import shelter.model.User;

// STRATEGY pattern: encapsulates role-specific login verification,
// landing route, and permissions for each user role.
public interface UserStrategy {
    String getRole();

    void verifyAccess(User user);

    String getLandingRoute();

    List<String> getPermissions();
}
