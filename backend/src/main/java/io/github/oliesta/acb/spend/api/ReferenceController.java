package io.github.oliesta.acb.spend.api;

import io.github.oliesta.acb.spend.application.SpendLedger;
import io.github.oliesta.acb.spend.domain.AcbReference;
import io.github.oliesta.acb.spend.domain.ContractLedger;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Lets anyone check a reference from an order or invoice (SPD-014). See docs/api/specification.md. */
@RestController
class ReferenceController {

    record FoundReference(String contract, String contractTitle, EntryView entry) {}

    private final SpendLedger ledger;

    ReferenceController(SpendLedger ledger) {
        this.ledger = ledger;
    }

    @GetMapping("/api/references/{typed}")
    ResponseEntity<FoundReference> lookUp(@PathVariable String typed) {
        Optional<AcbReference> reference = AcbReference.parse(typed);
        if (reference.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.of(ledger.find(reference.get().contract()).flatMap(found -> view(found, reference.get())));
    }

    private static Optional<FoundReference> view(ContractLedger ledger, AcbReference reference) {
        return ledger.entry(reference)
                .map(entry -> new FoundReference(
                        ledger.code().value(), ledger.opening().title(), EntryView.of(entry)));
    }
}
