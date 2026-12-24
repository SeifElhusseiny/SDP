import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import shelter.database.JsonDatabase;
import shelter.model.Admin;
import shelter.model.Adopter;
import shelter.model.Animal;
import shelter.model.Donor;
import shelter.model.LookupTable;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.model.Volunteer;
import shelter.patterns.adapter.PetPortalAdapter;
import shelter.patterns.adapter.PetPortalApi;
import shelter.patterns.command.RenameLookupValueCommand;
import shelter.patterns.decorator.AddOns;
import shelter.patterns.decorator.AdoptionPackage;
import shelter.patterns.facade.DonationFacade;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.factory.user.AdminUserFactory;
import shelter.patterns.factory.user.AdopterUserFactory;
import shelter.patterns.factory.user.DonorUserFactory;
import shelter.patterns.factory.user.VolunteerUserFactory;
import shelter.patterns.iterator.AnimalCollection;
import shelter.patterns.iterator.AnimalIterator;
import shelter.patterns.observer.DonationCenter;
import shelter.patterns.proxy.AnimalRecord;
import shelter.patterns.proxy.ProtectiveAnimalProxy;
import shelter.patterns.state.AdoptionStates;
import shelter.patterns.strategy.NotificationService;
import shelter.patterns.strategy.PaymentProcessor;
import shelter.service.AdoptionService;
import shelter.service.AnimalService;
import shelter.service.AuthenticationService;
import shelter.service.CommunicationService;
import shelter.service.DonationService;
import shelter.service.EventService;
import shelter.service.LookupService;
import shelter.service.ReportService;
import shelter.service.UserService;

