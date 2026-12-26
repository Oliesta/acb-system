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
import io.github.oliesta.acb.spend.domain.ContractCode;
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
            assertThat(open.code()).isEqualTo("OPEN1");
            assertThat(open.details()).isEqualTo(ExampleStadium.stadium());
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
        assertThat(ledger.list()).filteredOn(open -> open.code().equals("STD01")).hasSize(1);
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
                .andExpect(jsonPath("$.lines[2].budget").value("2500000.00"));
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
