package io.github.oliesta.acb.spend.domain;

import java.util.regex.Pattern;

/** The short code that is part of every ACB reference (SPD-024). */
public record ContractCode(String value) {

    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]{3,10}");

    public ContractCode {
        if (!isValid(value)) {
            throw new RuleBroken("SPD-024", "a contract code has 3 to 10 characters, A to Z and 0 to 9");
        }
    }

    public static boolean isValid(String value) {
        return value != null && FORMAT.matcher(value).matches();
    }
}