// Comprehensive end-to-end test covering all 12 design patterns.
// Run from an empty temporary directory so ./data does not touch application data.
public class AllPatternsTest {
    public static void main(String[] args) throws Exception {
        if (Files.exists(Path.of("data"))) {
            throw new IllegalStateException("Run this test from an empty temporary directory.");
        }

        // 1. SINGLETON
        ShelterModel model = ShelterModel.getInstance();
        JsonDatabase db = JsonDatabase.getInstance();
        require(ShelterModel.getInstance() == model, "ShelterModel must be a singleton.");
        require(JsonDatabase.getInstance() == db, "JsonDatabase must be a singleton.");

        // 2. FACTORY METHOD
        NotificationService notifications = new NotificationService();
        PaymentProcessor payments = new PaymentProcessor();
        DonationCenter donationCenter = new DonationCenter();
        List<AbstractUserFactory> factories = Arrays.asList(
                new AdminUserFactory(), new DonorUserFactory(),
                new VolunteerUserFactory(), new AdopterUserFactory());

        User admin = factories.get(0).createUser(model.nextUserId(), "Admin1", "admin@test.com", "01000000001",
                List.of("Email"), AuthenticationService.hash("secret123".toCharArray()));
        User donor = factories.get(1).createUser(model.nextUserId(), "Donor1", "donor@test.com", "01000000002",
                List.of("Email", "SMS"), AuthenticationService.hash("secret123".toCharArray()));
        User volunteer = factories.get(2).createUser(model.nextUserId(), "Vol1", "vol@test.com", "01000000003",
                List.of("Email"), AuthenticationService.hash("secret123".toCharArray()));
        User adopter = factories.get(3).createUser(model.nextUserId(), "Adopt1", "adopt@test.com", "01000000004",
                List.of("Social media", "SMS"), AuthenticationService.hash("secret123".toCharArray()));
        require(admin instanceof Admin && donor instanceof Donor
                && volunteer instanceof Volunteer && adopter instanceof Adopter,
                "Factories must create matching User subclasses.");
        model.addUser(admin);
        model.addUser(donor);
        model.addUser(volunteer);
        model.addUser(adopter);
        donationCenter.attach(admin);

        // 3. POLYMORPHIC AUTH + STRATEGY (Payment, Notification)
        AuthenticationService auth = new AuthenticationService(model, notifications);
        User logged = auth.login("admin@test.com", "secret123".toCharArray(), "Admin");
        require(logged == admin && "/admin".equals(auth.loginMetadata(logged).get("landingRoute"))
                && "/donor".equals(auth.loginMetadata(donor).get("landingRoute"))
                && "/volunteer".equals(auth.loginMetadata(volunteer).get("landingRoute"))
                && "/adopter".equals(auth.loginMetadata(adopter).get("landingRoute")),
                "Polymorphic User login and landing routes must match for all roles.");
        expectThrows(IllegalArgumentException.class,
                () -> auth.login("donor@test.com", "secret123".toCharArray(), "Admin"),
                "Role mismatch must be rejected.");
        expectThrows(IllegalArgumentException.class,
                () -> auth.signup(new AdminUserFactory(), "Hacker", "h@test.com", "01000000099",
                        List.of("Email"), "secret123".toCharArray()),
                "Public Admin signup must be blocked.");
        expectThrows(IllegalArgumentException.class, () -> payments.setStrategy(null),
                "PaymentProcessor must reject null strategy.");
        expectThrows(IllegalArgumentException.class, () -> notifications.setStrategy(null),
                "NotificationService must reject null strategy.");

        // Whitespace-only payer/bank names must be rejected by PaymentStrategy
        payments.selectMethod("Card");
        expectThrows(IllegalArgumentException.class,
                () -> payments.validate(new String[] {"   ", "4111222233334444", "09/28"}),
                "CardPayment must reject whitespace-only cardholder name.");
        payments.selectMethod("Bank transfer");
        expectThrows(IllegalArgumentException.class,
                () -> payments.validate(new String[] {"   ", "1234567890"}),
                "BankTransferPayment must reject whitespace-only bank name.");
        payments.selectMethod("Cheque");
        expectThrows(IllegalArgumentException.class,
                () -> payments.validate(new String[] {"   ", "123456"}),
                "ChequePayment must reject whitespace-only bank name.");

        // 4. FACADE + 5. OBSERVER (DonationCenter) + PAYMENT/NOTIFICATION STRATEGY
        DonationFacade facade = new DonationFacade(model, db, payments, notifications, donationCenter);
        DonationService donationService = new DonationService(model, db, payments, facade);

        expectThrows(IllegalArgumentException.class,
                () -> donationService.make(donor.getId(), Map.of(
                        "type", "Money", "amount", 500, "paymentMethod", "Card",
                        "details", List.of("John Doe", "1234", "12/28"))),
                "Invalid card must fail before creating donation.");
        require(model.getAllDonations().isEmpty() && ((Donor) donor).getTotalDonated() == 0
                && admin.getInAppNotifications().isEmpty(),
                "Failed donation must leave model and notifications untouched.");

        Map<String, Object> moneyRes = donationService.make(donor.getId(), Map.of(
                "type", "Money", "amount", 750, "paymentMethod", "Card",
                "details", List.of("Donor One", "4111222233334444", "09/28")));
        @SuppressWarnings("unchecked")
        Map<String, Object> savedDonation = (Map<String, Object>) moneyRes.get("donation");
        require("Card ****4444".equals(savedDonation.get("paymentMethod")), "Card reference must be masked.");
        require(admin.getInAppNotifications().size() == 1 && admin.getEmailNotifications().isEmpty(),
                "DonationCenter Observer must alert admin in-app only.");
        require(donor.getEmailNotifications().size() == 1 && donor.getPhoneNotifications().size() == 1
                && donor.getInAppNotifications().isEmpty(),
                "NotificationService Strategy must thank donor on preferred channels only.");

        Map<String, Object> inKindRes = donationService.make(donor.getId(), Map.of(
                "type", "Pet food", "amount", 200));
        require(inKindRes.get("confirmation") == null && admin.getInAppNotifications().size() == 2
                && ((Donor) donor).getTotalDonated() == 950.0,
                "In-kind donation via Facade must update total and alert admin.");

        // Observer: Admin attach on add and detach on delete via UserService
        UserService userService = new UserService(model, db, factories, notifications, donationCenter);
        Map<String, Object> admin2 = userService.add(Map.of(
                "role", "Admin", "name", "Admin2", "email", "admin2@test.com",
                "phone", "01000000009", "channels", List.of("Email"), "password", "pass1234"));
        int admin2Id = ((Number) admin2.get("id")).intValue();
        userService.update(admin2Id, Map.of("password", "newpass123"));
        require(auth.login("admin2@test.com", "newpass123".toCharArray(), "Admin") != null,
                "UserService.update must support password updates.");
        donationService.make(donor.getId(), Map.of("type", "Pet food", "amount", 50));
        require(model.getUser(admin2Id).getInAppNotifications().size() == 1,
                "Newly added admin must be attached to DonationCenter.");
        userService.delete(admin2Id);
        donationService.make(donor.getId(), Map.of("type", "Pet food", "amount", 50));
        require(admin.getInAppNotifications().size() == 4,
                "Deleting an admin must detach them cleanly.");

        // 5b. OBSERVER (Event)
        EventService eventService = new EventService(model, db, notifications);
        Map<String, Object> evMap = eventService.create(Map.of(
                "title", "Adoption Fair", "category", "Adoption day",
                "date", "2026-12-30", "location", "Park", "capacity", 10));
        int evId = ((Number) evMap.get("id")).intValue();
        eventService.register(evId, adopter.getId());
        eventService.update(evId, Map.of("location", "Main Yard"));
        eventService.sendReminder(evId);
        eventService.cancel(evId);
        require(adopter.getInAppNotifications().size() == 3,
                "Event update, reminder, and cancel must notify registered observers in-app.");

        // 6. DECORATOR + 7. STATE
        AnimalService animalService = new AnimalService(model, db);
        int dogId = ((Number) animalService.add(Map.of(
                "name", "Rex", "species", "Dog", "breed", "Husky", "age", 3, "healthStatus", "Sick")).get("id")).intValue();
        int catId = ((Number) animalService.add(Map.of(
                "name", "Mimi", "species", "Cat", "breed", "Siamese", "age", 2, "healthStatus", "Injured")).get("id")).intValue();
        int birdId = ((Number) animalService.add(Map.of(
                "name", "Kiwi", "species", "Bird", "breed", "Parrot", "age", 1, "healthStatus", "Healthy")).get("id")).intValue();

        AdoptionPackage fullPkg = AddOns.build(List.of("Vaccination", "Microchip", "Neutering", "Starter kit"));
        require(fullPkg.getCost() == 1650.0 && fullPkg.getDescription().contains("Vaccination")
                && fullPkg.getDescription().contains("Starter kit"),
                "Decorator chain must sum all add-ons accurately.");

        AdoptionService adoptionService = new AdoptionService(model, db, notifications);
        int reqId = ((Number) adoptionService.create(adopter.getId(),
                Map.of("animalId", dogId, "addOns", List.of("Vaccination", "Microchip"))).get("id")).intValue();
        expectThrows(IllegalStateException.class, () -> adoptionService.complete(reqId),
                "Pending request cannot complete directly.");
        require("Approved".equals(adoptionService.approve(reqId).get("status"))
                && "Adopted".equals(model.getAnimal(dogId).getStatus()),
                "Approving must transition to Approved and mark animal Adopted.");
        expectThrows(IllegalStateException.class, () -> adoptionService.approve(reqId),
                "Approved request cannot be approved again.");
        expectThrows(IllegalStateException.class, () -> adoptionService.reject(reqId),
                "Approved request cannot be rejected.");
        require("Completed".equals(adoptionService.complete(reqId).get("status")),
                "Approved request must transition to Completed.");
        expectThrows(IllegalStateException.class, () -> adoptionService.complete(reqId),
                "Completed request cannot be completed again.");
        expectThrows(IllegalArgumentException.class, () -> AdoptionStates.fromName("Bogus"),
                "Unknown status must be rejected.");

        // 8. ITERATOR
        AnimalCollection col = new AnimalCollection(model.getAllAnimals());
        AnimalIterator allIt = col.createIterator();
        int allCount = 0;
        while (allIt.hasNext()) { allIt.next(); allCount++; }
        require(allCount == 3, "AllAnimalsIterator must traverse all 3 animals.");
        expectThrows(NoSuchElementException.class, allIt::next, "AllAnimalsIterator must throw past end.");

        AnimalIterator availIt = col.createAvailableIterator();
        require(availIt.hasNext() && availIt.hasNext(), "hasNext() must be idempotent.");
        int availCount = 0;
        while (availIt.hasNext()) {
            require("Available".equals(availIt.next().getStatus()), "AvailableAnimalsIterator must only return Available.");
            availCount++;
        }
        require(availCount == 2, "AvailableAnimalsIterator must traverse 2 available animals.");
        expectThrows(NoSuchElementException.class, availIt::next, "AvailableAnimalsIterator must throw past end.");
        require(animalService.listAvailable().size() == 2, "AnimalService.listAvailable must return 2 animals.");
        @SuppressWarnings("unchecked")
        Map<String, Integer> availBySpecies = (Map<String, Integer>) new ReportService(model).fullReport().get("availableBySpecies");
        require(Integer.valueOf(1).equals(availBySpecies.get("Cat"))
                && Integer.valueOf(1).equals(availBySpecies.get("Bird"))
                && !availBySpecies.containsKey("Dog"),
                "ReportService availableBySpecies must match AvailableAnimalsIterator.");

        // 9. PROTECTION PROXY (including atomicity and 403-before-400 order)
        animalService.update(catId, Map.of("name", "Mimi2", "age", 3, "healthStatus", "Injured", "needs", "Bandage"), admin);
        require("Mimi2".equals(model.getAnimal(catId).getName()) && model.getAnimal(catId).getAge() == 3,
                "Admin must update all fields via proxy.");

        // Admin atomic rollback: valid name + invalid age must not mutate in-memory animal
        Map<String, Object> badAdminEdit = new LinkedHashMap<>();
        badAdminEdit.put("name", "ShouldNotStick");
        badAdminEdit.put("age", 999);
        expectThrows(IllegalArgumentException.class, () -> animalService.update(catId, badAdminEdit, admin),
                "Invalid age must throw IllegalArgumentException.");
        require("Mimi2".equals(model.getAnimal(catId).getName()),
                "Failed admin update must not leave partial in-memory mutations.");

        // Volunteer updates health & needs
        animalService.update(catId, Map.of("healthStatus", "Recovering", "needs", "Rest"), volunteer);
        require("Recovering".equals(model.getAnimal(catId).getHealthStatus())
                && "Rest".equals(model.getAnimal(catId).getNeeds()),
                "Volunteer must update healthStatus and needs.");

        // Volunteer sending invalid admin field ("") + valid healthStatus must get SecurityException (403), not 400
        Map<String, Object> mixedVolEdit = new LinkedHashMap<>();
        mixedVolEdit.put("healthStatus", "Healthy");
        mixedVolEdit.put("name", "");
        expectThrows(SecurityException.class, () -> animalService.update(catId, mixedVolEdit, volunteer),
                "Volunteer touching admin-only field must get SecurityException before validation.");
        require("Recovering".equals(model.getAnimal(catId).getHealthStatus())
                && "Mimi2".equals(model.getAnimal(catId).getName()),
                "Rejected volunteer edit must not partially mutate animal.");

        // Adopter/Donor/null rejected even on empty body
        expectThrows(SecurityException.class, () -> animalService.update(catId, Map.of(), adopter),
                "Adopter must be denied even on empty update.");
        expectThrows(SecurityException.class, () -> animalService.update(catId, Map.of("healthStatus", "Healthy"), donor),
                "Donor must be denied.");
        expectThrows(SecurityException.class, () -> animalService.update(catId, Map.of("healthStatus", "Healthy"), null),
                "Null user must be denied.");
        AnimalRecord adopterView = new ProtectiveAnimalProxy(model.getAnimal(catId), adopter);
        require(adopterView.getInfo().contains("Mimi2"), "Proxy must allow read-only getInfo().");

        // 10. TEMPLATE METHOD
        model.getAnimal(catId).setHealthStatus("Injured");
        Map<String, Object> dogRoutine = animalService.runCareRoutine(dogId);
        Map<String, Object> catRoutine = animalService.runCareRoutine(catId);
        Map<String, Object> birdRoutine = animalService.runCareRoutine(birdId);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> dogAdded = (List<Map<String, Object>>) dogRoutine.get("addedCareRecords");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> catAdded = (List<Map<String, Object>>) catRoutine.get("addedCareRecords");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> birdAdded = (List<Map<String, Object>>) birdRoutine.get("addedCareRecords");
        require(dogAdded.size() == 4 && "Vet check-up".equals(dogAdded.get(0).get("item"))
                && "Dog vaccination".equals(dogAdded.get(1).get("item"))
                && Integer.valueOf(2).equals(dogAdded.get(2).get("quantity"))
                && "Grooming".equals(dogAdded.get(3).get("item"))
                && "Recovering".equals(dogRoutine.get("healthStatus")),
                "DogCare template must run 4 steps, give 2 food, and transition Sick->Recovering.");
        require(catAdded.size() == 4 && "Cat parasite treatment".equals(catAdded.get(1).get("item"))
                && Integer.valueOf(1).equals(catAdded.get(2).get("quantity"))
                && "Recovering".equals(catRoutine.get("healthStatus")),
                "CatCare template must run 4 steps and transition Injured->Recovering.");
        require(birdAdded.size() == 4 && "Medicine".equals(birdAdded.get(1).get("item"))
                && "Vet check-up".equals(birdAdded.get(3).get("item"))
                && "Healthy".equals(birdRoutine.get("healthStatus")),
                "GeneralCare template must run 4 steps and keep Healthy.");
        require("Healthy".equals(animalService.runCareRoutine(dogId).get("healthStatus")),
                "Second care routine must transition Recovering->Healthy.");

        // 11. COMMAND (including duplicate-rename rejection and clean undo)
        LookupService lookupService = new LookupService(model, db);
        List<String> speciesBefore = lookupService.listValues("Species");
        expectThrows(IllegalStateException.class,
                () -> lookupService.updateValue("Species", 0, Map.of("value", "Cat")),
                "LookupService must reject renaming to an existing duplicate value.");
        require(lookupService.listValues("Species").equals(speciesBefore) && lookupService.history().isEmpty(),
                "Rejected duplicate rename must not mutate table or enter history.");

        LookupTable directTable = new LookupTable("Direct", "A", "B", "C");
        expectThrows(IllegalArgumentException.class,
                () -> new RenameLookupValueCommand(directTable, 0, "B").execute(),
                "RenameLookupValueCommand must reject duplicate value directly.");
        require(directTable.getAll().equals(List.of("A", "B", "C")),
                "Direct table must remain unchanged after duplicate rename attempt.");

        // Valid rename -> delete -> undo delete -> undo rename
        lookupService.updateValue("Species", 0, Map.of("value", "Canine"));
        lookupService.deleteValue("Species", 1);
        lookupService.undo();
        lookupService.undo();
        require(lookupService.listValues("Species").equals(speciesBefore),
                "Undo must restore Species table completely.");

        // 12. ADAPTER
        CommunicationService comm = new CommunicationService(model, db, notifications, factories,
                new PetPortalAdapter(new PetPortalApi()));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream orig = System.out;
        Map<String, Object> postRes;
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            postRes = comm.postAvailableAnimals();
        } finally {
            System.setOut(orig);
        }
        String out = baos.toString(StandardCharsets.UTF_8);
        require(Integer.valueOf(2).equals(postRes.get("posted"))
                && out.contains("[PetPortal] Adopt Mimi2")
                && out.contains("[PetPortal] Adopt Kiwi")
                && !out.contains("[PetPortal] Adopt Rex"),
                "Adapter + Iterator must publish only the 2 available animals to PetPortal.");

        System.out.println("All 12 design patterns passed.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectThrows(Class<? extends Throwable> expected, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError(message + " (expected " + expected.getSimpleName() + ", got " + actual + ")", actual);
        }
        throw new AssertionError(message + " (expected " + expected.getSimpleName() + ", threw nothing)");
    }
}
