package io.github.oliesta.acb.spend.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The first event of every spend ledger. Its rules are checked whenever one is created. */
public record LedgerOpened(
        String title,
        String publicBody,
        String contractor,
        Rand awardValue,
        List<BudgetLine> lines,
        boolean overlapReviewed) {

    public static final String TYPE = "ledger-opened";

    public LedgerOpened {
        title = Text.required("SPD-001", "a contract title", title);
        publicBody = Text.required("SPD-001", "a public body", publicBody);
        contractor = Text.required("SPD-001", "a contractor", contractor);
        if (awardValue == null) {
            throw new RuleBroken("SPD-INV-1", "an award value is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new RuleBroken("SPD-001", "at least one budget line is required");
        }
        lines = List.copyOf(lines);

        Set<String> names = new HashSet<>();
        Rand total = Rand.ZERO;
        for (BudgetLine line : lines) {
            if (!names.add(line.name().toLowerCase(Locale.ROOT))) {
                throw new RuleBroken("SPD-001", "there are two lines named '" + line.name() + "'");
            }
            total = total.plus(line.budget());
        }
        if (total.compareTo(awardValue) != 0) {
            throw new RuleBroken("SPD-INV-2", "the lines add up to R" + total + ", but the award is R" + awardValue);
        }
        if (!overlapReviewed) {
            throw new RuleBroken("SPD-002", "a person must confirm that no two lines cover the same cost");
        }
    }
}
