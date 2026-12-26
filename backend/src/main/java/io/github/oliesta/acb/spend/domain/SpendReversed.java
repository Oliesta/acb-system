package io.github.oliesta.acb.spend.domain;

/** An entry was withdrawn. It stays visible, but no longer counts (SPD-013). */
public record SpendReversed(AcbReference reference, String reason) implements SpendEvent {

    public static final String TYPE = "spend-reversed";

    public SpendReversed {
        reason = Text.required("SPD-013", "a reason for the reversal", reason);
    }
}
