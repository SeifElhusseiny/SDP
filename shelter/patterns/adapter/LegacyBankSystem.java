package shelter.patterns.adapter;

import java.util.concurrent.atomic.AtomicLong;

// ADAPTER pattern - the "adaptee".
// Stands in for an old third-party bank SDK that the shelter cannot change.
// Its interface does not match ours at all:
//   - amounts are whole piasters (1 EGP = 100 piasters), not EGP doubles
//   - banks are identified by short codes ("NBE", "BM", ...), not names
//   - the result is a numeric status code, not a message or an exception
public class LegacyBankSystem {

    public static final int OK = 0;
    public static final int INVALID_ACCOUNT = 14;
    public static final int LIMIT_EXCEEDED = 61;
    public static final int UNKNOWN_BANK = 91;

    // The SDK refuses single transfers above 1,000,000 EGP.
    private static final long MAX_PIASTERS = 100_000_000L;

    private static final String[] KNOWN_CODES = {"NBE", "BM", "CIB", "QNB", "HSBC", "AAIB", "ALEX", "OTHR"};

    private final AtomicLong nextTransactionNumber = new AtomicLong(700_000);
    private String lastTransactionId;

    // Legacy call: returns one of the status codes above.
    public int submitTransfer(String bankCode, String accountNo, long amountPiasters) {
        if (!isKnownCode(bankCode)) {
            return UNKNOWN_BANK;
        }
        if (accountNo == null || accountNo.chars().distinct().count() <= 1) {
            return INVALID_ACCOUNT; // e.g. "0000000000" is not a real account
        }
        if (amountPiasters <= 0 || amountPiasters > MAX_PIASTERS) {
            return LIMIT_EXCEEDED;
        }
        lastTransactionId = "TRX-" + bankCode + "-" + nextTransactionNumber.incrementAndGet();
        return OK;
    }

    // Legacy style: the transaction id is read with a separate call after a successful submit.
    public String getLastTransactionId() {
        return lastTransactionId;
    }

    private boolean isKnownCode(String code) {
        for (String known : KNOWN_CODES) {
            if (known.equals(code)) {
                return true;
            }
        }
        return false;
    }
}
