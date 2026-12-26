package io.github.oliesta.acb.spend.api;

import io.github.oliesta.acb.spend.application.SpendLedger;
import io.github.oliesta.acb.spend.application.SpendLedger.OpenLedger;
import io.github.oliesta.acb.spend.domain.BudgetLine;
import io.github.oliesta.acb.spend.domain.ContractCode;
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

    record ContractLedger(
            String code,
            String title,
            String publicBody,
            String contractor,
            Instant openedAt,
            Rand budget,
            List<BudgetLine> lines) {}

    private final SpendLedger ledger;

    ContractController(SpendLedger ledger) {
        this.ledger = ledger;
    }

    @GetMapping("/api/contracts")
    List<ContractSummary> contracts() {
        return ledger.list().stream()
                .map(open -> new ContractSummary(
                        open.code(), open.details().title(), open.details().awardValue()))
                .toList();
    }

    @GetMapping("/api/contracts/{code}/ledger")
    ResponseEntity<ContractLedger> contract(@PathVariable String code) {
        // A badly formed code is treated like an unknown one.
        Optional<OpenLedger> open = ContractCode.isValid(code) ? ledger.find(new ContractCode(code)) : Optional.empty();
        return ResponseEntity.of(open.map(ContractController::toView));
    }

    private static ContractLedger toView(OpenLedger open) {
        var details = open.details();
        return new ContractLedger(
                open.code(),
                details.title(),
                details.publicBody(),
                details.contractor(),
                open.openedAt(),
                details.awardValue(),
                details.lines());
    }
}
