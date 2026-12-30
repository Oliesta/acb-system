package io.github.oliesta.acb.spend.domain;

import java.util.regex.Pattern;

/** A registered company (SPD-008). Never a person, because entries are public. */
public record Payee(String name, String registrationNumber) {

    private static final Pattern REGISTRATION_NUMBER = Pattern.compile("[0-9]{4}/[0-9]{6}/[0-9]{2}");

    public Payee {
        name = Text.required("SPD-008", "the payee's registered name", name);
        if (registrationNumber == null || !REGISTRATION_NUMBER.matcher(registrationNumber).matches()) {
            throw new RuleBroken("SPD-008", "the payee needs a company registration number, such as 2015/123456/07");
        }
    }
}
