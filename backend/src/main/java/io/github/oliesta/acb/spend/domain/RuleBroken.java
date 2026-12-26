package io.github.oliesta.acb.spend.domain;

/** A change was refused. The message starts with the Rule ID. */
public class RuleBroken extends RuntimeException {

    RuleBroken(String ruleId, String message) {
        super(ruleId + ": " + message);
    }
}
