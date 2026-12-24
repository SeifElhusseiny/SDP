package shelter.patterns.strategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// STRATEGY pattern - the Context for payments.
// The client talks only to this class; it delegates the work to the selected PaymentStrategy.
public class PaymentProcessor {
    private final Map<String, PaymentStrategy> strategies = new LinkedHashMap<>();
    private PaymentStrategy strategy;

    // Creates the 4 payment strategies once. The names match the ones the frontend shows.
    public PaymentProcessor() {
        strategies.put("Cash", new CashPayment());
        strategies.put("Card", new CardPayment());
        strategies.put("Bank transfer", new BankTransferPayment());
        strategies.put("Cheque", new ChequePayment());
        strategy = strategies.get("Cash");
    }

    public void setStrategy(PaymentStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Payment strategy cannot be null.");
        }
        this.strategy = strategy;
    }

    // Picks the strategy by its method name ("Cash", "Card", "Bank transfer", "Cheque").
    public void selectMethod(String method) {
        PaymentStrategy selected = strategies.get(method);
        if (selected == null) {
            throw new IllegalArgumentException("Unknown payment method: " + method);
        }
        setStrategy(selected);
    }

    public List<String> getMethods() {
        return new ArrayList<>(strategies.keySet());
    }

    public String[] getRequiredDetails() {
        return strategy.getRequiredDetails();
    }

    // Checks the number of details, then each detail with the current strategy's rule.
    public void validate(String[] details) {
        String[] fields = strategy.getRequiredDetails();
        if (details == null || details.length != fields.length) {
            throw new IllegalArgumentException("Payment details required: " + String.join(", ", fields) + ".");
        }
        for (int i = 0; i < fields.length; i++) {
            if (details[i] == null || !strategy.isValidDetail(i, details[i])) {
                throw new IllegalArgumentException("Invalid " + fields[i] + ".");
            }
        }
    }

    // Processes the payment with the current strategy and returns the confirmation text.
    public String process(String payerName, double amount, String[] details) {
        return strategy.pay(payerName, amount, details);
    }

    // A short, safe summary saved with the donation.
    public String getReference(String[] details) {
        return strategy.getReference(details);
    }
}
