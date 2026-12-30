package io.github.oliesta.acb.spend.domain;

/** Everything that can happen to an entry after a ledger is opened. */
public sealed interface SpendEvent permits SpendCommitted, SpendPaid, SpendReversed {

    AcbReference reference();
}
