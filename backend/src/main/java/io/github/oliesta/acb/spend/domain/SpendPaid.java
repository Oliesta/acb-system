package io.github.oliesta.acb.spend.domain;

import java.time.LocalDate;
import java.util.regex.Pattern;

/** An order was paid. The proof itself is private. Only its SHA-256 hash is public (SPD-010). */
public record SpendPaid(AcbReference reference, LocalDate date, String proofOfPaymentHash) implements SpendEvent {

    public static final String TYPE = "spend-paid";

    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");

    public SpendPaid {
        if (date == null) {
            throw new RuleBroken("SPD-010", "a payment date is required");
        }
        if (proofOfPaymentHash == null || !SHA_256.matcher(proofOfPaymentHash).matches()) {
            throw new RuleBroken("SPD-010", "a proof of payment hash is required: 64 characters, 0 to 9 and a to f");
        }
    }
}
