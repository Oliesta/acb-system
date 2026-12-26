package io.github.oliesta.acb.ledger;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** The append-only history. This is the only way to add an event. */
@Service
public class EventLog {

    private static final int FORMAT_VERSION = 1;

    /** Any fixed number works, as long as nothing else in this database uses it. */
    private static final long WRITE_LOCK = 4_143_421;

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final SecureRandom random = new SecureRandom();

    EventLog(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    /**
     * Reads a contract's history, lets the caller check it and choose the next event, then adds that event. Writers
     * wait for each other, so the history cannot change in between (LED-011). If the caller throws, nothing is added.
     *
     * @return the event that was added
     */
    @Transactional
    public NewEvent write(String contract, Function<List<RecordedEvent>, NewEvent> decide) {
        // Released by PostgreSQL when the transaction ends.
        jdbc.sql("select pg_advisory_xact_lock(?)").param(WRITE_LOCK).query((row, n) -> 0).list();
        NewEvent event = decide.apply(read(contract));
        append(contract, event);
        return event;
    }

    /** A contract's events, oldest first. */
    @Transactional(readOnly = true)
    public List<RecordedEvent> read(String contract) {
        return jdbc.sql("select seq, payload from ledger.event where contract = ? order by seq")
                .param(contract)
                .query((row, n) -> parse(row.getLong("seq"), row.getString("payload")))
                .list();
    }

    /** Every event of one type, in order of contract. */
    @Transactional(readOnly = true)
    public List<RecordedEvent> readAll(String type) {
        return jdbc.sql("select seq, payload from ledger.event where kind = ? order by contract, seq")
                .param(type)
                .query((row, n) -> parse(row.getLong("seq"), row.getString("payload")))
                .list();
    }

    private void append(String contract, NewEvent event) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("version", FORMAT_VERSION);
        envelope.put("type", event.type());
        envelope.put("contract", contract);
        envelope.put("recordedAt", Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        envelope.put("data", event.data());
        String payload = json.writeValueAsString(envelope);

        byte[] salt = new byte[32];
        random.nextBytes(salt);
        byte[] previous = jdbc.sql("select hash from ledger.event order by seq desc limit 1")
                .query((row, n) -> row.getBytes("hash"))
                .optional()
                .orElse(EventHash.BEFORE_FIRST_EVENT);

        jdbc.sql("""
                        insert into ledger.event (kind, contract, payload, salt, prev_hash, hash)
                        values (?, ?, ?, ?, ?, ?)
                        """)
                .params(event.type(), contract, payload, salt, previous,
                        EventHash.chain(previous, EventHash.leaf(salt, payload)))
                .update();
    }

    private RecordedEvent parse(long seq, String payload) {
        JsonNode event = json.readTree(payload);
        return new RecordedEvent(
                seq,
                event.get("type").asString(),
                event.get("contract").asString(),
                Instant.parse(event.get("recordedAt").asString()),
                event.get("data"));
    }
}
