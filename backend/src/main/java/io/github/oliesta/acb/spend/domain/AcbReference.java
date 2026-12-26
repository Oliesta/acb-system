package io.github.oliesta.acb.spend.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The unique number printed on an order or invoice, for example ACB-2026-STD01-000123-6 (SPD-009). */
public record AcbReference(String value) {

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final Pattern FORMAT = Pattern.compile("ACB-([0-9]{4})-([A-Z0-9]{3,10})-([0-9]{6})-([A-Z0-9])");
    private static final int LAST_NUMBER = 999_999;

    @JsonCreator
    public AcbReference {
        if (!isValid(value)) {
            throw new RuleBroken("SPD-009", "this is not a valid ACB reference");
        }
    }

    static AcbReference issue(int year, ContractCode contract, int number) {
        if (number < 1 || number > LAST_NUMBER) {
            throw new RuleBroken("SPD-009", "this contract has no reference numbers left");
        }
        String digits = String.format(Locale.ROOT, "%06d", number);
        char check = checkCharacter(year + contract.value() + digits);
        return new AcbReference("ACB-" + year + "-" + contract.value() + "-" + digits + "-" + check);
    }

    /** Reads what a person typed. Empty if it cannot be a reference, usually because of a typing error. */
    public static Optional<AcbReference> parse(String typed) {
        String cleaned = typed.strip().toUpperCase(Locale.ROOT);
        return isValid(cleaned) ? Optional.of(new AcbReference(cleaned)) : Optional.empty();
    }

    public ContractCode contract() {
        return new ContractCode(value.split("-")[2]);
    }

    @JsonValue
    @Override
    public String toString() {
        return value;
    }

    private static boolean isValid(String value) {
        if (value == null) {
            return false;
        }
        Matcher parts = FORMAT.matcher(value);
        return parts.matches()
                && checkCharacter(parts.group(1) + parts.group(2) + parts.group(3)) == parts.group(4).charAt(0);
    }

    /** Luhn mod 36. Catches any one wrong character, and most swaps of two neighbours. */
    private static char checkCharacter(String body) {
        int base = ALPHABET.length();
        int factor = 2;
        int sum = 0;
        for (int i = body.length() - 1; i >= 0; i--) {
            int addend = factor * ALPHABET.indexOf(body.charAt(i));
            sum += addend / base + addend % base;
            factor = factor == 2 ? 1 : 2;
        }
        return ALPHABET.charAt((base - sum % base) % base);
    }
}
