package shelter.patterns.facade;

import java.util.Arrays;
import java.util.List;

import shelter.database.JsonDatabase;
import shelter.model.SampleData;
import shelter.model.ShelterModel;
import shelter.patterns.factory.decorator.AbstractPackageAddonFactory;
import shelter.patterns.factory.decorator.MicrochipAddonFactory;
import shelter.patterns.factory.decorator.NeuteringAddonFactory;
import shelter.patterns.factory.decorator.StarterKitAddonFactory;
import shelter.patterns.factory.decorator.VaccinationAddonFactory;
import shelter.patterns.factory.strategy.AbstractNotificationFactory;
import shelter.patterns.factory.strategy.AbstractPaymentFactory;
import shelter.patterns.factory.strategy.BankTransferPaymentFactory;
import shelter.patterns.factory.strategy.CardPaymentFactory;
import shelter.patterns.factory.strategy.CashPaymentFactory;
import shelter.patterns.factory.strategy.ChequePaymentFactory;
import shelter.patterns.factory.strategy.EmailNotificationFactory;
import shelter.patterns.factory.strategy.SMSNotificationFactory;
import shelter.patterns.factory.strategy.SocialMediaNotificationFactory;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.factory.user.AdminUserFactory;
import shelter.patterns.factory.user.AdopterUserFactory;
import shelter.patterns.factory.user.DonorUserFactory;
import shelter.patterns.factory.user.VolunteerUserFactory;
import shelter.service.AdoptionService;
import shelter.service.AnimalService;
import shelter.service.CommunicationService;
import shelter.service.DonationService;
import shelter.service.EventService;
import shelter.service.LookupService;
import shelter.service.ReportService;
import shelter.service.UserService;

// FACADE pattern: one simple entry point to the whole shelter system.
// Behind it sit the model, the JSON database, four groups of factories and
// eight services. Callers (Main, the web server) do not need to know how
// these are created, wired together or loaded - they call start() and ask
// the facade for the subsystem they need.
public class ShelterFacade {

    private final ShelterModel model = ShelterModel.getInstance();      // SINGLETON
    private final JsonDatabase database = JsonDatabase.getInstance();   // SINGLETON

    private final List<AbstractNotificationFactory> notificationFactories = Arrays.asList(
            new EmailNotificationFactory(), new SMSNotificationFactory(), new SocialMediaNotificationFactory());
    private final List<AbstractPaymentFactory> paymentFactories = Arrays.asList(
            new CashPaymentFactory(), new CardPaymentFactory(), new BankTransferPaymentFactory(),
            new ChequePaymentFactory());
    private final List<AbstractPackageAddonFactory> addonFactories = Arrays.asList(
            new VaccinationAddonFactory(), new MicrochipAddonFactory(), new NeuteringAddonFactory(),
            new StarterKitAddonFactory());
    private final List<AbstractUserFactory> userFactories = Arrays.asList(
            new DonorUserFactory(notificationFactories), new VolunteerUserFactory(notificationFactories),
            new AdopterUserFactory(notificationFactories), new AdminUserFactory(notificationFactories));

    private final UserService users = new UserService(model, database, userFactories, notificationFactories);
    private final AnimalService animals = new AnimalService(model, database);
    private final DonationService donations = new DonationService(model, database, paymentFactories);
    private final EventService events = new EventService(model, database);
    private final AdoptionService adoptions = new AdoptionService(model, database, addonFactories);
    private final LookupService lookups = new LookupService(model, database);
    private final ReportService reports = new ReportService(model);
    private final CommunicationService communication = new CommunicationService(model, database,
            notificationFactories, userFactories);

    private boolean started = false;

    // Loads the saved data, or creates the database with sample data on the very first run.
    public synchronized void start() {
        if (started) {
            return;
        }
        if (database.isFirstRun()) {
            SampleData.load(model, notificationFactories);
            database.save(model);
            System.out.println("Database created in: " + database.getFolderPath());
        } else {
            database.load(model, userFactories, addonFactories);
            System.out.println("Data loaded from: " + database.getFolderPath());
        }
        started = true;
    }

    // ---------- subsystems ----------
    public UserService users() { return users; }
    public AnimalService animals() { return animals; }
    public DonationService donations() { return donations; }
    public EventService events() { return events; }
    public AdoptionService adoptions() { return adoptions; }
    public LookupService lookups() { return lookups; }
    public ReportService reports() { return reports; }
    public CommunicationService communication() { return communication; }

    // Lower-level parts, only for the few callers that really need them (sign-up/login).
    public ShelterModel model() { return model; }
    public JsonDatabase database() { return database; }
    public List<AbstractUserFactory> userFactories() { return userFactories; }
    public List<AbstractNotificationFactory> notificationFactories() { return notificationFactories; }
}
