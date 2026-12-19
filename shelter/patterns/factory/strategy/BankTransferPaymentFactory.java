package shelter.patterns.factory.strategy;

import shelter.patterns.adapter.BankGateway;
import shelter.patterns.adapter.LegacyBankAdapter;
import shelter.patterns.adapter.LegacyBankSystem;
import shelter.patterns.strategy.BankTransferPayment;
import shelter.patterns.strategy.PaymentStrategy;

public class BankTransferPaymentFactory extends AbstractPaymentFactory {
    // One adapter around the legacy bank SDK, shared by every bank transfer.
    private final BankGateway bankGateway = new LegacyBankAdapter(new LegacyBankSystem());

    @Override
    public String getPaymentMethod() {
        return "Bank transfer";
    }

    @Override
    public PaymentStrategy createPayment() {
        return new BankTransferPayment(bankGateway);
    }
}
