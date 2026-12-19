package shelter.patterns.adapter;

// ADAPTER pattern - the "target" interface our code wants to use:
// EGP amounts, bank names as the donor types them, and a clear result
// (a transaction id, or an exception with a readable message).
public interface BankGateway {

    // Sends the transfer and returns the bank's transaction id.
    // Throws IllegalStateException with a readable message if the bank refuses it.
    String transfer(String bankName, String accountNumber, double amountEgp);
}
