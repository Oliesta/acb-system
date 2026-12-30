package io.github.oliesta.acb.spend.api;

import io.github.oliesta.acb.spend.application.SpendLedger;
import io.github.oliesta.acb.spend.domain.ContractCode;
import io.github.oliesta.acb.spend.domain.ContractLedger;
import io.github.oliesta.acb.spend.domain.Rand;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Public and read-only. See docs/api/specification.md. */
@RestController
class ContractController {

    record ContractSummary(String code, String title, Rand awardValue) {}

    record LineView(String name, String covers, boolean contingency, Rand budget, Rand used, Rand left) {}

    record LedgerView(
            String code,
            String title,
            String publicBody,
            String contractor,
            Instant openedAt,
            Rand budget,
            Rand used,
            Rand left,
            List<LineView> lines,
            List<EntryView> entries) {}

    private final SpendLedger ledger;

    ContractController(SpendLedger ledger) {
        this.ledger = ledger;
    }

    @GetMapping("/api/contracts")
    List<ContractSummary> contracts() {
        return ledger.list().stream()
                .map(open -> new ContractSummary(
                        open.code().value(), open.opening().title(), open.opening().awardValue()))
                .toList();
    }

    @GetMapping("/api/contracts/{code}/ledger")
    ResponseEntity<LedgerView> contract(@PathVariable String code) {
        // A badly formed code is treated like an unknown one.
        Optional<ContractLedger> open =
                ContractCode.isValid(code) ? ledger.find(new ContractCode(code)) : Optional.empty();
        return ResponseEntity.of(open.map(ContractController::toView));
    }

    private static LedgerView toView(ContractLedger ledger) {
        var opening = ledger.opening();
        return new LedgerView(
                ledger.code().value(),
                opening.title(),
                opening.publicBody(),
                opening.contractor(),
                ledger.openedAt(),
                opening.awardValue(),
                ledger.used(),
                opening.awardValue().minus(ledger.used()),
                opening.lines().stream()
                        .map(line -> new LineView(
                                line.name(),
                                line.covers(),
                                line.contingency(),
                                line.budget(),
                                ledger.used(line),
                                ledger.left(line)))
                        .toList(),
                ledger.entries().reversed().stream().map(EntryView::of).toList());
    }
}
