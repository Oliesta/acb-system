package io.github.oliesta.acb.spend.application;

import io.github.oliesta.acb.ledger.EventLog;
import io.github.oliesta.acb.ledger.NewEvent;
import io.github.oliesta.acb.ledger.RecordedEvent;
import io.github.oliesta.acb.spend.domain.ContractCode;
import io.github.oliesta.acb.spend.domain.LedgerOpened;
import io.github.oliesta.acb.spend.domain.LedgerAlreadyOpen;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

/** What can be done with a contract's spend ledger. Everything is rebuilt from events, so nothing can drift (STK-005). */
@Service
public class SpendLedger {

    public record OpenLedger(String code, Instant openedAt, LedgerOpened details) {}

    private final EventLog events;
    private final JsonMapper json;

    SpendLedger(EventLog events, JsonMapper json) {
        this.events = events;
        this.json = json;
    }

    public void open(ContractCode code, LedgerOpened opening) {
        events.write(code.value(), history -> {
            if (!history.isEmpty()) {
                throw new LedgerAlreadyOpen(code);
            }
            return new NewEvent(LedgerOpened.TYPE, opening);
        });
    }

    public Optional<OpenLedger> find(ContractCode code) {
        return events.read(code.value()).stream()
                .filter(event -> event.type().equals(LedgerOpened.TYPE))
                .findFirst()
                .map(this::toLedger);
    }

    public List<OpenLedger> list() {
        return events.readAll(LedgerOpened.TYPE).stream().map(this::toLedger).toList();
    }

    private OpenLedger toLedger(RecordedEvent event) {
        return new OpenLedger(
                event.contract(), event.recordedAt(), json.treeToValue(event.data(), LedgerOpened.class));
    }
}
