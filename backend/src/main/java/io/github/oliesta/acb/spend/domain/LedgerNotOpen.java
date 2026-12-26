package io.github.oliesta.acb.spend.domain;

public class LedgerNotOpen extends RuleBroken {

    public LedgerNotOpen(ContractCode code) {
        super("SPD-001", "contract " + code.value() + " has no spend ledger");
    }
}
