package io.github.oliesta.acb;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class ApplicationTest extends IntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("The application starts with the application account and reads the ledger")
    void readsLedger() throws Exception {
        mvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ledger").value("available"))
                .andExpect(jsonPath("$.events").isNumber());
    }

    @Test
    @DisplayName("STK-016: health is reported without internal details")
    void stk016ReportsHealth() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }
}
