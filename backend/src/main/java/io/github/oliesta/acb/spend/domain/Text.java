package io.github.oliesta.acb.spend.domain;

final class Text {

    private Text() {}

    static String required(String ruleId, String what, String value) {
        if (value == null || value.isBlank()) {
            throw new RuleBroken(ruleId, what + " is required");
        }
        return value.strip();
    }
}
