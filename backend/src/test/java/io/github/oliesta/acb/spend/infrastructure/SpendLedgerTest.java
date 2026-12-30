package io.github.oliesta.acb.spend.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.oliesta.acb.IntegrationTest;
import io.github.oliesta.acb.spend.application.SpendLedger;
import io.github.oliesta.acb.spend.domain.AcbReference;
import io.github.oliesta.acb.spend.domain.ContractCode;
import io.github.oliesta.acb.spend.domain.ContractLedger;
import io.github.oliesta.acb.spend.domain.Order;
import io.github.oliesta.acb.spend.domain.Payee;
import io.github.oliesta.acb.spend.domain.Rand;
import io.github.oliesta.acb.spend.domain.SpendEntry;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class SpendLedgerTest extends IntegrationTest {

    @Autowired
    private SpendLedger ledger;

    @Autowired
    private ExampleStadium example;

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("STK-005: an opened ledger is rebuilt from its event, unchanged")
    void stk005RebuiltFromEvents() {
        ContractCode code = new ContractCode("OPEN1");
        ledger.open(code, ExampleStadium.stadium());
        assertThat(ledger.find(code)).hasValueSatisfying(open -> {
            assertThat(open.code()).isEqualTo(code);
            assertThat(open.opening()).isEqualTo(ExampleStadium.stadium());
        });
    }

    @Test
    @DisplayName("SPD-023: a second opening is refused")
    void spd023OnlyOneLedger() {
        ContractCode code = new ContractCode("OPEN2");
        ledger.open(code, ExampleStadium.stadium());
        assertThatThrownBy(() -> ledger.open(code, ExampleStadium.stadium())).hasMessageStartingWith("SPD-023");
    }

    @Test
    @DisplayName("The example loads once, however often the application starts")
    void exampleLoadsOnce() {
        example.run(null);
        assertThat(ledger.list()).filteredOn(open -> open.code().value().equals("STD01")).hasSize(1);
        assertThat(ledger.find(new ContractCode("STD01")).orElseThrow().entries()).hasSize(5);
    }

    @Test
    @DisplayName("STK-005: entries are rebuilt from events, unchanged, through every stage")
    void stk005EntriesRebuilt() {
        ContractCode code = new ContractCode("SPEND1");
        ledger.open(code, ExampleStadium.stadium());
        Order order = order("400.00");
        AcbReference paid = ledger.commit(code, order);
        AcbReference reversed = ledger.commit(code, order);
        ledger.pay(paid, order.date(), "ab".repeat(32));
        ledger.reverse(reversed, "Order cancelled");

        ContractLedger rebuilt = ledger.find(code).orElseThrow();
        assertThat(rebuilt.entry(paid)).hasValueSatisfying(entry -> {
            assertThat(entry.order()).isEqualTo(order);
            assertThat(entry.stage()).isEqualTo(SpendEntry.Stage.PAID);
            assertThat(entry.payment().proofOfPaymentHash()).isEqualTo("ab".repeat(32));
        });
        assertThat(rebuilt.entry(reversed).orElseThrow().reversal().reason()).isEqualTo("Order cancelled");
        assertThat(rebuilt.used()).isEqualTo(Rand.of("400.00"));
    }

    @Test
    @DisplayName("SPD-012, SPD-INV-3: orders placed at the same moment cannot overspend or share a reference")
    void spd012ManyOrdersAtOnce() throws Exception {
        ContractCode code = new ContractCode("SPEND2");
        ledger.open(code, ExampleStadium.stadium());
        // The line holds R100,000, so exactly 10 of these 20 orders fit.
        List<Callable<AcbReference>> orders = Collections.nCopies(20, () -> ledger.commit(code, order("10000.00")));
        Set<AcbReference> issued = new HashSet<>();
        int refused = 0;
        try (var pool = Executors.newFixedThreadPool(20)) {
            for (Future<AcbReference> result : pool.invokeAll(orders)) {
                try {
                    issued.add(result.get());
                } catch (ExecutionException e) {
                    assertThat(e.getCause()).hasMessageStartingWith("SPD-012");
                    refused++;
                }
            }
        }
        assertThat(issued).hasSize(10);
        assertThat(refused).isEqualTo(10);
        assertThat(ledger.find(code).orElseThrow().used()).isEqualTo(Rand.of("100000.00"));
    }

    @Test
    @DisplayName("SPD-001: spending needs an open ledger")
    void spd001NeedsOpenLedger() {
        assertThatThrownBy(() -> ledger.commit(new ContractCode("SPEND3"), order("1.00")))
                .hasMessageStartingWith("SPD-001");
    }

    private static Order order(String total) {
        return new Order(
                "Equipment and furniture", new Payee("Example Goals (Pty) Ltd", "2015/000009/07"), "Goal posts",
                LocalDate.parse("2026-12-01"), Rand.of(total), Rand.ZERO, null, null, null);
    }

    @Test
    @DisplayName("SPD-014: anyone can look up a reference, however it is typed")
    void spd014Lookup() throws Exception {
        String reference = ledger.find(new ContractCode("STD01")).orElseThrow().entries().getFirst().reference().value();
        mvc.perform(get("/api/references/{reference}", " " + reference.toLowerCase() + " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contractTitle").value("Example Village Stadium"))
                .andExpect(jsonPath("$.entry.reference").value(reference))
                .andExpect(jsonPath("$.entry.stage").value("Paid"))
                .andExpect(jsonPath("$.entry.line").value("Construction materials"))
                .andExpect(jsonPath("$.entry.payee.name").value("Example Building Supplies (Pty) Ltd"))
                .andExpect(jsonPath("$.entry.date").value("2026-12-01"))
                .andExpect(jsonPath("$.entry.total").value("190000.00"));
    }

    @Test
    @DisplayName("SPD-014: a typing error is told apart from a reference that was never issued")
    void spd014WrongReferences() throws Exception {
        mvc.perform(get("/api/references/ACB-2026-STD01-000123-6")).andExpect(status().isNotFound());
        mvc.perform(get("/api/references/ACB-2026-STD01-000124-6")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/references/hello")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("SPD-001: anyone can see the budget and its lines, with money as text")
    void spd001PublicView() throws Exception {
        mvc.perform(get("/api/contracts/STD01/ledger"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Example Village Stadium"))
                .andExpect(jsonPath("$.budget").value("10000000.00"))
                .andExpect(jsonPath("$.lines.length()").value(10))
                .andExpect(jsonPath("$.lines[2].name").value("Construction materials"))
                .andExpect(jsonPath("$.lines[2].budget").value("2500000.00"))
                .andExpect(jsonPath("$.lines[2].used").value("190000.00"))
                .andExpect(jsonPath("$.lines[2].left").value("2310000.00"))
                .andExpect(jsonPath("$.lines[9].contingency").value(true))
                .andExpect(jsonPath("$.used").value("544000.00"))
                .andExpect(jsonPath("$.left").value("9456000.00"))
                .andExpect(jsonPath("$.entries.length()").value(5))
                .andExpect(jsonPath("$.entries[4].quantity").value("2000"));
        mvc.perform(get("/api/contracts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("STD01")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"NOPE1", "std01", "x", "%27%20or%201=1"})
    @DisplayName("An unknown or badly formed code is not found")
    void unknownContract(String code) throws Exception {
        mvc.perform(get("/api/contracts/{code}/ledger", code)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("SPD-013: nobody can write through the web until entries can be signed")
    void spd013NoPublicWriting() throws Exception {
        mvc.perform(post("/api/contracts")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/contracts/STD01/ledger")).andExpect(status().isMethodNotAllowed());
    }
}
