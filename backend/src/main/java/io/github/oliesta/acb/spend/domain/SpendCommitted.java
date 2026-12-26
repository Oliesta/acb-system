package io.github.oliesta.acb.spend.domain;

/** An order was placed and its reference issued. */
public record SpendCommitted(AcbReference reference, Order order) implements SpendEvent {

    public static final String TYPE = "spend-committed";
}
