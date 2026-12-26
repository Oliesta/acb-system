package io.github.oliesta.acb.spend.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** How many units were bought, to at most 3 decimal places, for example 12.5 cubic metres (SPD-025). */
public record Quantity(BigDecimal value) {

    private static final BigDecimal LIMIT = new BigDecimal("1000000000");

    public Quantity {
        value = value.stripTrailingZeros();
        if (value.signum() <= 0 || value.scale() > 3 || value.compareTo(LIMIT) > 0) {
            throw new RuleBroken("SPD-025", "a quantity must be more than zero, with at most 3 decimal places");
        }
    }

    @JsonCreator
    public static Quantity of(String value) {
        return new Quantity(new BigDecimal(value));
    }

    Rand times(Rand unitPrice) {
        return new Rand(value.multiply(unitPrice.amount()).setScale(2, RoundingMode.HALF_UP));
    }

    @JsonValue
    @Override
    public String toString() {
        return value.toPlainString();
    }
}
