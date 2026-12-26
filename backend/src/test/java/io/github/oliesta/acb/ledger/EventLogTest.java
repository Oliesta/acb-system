package io.github.oliesta.acb.ledger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.oliesta.acb.IntegrationTest;
import io.github.oliesta.acb.TestDatabase;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

class EventLogTest extends IntegrationTest {

    @Autowired
    private EventLog events;

    private static NewEvent note(String text) {
        return new NewEvent("note", Map.of("text", text));
    }

    /** Runs the published check, after making a change that is always rolled back. */
    private static List<String> problemsAfter(String change) throws Exception {
        String check = Files.readString(Path.of("../database/checks/verify_history.sql"));
        try (Connection connection = TestDatabase.connectAs(TestDatabase.OWNER);
                Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                statement.execute("alter table ledger.event disable trigger all");
                statement.execute(change);
                List<String> problems = new ArrayList<>();
                try (ResultSet rows = statement.executeQuery(check)) {
                    while (rows.next()) {
                        problems.add(rows.getString("contract") + ": " + rows.getString("problem"));
                    }
                }
                return problems;
            } finally {
                connection.rollback();
            }
        }
    }

    @Test
    @DisplayName("LED-010: hashes match values calculated outside the application")
    void led010KnownValues() {
        byte[] leaf = EventHash.leaf(new byte[32], "{}");
        assertThat(HexFormat.of().formatHex(leaf)).isEqualTo("df2fad6a42533aaab95db7d32ba62a1222257cd5908f1f5eb7ce850d55dc0709");
        assertThat(HexFormat.of().formatHex(EventHash.chain(EventHash.BEFORE_FIRST_EVENT, leaf)))
                .isEqualTo("670a3ca2377bc719d425f58219fb8d9bca8656d7cda606dbd4377014ddbb809e");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "nothing | select 1 | 0",
        "content | update ledger.event set payload = replace(payload, 'second', 'forged') where contract = 'LOG01' | 1",
        "salt | update ledger.event set salt = sha256(salt) where contract = 'LOG01' and payload like '%second%' | 1",
        "removal | delete from ledger.event where contract = 'LOG01' and payload like '%second%' | 1"
    })
    @DisplayName("LED-010: the published check finds changed and removed events")
    void led010CheckFindsTampering(String what, String change, int expected) throws Exception {
        if (events.read("LOG01").isEmpty()) {
            for (String text : List.of("first", "second \u00e9 \"quoted\"", "third")) {
                events.write("LOG01", history -> note(text));
            }
        }
        assertThat(problemsAfter(change)).as(what).hasSize(expected);
    }

    @Test
    @DisplayName("LED-009: an event reads back exactly as written")
    void led009ReadsBack() {
        events.write("LOG02", history -> note("Caf\u00e9, 100% \"safe\""));
        assertThat(events.read("LOG02")).singleElement().satisfies(event -> {
            assertThat(event.type()).isEqualTo("note");
            assertThat(event.contract()).isEqualTo("LOG02");
            assertThat(event.data().get("text").asString()).isEqualTo("Caf\u00e9, 100% \"safe\"");
        });
    }

    @Test
    @DisplayName("LED-011: a refused change adds nothing")
    void led011RefusedChangeAddsNothing() {
        assertThatThrownBy(() -> events.write("LOG03", history -> {
                    throw new IllegalStateException("refused");
                }))
                .hasMessage("refused");
        assertThat(events.read("LOG03")).isEmpty();
    }

    @Test
    @DisplayName("LED-011: of many writers at the same moment, each sees the one before")
    void led011WritersTakeTurns() throws Exception {
        int writers = 20;
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < writers; i++) {
            tasks.add(() -> {
                events.write("LOG04", history -> note("sees " + history.size()));
                return null;
            });
        }
        try (var pool = Executors.newFixedThreadPool(writers)) {
            for (Future<Void> result : pool.invokeAll(tasks)) {
                result.get();
            }
        }
        List<String> seen = events.read("LOG04").stream()
                .map(event -> event.data().get("text").asString())
                .toList();
        assertThat(seen).hasSize(writers);
        for (int i = 0; i < writers; i++) {
            assertThat(seen.get(i)).isEqualTo("sees " + i);
        }
    }
}
