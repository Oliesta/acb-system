package io.github.oliesta.acb.spend.application;

import io.github.oliesta.acb.ledger.EventLog;
import io.github.oliesta.acb.ledger.NewEvent;
import io.github.oliesta.acb.ledger.RecordedEvent;
import io.github.oliesta.acb.spend.domain.AcbReference;
import io.github.oliesta.acb.spend.domain.ContractCode;
import io.github.oliesta.acb.spend.domain.ContractLedger;
import io.github.oliesta.acb.spend.domain.LedgerAlreadyOpen;
import io.github.oliesta.acb.spend.domain.LedgerNotOpen;
import io.github.oliesta.acb.spend.domain.LedgerOpened;
import io.github.oliesta.acb.spend.domain.Order;
import io.github.oliesta.acb.spend.domain.SpendCommitted;
import io.github.oliesta.acb.spend.domain.SpendEvent;
import io.github.oliesta.acb.spend.domain.SpendPaid;
import io.github.oliesta.acb.spend.domain.SpendReversed;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

/** What can be done with a contract's spend ledger. Everything is rebuilt from events, so nothing can drift (STK-005). */
@Service
public class SpendLedger {

    private static final Clock SOUTH_AFRICA = Clock.system(ZoneId.of("Africa/Johannesburg"));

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

    /** Records an order and issues its ACB reference. */
    public AcbReference commit(ContractCode code, Order order) {
        return change(code, SpendCommitted.TYPE, ledger -> ledger.commit(order, today())).reference();
    }

    public void pay(AcbReference reference, LocalDate date, String proofOfPaymentHash) {
        change(reference.contract(), SpendPaid.TYPE, ledger ->
                ledger.pay(reference, date, proofOfPaymentHash, today()));
    }

    public void reverse(AcbReference reference, String reason) {
        change(reference.contract(), SpendReversed.TYPE, ledger -> ledger.reverse(reference, reason));
    }

    public Optional<ContractLedger> find(ContractCode code) {
        return replay(code, events.read(code.value()));
    }

    /** Every open ledger as it was opened, without its entries. */
    public List<ContractLedger> list() {
        return events.readAll(LedgerOpened.TYPE).stream().map(this::opened).toList();
    }

    private <E extends SpendEvent> E change(ContractCode code, String type, Function<ContractLedger, E> decide) {
        NewEvent added = events.write(code.value(), history -> {
            ContractLedger ledger = replay(code, history).orElseThrow(() -> new LedgerNotOpen(code));
            return new NewEvent(type, decide.apply(ledger));
        });
        @SuppressWarnings("unchecked")
        E event = (E) added.data();
        return event;
    }

    private Optional<ContractLedger> replay(ContractCode code, List<RecordedEvent> history) {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        // open() makes sure that this is always the first event.
        ContractLedger ledger = opened(history.getFirst());
        history.stream().skip(1).map(this::toSpendEvent).forEach(ledger::apply);
        return Optional.of(ledger);
    }

    private ContractLedger opened(RecordedEvent event) {
        return new ContractLedger(
                new ContractCode(event.contract()),
                event.recordedAt(),
                json.treeToValue(event.data(), LedgerOpened.class));
    }

    private SpendEvent toSpendEvent(RecordedEvent event) {
        Class<? extends SpendEvent> type = switch (event.type()) {
            case SpendCommitted.TYPE -> SpendCommitted.class;
            case SpendPaid.TYPE -> SpendPaid.class;
            case SpendReversed.TYPE -> SpendReversed.class;
            // Skipping it could show a wrong balance.
            default -> throw new IllegalStateException("Unknown event type " + event.type() + " at " + event.seq());
        };
        return json.treeToValue(event.data(), type);
    }

    private static LocalDate today() {
        return LocalDate.now(SOUTH_AFRICA);
    }
}
