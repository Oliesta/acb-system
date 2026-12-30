package io.github.oliesta.acb.spend.domain;

/** One line of a contract's budget, including VAT (SPD-001, SPD-003). */
public record BudgetLine(String name, String covers, Rand budget, Boolean contingency) {

    public BudgetLine {
        name = Text.required("SPD-001", "a line name", name);
        covers = Text.required("SPD-001", "a description of what the line covers", covers);
        if (budget == null || budget.compareTo(Rand.ZERO) <= 0) {
            throw new RuleBroken("SPD-001", "the budget of '" + name + "' must be more than zero");
        }
        // Ledgers opened before this field existed do not have it.
        contingency = Boolean.TRUE.equals(contingency);
    }
}
