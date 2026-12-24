package shelter.model;

import java.util.List;

public class Donor extends User {
    private static final List<String> PERMISSIONS = List.of(
            "make_donation",
            "view_own_donations",
            "view_receipts",
            "view_tax_statement");

    private double totalDonated;

    public Donor(int id, String name, String email, String phone, List<String> channels) {
        super(id, name, email, phone, channels);
    }

    @Override
    public String getRole() { return "Donor"; }

    @Override
    public String getLandingRoute() { return "/donor"; }

    @Override
    public List<String> getPermissions() { return PERMISSIONS; }

    public void addToTotal(double amount) { totalDonated += amount; }
    public double getTotalDonated() { return totalDonated; }
    public void setTotalDonated(double totalDonated) { this.totalDonated = totalDonated; }

    @Override
    public String getExtraDetails() {
        return " | Total donated: " + totalDonated + " EGP";
    }
}
