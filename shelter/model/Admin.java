package shelter.model;

import java.util.List;

public class Admin extends User {
    private static final List<String> PERMISSIONS = List.of(
            "manage_users",
            "manage_animals",
            "manage_adoptions",
            "manage_donations",
            "manage_events",
            "manage_lookups",
            "send_communications",
            "view_reports");

    public Admin(int id, String name, String email, String phone, List<String> channels) {
        super(id, name, email, phone, channels);
    }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public String getLandingRoute() { return "/admin"; }

    @Override
    public List<String> getPermissions() { return PERMISSIONS; }
}
