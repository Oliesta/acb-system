package io.github.oliesta.acb.spend.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One contract's spend ledger, rebuilt from its events. The methods that return an event check the rules but change
 * nothing: the event counts only once it is recorded and applied.
 */
public final class ContractLedger {

    private final ContractCode code;
    private final Instant openedAt;
    private final LedgerOpened opening;
    private final Map<AcbReference, SpendEntry> entries = new LinkedHashMap<>();

    public ContractLedger(ContractCode code, Instant openedAt, LedgerOpened opening) {
        this.code = code;
        this.openedAt = openedAt;
        this.opening = opening;
    }

    public void apply(SpendEvent event) {
        switch (event) {
            case SpendCommitted committed -> entries.put(committed.reference(), SpendEntry.from(committed));
            case SpendPaid paid -> entries.computeIfPresent(paid.reference(), (ref, entry) -> entry.with(paid));
            case SpendReversed reversed ->
                entries.computeIfPresent(reversed.reference(), (ref, entry) -> entry.with(reversed));
        }
    }

    public SpendCommitted commit(Order order, LocalDate today) {
        BudgetLine line = opening.lines().stream()
                .filter(candidate -> candidate.name().equals(order.line()))
                .findFirst()
                .orElseThrow(() -> new RuleBroken("SPD-007", "there is no line named '" + order.line() + "'"));
        requireNotFuture(order.date(), today);
        if (line.contingency() && (order.contingencyUse() == null || order.contingencyUse().isBlank())) {
            throw new RuleBroken("SPD-005", "say what this contingency money paid for");
        }
        if (order.total().compareTo(left(line)) > 0) {
            throw new RuleBroken(
                    "SPD-012", "'" + line.name() + "' has R" + left(line) + " left, which is less than R" + order.total());
        }
        // Entries are never removed, so counting them gives a number that is never used twice (SPD-INV-3).
        return new SpendCommitted(AcbReference.issue(today.getYear(), code, entries.size() + 1), order);
    }

    public SpendPaid pay(AcbReference reference, LocalDate date, String proofOfPaymentHash, LocalDate today) {
        SpendPaid payment = new SpendPaid(reference, date, proofOfPaymentHash);
        requireNotFuture(date, today);
        if (existing(reference).stage() != SpendEntry.Stage.COMMITTED) {
            throw new RuleBroken("SPD-010", reference + " is already paid or reversed");
        }
        return payment;
    }

    public SpendReversed reverse(AcbReference reference, String reason) {
        if (!existing(reference).counts()) {
            throw new RuleBroken("SPD-013", reference + " is already reversed");
        }
        return new SpendReversed(reference, reason);
    }

    public ContractCode code() {
        return code;
    }

    public Instant openedAt() {
        return openedAt;
    }

    public LedgerOpened opening() {
        return opening;
    }

    /** Oldest first. */
    public List<SpendEntry> entries() {
        return new ArrayList<>(entries.values());
    }

    public Optional<SpendEntry> entry(AcbReference reference) {
        return Optional.ofNullable(entries.get(reference));
    }

    public Rand used() {
        return opening.lines().stream().map(this::used).reduce(Rand.ZERO, Rand::plus);
    }

    /** Committed and paid entries both use up the budget. */
    public Rand used(BudgetLine line) {
        return entries.values().stream()
                .filter(entry -> entry.counts() && entry.order().line().equals(line.name()))
                .map(entry -> entry.order().total())
                .reduce(Rand.ZERO, Rand::plus);
    }

    public Rand left(BudgetLine line) {
        return line.budget().minus(used(line));
    }

    private SpendEntry existing(AcbReference reference) {
        return entry(reference)
                .orElseThrow(() -> new RuleBroken("SPD-009", reference + " was not issued for this contract"));
    }

    private static void requireNotFuture(LocalDate date, LocalDate today) {
        if (date.isAfter(today)) {
            throw new RuleBroken("SPD-026", "the date " + date + " is in the future");
        }
    }
}
