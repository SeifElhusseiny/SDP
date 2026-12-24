package shelter.model;

import java.time.LocalDate;
import java.util.List;

public class Volunteer extends User {
    private static final List<String> PERMISSIONS = List.of(
            "view_events",
            "view_animals",
            "record_care",
            "log_hours",
            "view_certificate");

    private String skill = "-";
    private String availability = "-";
    private double hoursWorked;

    public Volunteer(int id, String name, String email, String phone, List<String> channels) {
        super(id, name, email, phone, channels);
    }

    @Override
    public String getRole() { return "Volunteer"; }

    @Override
    public String getLandingRoute() { return "/volunteer"; }

    @Override
    public List<String> getPermissions() { return PERMISSIONS; }

    public void logHours(double hours) { hoursWorked += hours; }

    public String generateCertificate() {
        return "**************** VOLUNTEER CERTIFICATE ****************\n"
                + " Paws & Whiskers Animal Shelter proudly certifies that\n"
                + "     " + getName() + "\n"
                + " volunteered " + hoursWorked + " hours as a " + skill + " volunteer.\n"
                + " Thank you for your time and care for our animals.\n"
                + " Issued on: " + LocalDate.now() + "\n"
                + "********************************************************";
    }

    public String getSkill() { return skill; }
    public String getAvailability() { return availability; }
    public double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(double hoursWorked) { this.hoursWorked = hoursWorked; }
    public void setSkill(String skill) { this.skill = skill; }
    public void setAvailability(String availability) { this.availability = availability; }

    @Override
    public String getExtraDetails() {
        return " | Skill: " + skill + " | Available: " + availability + " | Hours: " + hoursWorked;
    }
}
