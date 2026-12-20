package shelter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import shelter.database.JsonDatabase;
import shelter.model.SampleData;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.factory.user.AdminUserFactory;
import shelter.patterns.factory.user.AdopterUserFactory;
import shelter.patterns.factory.user.DonorUserFactory;
import shelter.patterns.factory.user.VolunteerUserFactory;
import shelter.patterns.observer.DonationCenter;
import shelter.patterns.strategy.NotificationService;
import shelter.patterns.strategy.PaymentProcessor;
import shelter.web.WebServer;

public class Main {
    public static void main(String[] args) throws IOException {
        ShelterModel model = ShelterModel.getInstance();
        JsonDatabase database = JsonDatabase.getInstance();
        NotificationService notificationService = new NotificationService();
        PaymentProcessor paymentProcessor = new PaymentProcessor();
        DonationCenter donationCenter = new DonationCenter();
        List<AbstractUserFactory> userFactories = Arrays.asList(new DonorUserFactory(),
                new VolunteerUserFactory(), new AdopterUserFactory(), new AdminUserFactory());

        if (database.isFirstRun()) {
            // First run only: the JSON files were just created, fill them with sample data.
            SampleData.load(model);
            database.save(model);
            System.out.println("Database created in: " + database.getFolderPath());
        } else {
            database.load(model, userFactories);
            System.out.println("Data loaded from: " + database.getFolderPath());
        }

        // OBSERVER: subscribe every existing admin to donation alerts.
        for (User admin : model.getUsersByRole("Admin")) {
            donationCenter.attach(admin);
        }

        // Web application: REST API + built frontend on http://localhost:8080
        WebServer.start(model, database, userFactories, notificationService,
                paymentProcessor, donationCenter);
    }
}
