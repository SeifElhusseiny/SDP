# Phase 1 Contract

The shared class names, method names and constructor parameters for the Phase 1 refactoring.
Everyone codes against these exactly, so the branches fit together when they are merged into `dev`.

**Status:** Draft. Agree on issue #6; Moaz locks it.
**Changing anything:** comment on #6 with the change and the reason. Moaz approves and updates this file in `dev`; everyone then runs `git pull origin dev`.

## Rules

- Use these names and parameter lists exactly: same spelling, same order, same types.
- If your code needs a method that isn't listed here, don't invent it in someone else's class. Ask on #6 first.
- Owners are listed next to each class. Only the owner writes that class; everyone else only calls it.

## Signatures

```java
// patterns/strategy/NotificationService.java   (Strategy Context, owner: Patrick)
public NotificationService()                                   // creates the 3 strategies once
public void setStrategy(NotificationStrategy strategy)
public void notify(User to, String message)                    // delegates to the current strategy
public void sendOn(String channel, User to, String message)    // picks the strategy, then notify()
public void sendOnPreferredChannels(User to, String message)   // sendOn() for each preferred channel
public List<String> getChannels()                              // "Email", "SMS", "Social media"

// patterns/strategy/PaymentProcessor.java      (Strategy Context, owner: Kirollous)
public PaymentProcessor()                                      // creates the 4 strategies once
public void setStrategy(PaymentStrategy strategy)
public void selectMethod(String method)                        // "Cash", "Card", "Bank transfer", "Cheque"
public List<String> getMethods()
public String[] getRequiredDetails()
public void validate(String[] details)                         // throws IllegalArgumentException("Invalid <field>.")
public String process(String payerName, double amount, String[] details)   // confirmation text
public String getReference(String[] details)                   // safe summary saved with the donation

// patterns/observer/DonationCenter.java        (Observer ConcreteSubject, owner: Moaz)
public void attach(Observer observer)
public void detach(Observer observer)
public void notifyObservers(String message)
public void donationReceived(Donation donation)                // builds the message, calls notifyObservers()

// model/User.java + Admin/Adopter/Donor/Volunteer   (owner: Patrick)
// constructors: same parameters as today minus the notification-factory list, e.g.
// public Donor(int id, String name, String email, String phone, List<String> channels)
public void update(String message)                             // Observer: adds to the "In-app" inbox only
public void addMessage(String channel, String message)         // used by the concrete strategies
public List<String> getInAppNotifications()
// kept unchanged: getEmailNotifications(), getPhoneNotifications(), getSocialMediaNotifications(), getNotifications()

// model/AdoptionRequest.java                   (owner: Kirollous)
public AdoptionRequest(int id, Adopter adopter, Animal animal, List<String> addOns)
public void approve()                                          // no messaging inside the model
public void reject()

// patterns/decorator/AddOns.java               (owner: Kirollous)
public static List<String> names()                             // "Vaccination", "Microchip", "Neutering", "Starter kit"
public static AdoptionPackage build(List<String> addOns)       // BasicAdoption wrapped with new XxxDecorator(...)

// Service constructors (wired by Ahmed in WebServer)
DonationService(ShelterModel, JsonDatabase, PaymentProcessor, NotificationService, DonationCenter)
EventService(ShelterModel, JsonDatabase, NotificationService)
CommunicationService(ShelterModel, JsonDatabase, NotificationService, List<AbstractUserFactory>)
AdoptionService(ShelterModel, JsonDatabase, NotificationService)
UserService(ShelterModel, JsonDatabase, List<AbstractUserFactory>, NotificationService, DonationCenter)
AuthenticationService(ShelterModel, NotificationService)

// User factories (Factory Method, owner: Yousef)
public AbstractUserFactory()                                   // no parameters
public abstract User createUserInstance(int id, String name, String email, String phone, List<String> channels)
public final User createUser(...)                              // the creator's shared workflow (unchanged)
```

## Owners at a glance

| Class | Owner |
|---|---|
| `NotificationService`, `NotificationStrategy` + Email/SMS/Social, `User` + 4 subclasses | Patrick |
| `PaymentProcessor`, `PaymentStrategy` + 4 payment strategies, `AddOns`, decorators, `AdoptionRequest`, `AdoptionService` | Kirollous |
| `DonationCenter`, `Donation`, `Event`, `DonationService`, `EventService`, `ShelterModel` | Moaz |
| `AbstractUserFactory` + 4 factories, `JsonDatabase`, `ModelMaps`, `UserService`, `AuthenticationService`, `AuthRoutes` | Yousef |
| `Main`, `WebServer`, `SampleData`, `CommunicationService` | Ahmed |
