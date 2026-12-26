package io.github.oliesta.acb.spend.domain;

/** An entry as it stands now. */
public record SpendEntry(AcbReference reference, Order order, Stage stage, SpendPaid payment, SpendReversed reversal) {

    public enum Stage {
        COMMITTED,
        PAID,
        REVERSED
    }

    static SpendEntry from(SpendCommitted event) {
        return new SpendEntry(event.reference(), event.order(), Stage.COMMITTED, null, null);
    }

    SpendEntry with(SpendPaid event) {
        return new SpendEntry(reference, order, Stage.PAID, event, null);
    }

    SpendEntry with(SpendReversed event) {
        return new SpendEntry(reference, order, Stage.REVERSED, payment, event);
    }

    boolean counts() {
        return stage != Stage.REVERSED;
    }
}
