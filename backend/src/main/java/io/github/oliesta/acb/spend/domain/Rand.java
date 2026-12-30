package io.github.oliesta.acb.spend.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.math.BigDecimal;

/** An amount in Rand, exact to the cent (SPD-003, STK-002). */
public record Rand(BigDecimal amount) implements Comparable<Rand> {

    /** The most that numeric(14, 2) can hold (STK-004). */
    private static final BigDecimal LIMIT = new BigDecimal("999999999999.99");

    /** Must come after LIMIT, which is checked when it is created. */
    public static final Rand ZERO = new Rand(BigDecimal.ZERO);

    public Rand {
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new RuleBroken("SPD-003", "amounts must be in whole cents");
        }
        if (amount.abs().compareTo(LIMIT) > 0) {
            throw new RuleBroken("SPD-003", "the amount is too large");
        }
        amount = amount.setScale(2);
    }

    @JsonCreator
    public static Rand of(String amount) {
        return new Rand(new BigDecimal(amount));
    }

    public Rand plus(Rand other) {
        return new Rand(amount.add(other.amount));
    }

    public Rand minus(Rand other) {
        return new Rand(amount.subtract(other.amount));
    }

    @Override
    public int compareTo(Rand other) {
        return amount.compareTo(other.amount);
    }

    /** Written as text in JSON, so no reader can round it. */
    @JsonValue
    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
