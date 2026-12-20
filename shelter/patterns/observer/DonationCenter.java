package shelter.patterns.observer;

import java.util.ArrayList;
import java.util.List;

import shelter.model.Donation;

// OBSERVER pattern - ConcreteSubject: one long-lived object for the whole shelter.
// Admins attach once and stay subscribed; every new donation notifies all of them.
public class DonationCenter implements Subject {
    private final List<Observer> observers = new ArrayList<>();

    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }

    // The subject's state change: a new donation arrived.
    public void donationReceived(Donation donation) {
        notifyObservers("Donation #" + donation.getId() + " received: " + donation.getType() + ", "
                + donation.getAmount() + " EGP from " + donation.getDonor().getName() + ".");
    }
}
