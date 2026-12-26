package io.github.oliesta.acb.spend.domain;

import java.time.LocalDate;

/**
 * What the contractor records when placing an order (SPD-007). The total and unit price include VAT (SPD-025).
 *
 * @param quantity null when it does not apply, together with the unit price
 * @param contingencyUse what the money paid for, required only on a contingency line (SPD-005)
 */
public record Order(
        String line,
        Payee payee,
        String description,
        LocalDate date,
        Rand total,
        Rand vat,
        Quantity quantity,
        Rand unitPrice,
        String contingencyUse) {

    public Order {
        line = Text.required("SPD-007", "a budget line", line);
        description = Text.required("SPD-007", "a description", description);
        if (payee == null || date == null || total == null || vat == null) {
            throw new RuleBroken("SPD-007", "a payee, date, total and VAT are required");
        }
        if (total.compareTo(Rand.ZERO) <= 0) {
            throw new RuleBroken("SPD-025", "the total must be more than zero");
        }
        if (vat.compareTo(Rand.ZERO) < 0 || vat.compareTo(total) >= 0) {
            throw new RuleBroken("SPD-025", "VAT must be zero or more, and less than the total");
        }
        if ((quantity == null) != (unitPrice == null)) {
            throw new RuleBroken("SPD-025", "give both a quantity and a unit price, or neither");
        }
        if (quantity != null && !quantity.times(unitPrice).equals(total)) {
            throw new RuleBroken(
                    "SPD-025",
                    quantity + " at R" + unitPrice + " is R" + quantity.times(unitPrice) + ", not R" + total);
        }
    }
}
