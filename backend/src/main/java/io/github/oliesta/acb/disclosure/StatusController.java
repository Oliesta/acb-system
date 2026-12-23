package io.github.oliesta.acb.disclosure;

import io.github.oliesta.acb.ledger.LedgerSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Lets the portal show whether the ledger can be reached. */
@RestController
class StatusController {

    private final LedgerSummary ledger;

    StatusController(LedgerSummary ledger) {
        this.ledger = ledger;
    }

    record Status(String ledger, long events) {}

    @GetMapping("/api/status")
    Status status() {
        return new Status("available", ledger.eventCount());
    }
}
