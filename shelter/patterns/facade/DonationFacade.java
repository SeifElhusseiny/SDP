package shelter.patterns.facade;

import java.util.LinkedHashMap;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.model.Donation;
import shelter.model.Donor;
import shelter.model.ShelterModel;
import shelter.patterns.observer.DonationCenter;
import shelter.patterns.strategy.NotificationService;
import shelter.patterns.strategy.PaymentProcessor;

public class DonationFacade {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final PaymentProcessor paymentProcessor;
    private final NotificationService notificationService;
    private final DonationCenter donationCenter;

    public DonationFacade(ShelterModel model, JsonDatabase database, PaymentProcessor paymentProcessor,
                          NotificationService notificationService, DonationCenter donationCenter) {
        this.model = model;
        this.database = database;
        this.paymentProcessor = paymentProcessor;
        this.notificationService = notificationService;
        this.donationCenter = donationCenter;
    }

    public Map<String, Object> donate(Donor donor, String type, double amount, String method, String[] details) {
        String confirmation = null;
        String paymentMethod = "In-kind";

        // 1. Payment (only for money): handled by the payment Strategy context.
        if (type.equals("Money")) {
            paymentProcessor.selectMethod(method);
            paymentProcessor.validate(details);
            confirmation = paymentProcessor.process(donor.getName(), amount, details);
            paymentMethod = paymentProcessor.getReference(details);
        }

        // 2. Record the donation in the model.
        Donation donation = new Donation(model.nextDonationId(), donor, type, amount, paymentMethod);
        model.addDonation(donation);
        donor.addToTotal(amount);

        // 3. Alert every subscribed admin (Observer subject).
        donationCenter.donationReceived(donation);

        // 4. Thank the donor on their preferred channels (notification Strategy context).
        notificationService.sendOnPreferredChannels(donor, "Thank you for donation #" + donation.getId()
                + ": " + type + ", " + amount + " EGP. Your receipt is R-"
                + String.format("%04d", donation.getId()) + ".");

        // 5. Save everything to disk.
        database.save(model);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("donation", donation);
        result.put("receipt", donation.generateReceipt());
        result.put("confirmation", confirmation);
        return result;
    }
}