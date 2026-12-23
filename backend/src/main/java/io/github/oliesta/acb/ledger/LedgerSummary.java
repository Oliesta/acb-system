package io.github.oliesta.acb.ledger;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

/** What other modules may know about the ledger as a whole. */
@Service
public class LedgerSummary {

    private final JdbcClient jdbc;

    LedgerSummary(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long eventCount() {
        return jdbc.sql("select count(*) from ledger.event").query(Long.class).single();
    }
}
