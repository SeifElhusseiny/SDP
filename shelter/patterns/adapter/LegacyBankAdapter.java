package shelter.patterns.adapter;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// ADAPTER pattern - the "adapter".
// Implements our BankGateway interface by translating every call into what
// the LegacyBankSystem understands, and translating its answers back.
public class LegacyBankAdapter implements BankGateway {

    private static final Map<String, String> BANK_CODES = new LinkedHashMap<>();

    static {
        BANK_CODES.put("national bank of egypt", "NBE");
        BANK_CODES.put("nbe", "NBE");
        BANK_CODES.put("banque misr", "BM");
        BANK_CODES.put("bank misr", "BM");
        BANK_CODES.put("cib", "CIB");
        BANK_CODES.put("commercial international bank", "CIB");
        BANK_CODES.put("qnb", "QNB");
        BANK_CODES.put("hsbc", "HSBC");
        BANK_CODES.put("aaib", "AAIB");
        BANK_CODES.put("arab african international bank", "AAIB");
        BANK_CODES.put("alexbank", "ALEX");
        BANK_CODES.put("bank of alexandria", "ALEX");
    }

    private final LegacyBankSystem legacyBank;

    public LegacyBankAdapter(LegacyBankSystem legacyBank) {
        this.legacyBank = legacyBank;
    }

    @Override
    public String transfer(String bankName, String accountNumber, double amountEgp) {
        String bankCode = toBankCode(bankName);
        long piasters = Math.round(amountEgp * 100);          // EGP -> piasters
        int status = legacyBank.submitTransfer(bankCode, accountNumber, piasters);
        if (status != LegacyBankSystem.OK) {
            throw new IllegalStateException(describe(status)); // status code -> readable error
        }
        return legacyBank.getLastTransactionId();
    }

    // Bank names the SDK does not list are routed through the generic "OTHR" code.
    static String toBankCode(String bankName) {
        String key = bankName == null ? "" : bankName.trim().toLowerCase(Locale.ROOT);
        return BANK_CODES.getOrDefault(key, "OTHR");
    }

    private static String describe(int status) {
        switch (status) {
            case LegacyBankSystem.INVALID_ACCOUNT:
                return "The bank rejected the transfer: invalid account number.";
            case LegacyBankSystem.LIMIT_EXCEEDED:
                return "The bank rejected the transfer: amount is above the 1,000,000 EGP transfer limit.";
            case LegacyBankSystem.UNKNOWN_BANK:
                return "The bank rejected the transfer: unknown bank.";
            default:
                return "The bank rejected the transfer (code " + status + ").";
        }
    }
}
