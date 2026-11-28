package shelter.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.database.ModelMaps;
import shelter.model.Donation;
import shelter.model.Donor;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.patterns.factory.strategy.AbstractPaymentFactory;
import shelter.patterns.strategy.PaymentStrategy;

// Donations: STRATEGY (payment methods) + OBSERVER (donor and admins notified).
public class DonationService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final List<AbstractPaymentFactory> paymentFactories;

    public DonationService(ShelterModel model, JsonDatabase database,
            List<AbstractPaymentFactory> paymentFactories) {
        this.model = model;
        this.database = database;
        this.paymentFactories = paymentFactories;
    }

    public List<String> supportedPaymentMethods() {
        List<String> methods = new ArrayList<>();
        for (AbstractPaymentFactory factory : paymentFactories) {
            methods.add(factory.getPaymentMethod());
        }
        return methods;
    }

    // The details a payment method needs, so the frontend can build its form.
    public List<String> requiredDetails(String paymentMethod) {
        return List.of(requirePayment(paymentMethod).createPayment().getRequiredDetails());
    }

    public Map<String, Object> make(int donorId, Map<String, Object> body) {
        Donor donor = requireDonor(donorId);
        String type = ServiceUtil.requireChoice(body, "type", model.getDonationTypes().getAll(), "Donation type");
        double amount = ServiceUtil.requirePositiveDouble(body, "amount", "Amount");

        String confirmation = null;
        String paymentMethod;
        if (type.equals("Money")) {
            // STRATEGY: the chosen payment method decides which details are needed,
            // how they are checked, and how the payment is processed.
            paymentMethod = ServiceUtil.requireText(body, "paymentMethod", "Payment method");
            PaymentStrategy payment = requirePayment(paymentMethod).createPayment();
            String[] fields = payment.getRequiredDetails();
            List<String> details = ModelMaps.textList(body, "details");
            if (details.size() != fields.length) {
                throw new IllegalArgumentException(
                        "Payment details required: " + String.join(", ", fields) + ".");
            }
            for (int i = 0; i < fields.length; i++) {
                if (!payment.isValidDetail(i, details.get(i))) {
                    throw new IllegalArgumentException("Invalid " + fields[i] + ".");
                }
            }
            confirmation = payment.pay(donor.getName(), amount, details.toArray(new String[0]));
            paymentMethod = payment.getReference(details.toArray(new String[0]));
        } else {
            paymentMethod = "In-kind";
        }

        Donation donation = new Donation(model.nextDonationId(), donor, type, amount, paymentMethod);
        model.addDonation(donation);
        donor.addToTotal(amount);

        // OBSERVER: the donor and every admin are attached and notified.
        donation.attach(donor);
        for (User admin : model.getUsersByRole("Admin")) {
            donation.attach(admin);
        }
        donation.notifyObservers("Donation #" + donation.getId() + " received: " + type + ", "
                + amount + " EGP from " + donor.getName() + ". Thank you!");
        database.save(model);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("donation", enriched(donation));
        result.put("receipt", donation.generateReceipt());
        result.put("confirmation", confirmation);
        return result;
    }

    public List<Map<String, Object>> listAll() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Donation donation : model.getAllDonations()) {
            result.add(enriched(donation));
        }
        return result;
    }

    public Map<String, Object> get(int id) {
        return enriched(requireDonation(id));
    }

    public Map<String, Object> donorHistory(int donorId) {
        Donor donor = requireDonor(donorId);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Donation donation : model.getAllDonations()) {
            if (donation.getDonor() == donor) {
                items.add(enriched(donation));
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("donorId", donor.getId());
        result.put("donorName", donor.getName());
        result.put("totalDonated", donor.getTotalDonated());
        result.put("donations", items);
        return result;
    }

    public Map<String, Object> update(int id, Map<String, Object> body) {
        Donation donation = requireDonation(id);
        if (body.containsKey("amount")) {
            double newAmount = ServiceUtil.requirePositiveDouble(body, "amount", "New amount");
            donation.getDonor().addToTotal(newAmount - donation.getAmount());
            donation.setAmount(newAmount);
        }
        if (body.containsKey("type")) {
            donation.setType(ServiceUtil.requireChoice(body, "type",
                    model.getDonationTypes().getAll(), "Donation type"));
        }
        database.save(model);
        return enriched(donation);
    }

    public void delete(int id) {
        Donation donation = requireDonation(id);
        donation.getDonor().addToTotal(-donation.getAmount());
        model.deleteDonation(donation.getId());
        database.save(model);
    }

    public String receipt(int id) {
        return requireDonation(id).generateReceipt();
    }

    // Tax document: a yearly statement of everything a donor gave.
    public Map<String, Object> taxStatement(int donorId) {
        Donor donor = requireDonor(donorId);
        int year = LocalDate.now().getYear();
        double moneyTotal = 0;
        double inKindTotal = 0;
        List<Map<String, Object>> items = new ArrayList<>();
        for (Donation donation : model.getAllDonations()) {
            if (donation.getDonor() == donor && donation.getDate().getYear() == year) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("receiptNo", String.format("R-%04d", donation.getId()));
                item.put("date", donation.getDate().toString());
                item.put("type", donation.getType());
                item.put("amount", donation.getAmount());
                item.put("paymentMethod", donation.getPaymentMethod());
                items.add(item);
                if (donation.isMoney()) {
                    moneyTotal += donation.getAmount();
                } else {
                    inKindTotal += donation.getAmount();
                }
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("year", year);
        result.put("organization", "Paws & Whiskers Animal Shelter (registered non-profit)");
        result.put("donorName", donor.getName());
        result.put("donorEmail", donor.getEmail());
        result.put("donorPhone", donor.getPhone());
        result.put("items", items);
        result.put("moneyTotal", moneyTotal);
        result.put("inKindTotal", inKindTotal);
        return result;
    }

    // ============================== helpers ==============================

    private Donation requireDonation(int id) {
        Donation donation = model.getDonation(id);
        ServiceUtil.requireFound(donation, "No donation with that ID.");
        return donation;
    }

    private Donor requireDonor(int donorId) {
        User user = model.getUser(donorId);
        ServiceUtil.requireFound(user, "No user with that ID.");
        if (!(user instanceof Donor)) {
            throw new IllegalArgumentException("That ID is not a donor.");
        }
        return (Donor) user;
    }

    private AbstractPaymentFactory requirePayment(String paymentMethod) {
        for (AbstractPaymentFactory factory : paymentFactories) {
            if (factory.getPaymentMethod().equals(paymentMethod)) {
                return factory;
            }
        }
        throw new IllegalArgumentException("Unknown payment method: " + paymentMethod);
    }

    // The saved map plus the donor name for tables and searches.
    private Map<String, Object> enriched(Donation donation) {
        Map<String, Object> map = ModelMaps.donationToMap(donation);
        map.put("donorName", donation.getDonor().getName());
        return map;
    }
}
