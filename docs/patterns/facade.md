# Facade Pattern – DonationFacade

## Problem
Making one donation needs several classes, called in the right order:
the payment context, the shelter model, the donation itself, the admin alert,
the donor thank-you, and saving to disk. Any client that donates had to know
all of them and get the order right.

## Solution
`DonationFacade` gives one simple method for the whole donation subsystem:

    facade.donate(donor, type, amount, method, details);

The client makes one call; the facade calls the subsystem classes in order.

## Roles
| Role | Class |
|---|---|
| Facade | `shelter.patterns.facade.DonationFacade` |
| Client | `shelter.service.DonationService` |
| Subsystem classes | `PaymentProcessor`, `ShelterModel`, `Donation`, `DonationCenter`, `NotificationService`, `JsonDatabase` |

## What donate() does
1. Money only: `PaymentProcessor` selects the method, validates the details,
   processes the payment and returns a safe reference (e.g. `Card ****1111`).
2. Creates the `Donation`, adds it to the model and to the donor's total.
3. `DonationCenter.donationReceived(...)` alerts every subscribed admin.
4. `NotificationService.sendOnPreferredChannels(...)` thanks the donor.
5. `JsonDatabase.save(...)` writes everything to disk.
6. Returns the donation, its receipt and the payment confirmation.

## One job only
The facade owns the order of the steps, nothing else:
- How to pay is decided by the payment Strategy (`PaymentProcessor` + payment strategies).
- Who is alerted is decided by the Observer (`DonationCenter`).
- How the donor is contacted is decided by the notification Strategy (`NotificationService`).
- The facade creates no strategy, observer or decorator objects and has no
  validation or payment rules of its own.

## Benefits
- Clients depend on one class instead of six.
- The donation steps always run in the same, correct order.
- Subsystem classes can change without changing the clients.