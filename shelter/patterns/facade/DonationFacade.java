package shelter.patterns.facade;

import shelter.database.JsonDatabase;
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
}