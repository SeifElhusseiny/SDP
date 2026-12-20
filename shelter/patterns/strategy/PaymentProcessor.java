package shelter.patterns.strategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// STRATEGY pattern - the Context for payments.
// The client (DonationService) talks only to this class. It keeps a reference to the
// current PaymentStrategy, can switch it at runtime, and delegates the work to it.
public class PaymentProcessor {
    // The 4 strategies are created once, keyed by the method names the frontend uses.
    private final Map<String, PaymentStrategy> strategies = new LinkedHashMap<>();
    private PaymentStrategy strategy;

    public PaymentProcessor() {
        strategies.put("Cash", new CashPayment());
        strategies.put("Card", new CardPayment());
        strategies.put("Bank transfer", new BankTransferPayment());
        strategies.put("Cheque", new ChequePayment());
    }

    // STRATEGY - Context: switch the current strategy at runtime.
    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    // Picks the strategy by its name, then switches to it with setStrategy().
    public void selectMethod(String method) {
        PaymentStrategy selected = strategies.get(method);
        if (selected == null) {
            throw new IllegalArgumentException("Unknown payment method: " + method);
        }
        setStrategy(selected);
    }

    // "Cash", "Card", "Bank transfer", "Cheque"
    public List<String> getMethods() {
        return new ArrayList<>(strategies.keySet());
    }

    // The details the current method needs (empty for cash).
    public String[] getRequiredDetails() {
        return currentStrategy().getRequiredDetails();
    }

    // Checks the number of details, then asks the current strategy to check each one.
    public void validate(String[] details) {
        String[] fields = currentStrategy().getRequiredDetails();
        if (details == null || details.length != fields.length) {
            throw new IllegalArgumentException(
                    "Payment details required: " + String.join(", ", fields) + ".");
        }
        for (int i = 0; i < fields.length; i++) {
            if (details[i] == null || !currentStrategy().isValidDetail(i, details[i])) {
                throw new IllegalArgumentException("Invalid " + fields[i] + ".");
            }
        }
    }

    // STRATEGY - Context: delegates paying to the current strategy; returns the confirmation text.
    public String process(String payerName, double amount, String[] details) {
        return currentStrategy().pay(payerName, amount, details);
    }

    // STRATEGY - Context: delegates the safe summary to the current strategy.
    public String getReference(String[] details) {
        return currentStrategy().getReference(details);
    }

    private PaymentStrategy currentStrategy() {
        if (strategy == null) {
            throw new IllegalStateException("No payment method selected.");
        }
        return strategy;
    }
}
