package shelter.service;

import java.util.LinkedHashMap;
import java.util.Map;

import shelter.model.AdoptionRequest;
import shelter.model.Animal;
import shelter.model.CareRecord;
import shelter.model.Donation;
import shelter.model.Event;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.model.Volunteer;
import shelter.patterns.iterator.AnimalCollection;
import shelter.patterns.iterator.AnimalIterator;

// Monitoring and evaluating the impact of the shelter's programs.
// Read-only: no persistence happens here.
public class ReportService {
    private final ShelterModel model;

    public ReportService(ShelterModel model) {
        this.model = model;
    }

    public Map<String, Object> fullReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("animals", animalReport());
        report.put("adoptions", adoptionReport());
        report.put("donations", donationReport());
        report.put("volunteers", volunteerReport());
        report.put("events", eventReport());
        report.put("care", careReport());
        report.put("availableBySpecies", availableBySpeciesReport());
        return report;
    }

    private Map<String, Object> animalReport() {
        int available = 0;
        int treatment = 0;
        int adopted = 0;
        AnimalIterator animals = new AnimalCollection(model.getAllAnimals()).createIterator();
        while (animals.hasNext()) {
            Animal animal = animals.next();
            switch (animal.getStatus()) {
                case "Available": available++; break;
                case "Under treatment": treatment++; break;
                default: adopted++;
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", model.getAllAnimals().size());
        result.put("available", available);
        result.put("underTreatment", treatment);
        result.put("adopted", adopted);
        return result;
    }

    private Map<String, Object> adoptionReport() {
        int approved = 0;
        int completed = 0;
        int pending = 0;
        int rejected = 0;
        double fees = 0;
        for (AdoptionRequest request : model.getAllAdoptions()) {
            switch (request.getStatus()) {
                // A completed adoption was approved first, so it counts here too.
                case "Approved":
                case "Completed":
                    approved++;
                    fees += request.getAdoptionPackage().getCost();
                    break;
                case "Completed":
                    completed++;
                    fees += request.getAdoptionPackage().getCost();
                    break;
                case "Pending": pending++; break;
                default: rejected++;
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", model.getAllAdoptions().size());
        result.put("approved", approved);
        result.put("completed", completed);
        result.put("pending", pending);
        result.put("rejected", rejected);
        result.put("feesCollected", fees);
        return result;
    }

    private Map<String, Object> donationReport() {
        double money = 0;
        double inKind = 0;
        Map<String, Double> byType = new LinkedHashMap<>();
        for (Donation donation : model.getAllDonations()) {
            if (donation.isMoney()) {
                money += donation.getAmount();
            } else {
                inKind += donation.getAmount();
            }
            byType.put(donation.getType(), byType.getOrDefault(donation.getType(), 0.0) + donation.getAmount());
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", model.getAllDonations().size());
        result.put("moneyTotal", money);
        result.put("inKindTotal", inKind);
        result.put("byType", byType);
        return result;
    }

    private Map<String, Object> volunteerReport() {
        double hours = 0;
        for (User user : model.getUsersByRole("Volunteer")) {
            hours += ((Volunteer) user).getHoursWorked();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", model.getUsersByRole("Volunteer").size());
        result.put("totalHours", hours);
        return result;
    }

    private Map<String, Object> eventReport() {
        int registered = 0;
        int attended = 0;
        for (Event event : model.getAllEvents()) {
            registered += event.getRegisteredUsers().size();
            attended += event.getAttendedCount();
        }
        Double rate = registered == 0 ? null : (attended * 100.0 / registered);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", model.getAllEvents().size());
        result.put("registrations", registered);
        result.put("attended", attended);
        result.put("attendanceRate", rate);
        return result;
    }

    private Map<String, Object> careReport() {
        Map<String, Integer> byItem = new LinkedHashMap<>();
        int records = 0;
        AnimalIterator animals = new AnimalCollection(model.getAllAnimals()).createIterator();
        while (animals.hasNext()) {
            Animal animal = animals.next();
            for (CareRecord record : animal.getCareRecords()) {
                records++;
                byItem.put(record.getItem(), byItem.getOrDefault(record.getItem(), 0) + record.getQuantity());
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recordCount", records);
        result.put("quantityByItem", byItem);
        return result;
    }

    private Map<String, Integer> availableBySpeciesReport() {
        Map<String, Integer> result = new LinkedHashMap<>();
        AnimalIterator animals = new AnimalCollection(model.getAllAnimals()).createAvailableIterator();
        while (animals.hasNext()) {
            String species = animals.next().getSpecies();
            result.put(species, result.getOrDefault(species, 0) + 1);
        }
        return result;
    }
}