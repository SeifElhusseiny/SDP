package shelter.patterns.strategy;

import shelter.patterns.adapter.BankGateway;

// STRATEGY for bank transfers. The real transfer goes through a BankGateway;
// in this system that is the LegacyBankAdapter (ADAPTER pattern), which lets
// this class talk to the old bank SDK without knowing its odd interface.
public class BankTransferPayment implements PaymentStrategy {
    private final BankGateway bankGateway;

    public BankTransferPayment(BankGateway bankGateway) {
        this.bankGateway = bankGateway;
    }
    @Override
    public String[] getRequiredDetails() {
        return new String[] {"Bank name", "Account number (10-20 digits)"};
    }

    @Override
    public boolean isValidDetail(int index, String value) {
        switch (index) {
            case 0: return value.matches("[A-Za-z ]+");
            case 1: return value.matches("\\d{10,20}");
            default: return false;
        }
    }

    @Override
    public String pay(String payerName, double amount, String[] details) {
        String transactionId = bankGateway.transfer(details[0], details[1], amount);
        return "Bank transfer of " + amount + " EGP from " + details[0] + " account ending in "
                + lastFour(details[1]) + " was accepted by the bank (transaction " + transactionId
                + "). Funds arrive in 1-2 working days.";
    }

    @Override
    public String getReference(String[] details) {
        return "Bank transfer (" + details[0] + " ****" + lastFour(details[1]) + ")";
    }

    private String lastFour(String accountNumber) {
        return accountNumber.substring(accountNumber.length() - 4);
    }
}
