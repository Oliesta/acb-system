package io.github.oliesta.acb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LedgerStorageTest {

    /** Adds an event inside a transaction that is always rolled back, then runs the statement. */
    private static void addEventThen(String account, String sql) throws SQLException {
        try (Connection connection = TestDatabase.connectAs(account);
                Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                assertThat(statement.executeUpdate(insertAfter("ff"))).isEqualTo(1);
                statement.execute(sql);
            } finally {
                connection.rollback();
            }
        }
    }

    private static String insertAfter(String previous) {
        return """
                insert into ledger.event (kind, contract, payload, salt, prev_hash, hash)
                values ('test', 'TEST', '{"type":"test","contract":"TEST"}', decode(repeat('01', 32), 'hex'), decode(repeat('%s', 32), 'hex'),
                        sha256(gen_random_uuid()::text::bytea))
                """.formatted(previous);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "update ledger.event set kind = 'changed'",
        "delete from ledger.event",
        "truncate ledger.event"
    })
    @DisplayName("STK-003: the application account cannot change or remove events")
    void stk003ApplicationAccountCannotChangeHistory(String sql) {
        assertThatThrownBy(() -> addEventThen(TestDatabase.APP, sql))
                .hasMessageContaining("permission denied for table event");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "drop table ledger.event",
        "alter table ledger.event disable trigger all",
        "create table ledger.other (id int)",
        "create table public.other (id int)",
        "set role acb_owner"
    })
    @DisplayName("STK-003: the application account cannot switch the protection off")
    void stk003ApplicationAccountCannotSwitchProtectionOff(String sql) {
        assertThatThrownBy(() -> addEventThen(TestDatabase.APP, sql))
                .hasMessageMatching("(?s).*(must be owner|permission denied).*");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "update ledger.event set kind = 'changed'",
        "delete from ledger.event",
        "truncate ledger.event"
    })
    @DisplayName("LED-001: the trigger also refuses the owner account")
    void led001TriggerRefusesOwner(String sql) {
        assertThatThrownBy(() -> addEventThen(TestDatabase.OWNER, sql))
                .hasMessageContaining("append-only (LED-001)");
    }

    @Test
    @DisplayName("LED-001: two events cannot follow the same event")
    void led001HistoryCannotFork() {
        assertThatThrownBy(() -> addEventThen(TestDatabase.APP, insertAfter("ff")))
                .hasMessageContaining("event_prev_hash_key");
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"type\":\"other\",\"contract\":\"TEST\"}", "{\"type\":\"test\"}", "{}"})
    @DisplayName("LED-009: the columns must agree with the hashed text")
    void led009ColumnsMatchText(String payload) {
        String sql = insertAfter("fe").replace("{\"type\":\"test\",\"contract\":\"TEST\"}", payload);
        assertThatThrownBy(() -> addEventThen(TestDatabase.APP, sql)).hasMessageContaining("event_matches_payload");
    }
}
