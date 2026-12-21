package shelter.patterns.strategy;

import java.util.List;

import shelter.model.User;

// STRATEGY concrete implementation for Donor login behavior.
public class DonorStrategy implements UserStrategy {
    private static final List<String> PERMISSIONS = List.of(
            "make_donation",
            "view_own_donations",
            "view_receipts",
            "view_tax_statement");

    @Override
    public String getRole() {
        return "Donor";
    }

    @Override
    public void verifyAccess(User user) {
        if (user == null || !getRole().equals(user.getRole())) {
            throw new IllegalArgumentException("This account does not have Donor access.");
        }
        System.out.println("[Auth] Donor login verified: " + user.getEmail());
    }

    @Override
    public String getLandingRoute() {
        return "/donor";
    }

    @Override
    public List<String> getPermissions() {
        return PERMISSIONS;
    }
}
