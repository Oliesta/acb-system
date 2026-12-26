package io.github.oliesta.acb.spend.domain;

public class LedgerAlreadyOpen extends RuleBroken {

    public LedgerAlreadyOpen(ContractCode code) {
        super("SPD-023", "contract " + code.value() + " already has a spend ledger");
    }
}
