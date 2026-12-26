package io.github.oliesta.acb.spend.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AcbReferenceTest {

    private static final String KNOWN = "ACB-2026-STD01-000123-6";

    @Test
    @DisplayName("SPD-009: the check character matches the example in the rules")
    void spd009KnownReference() {
        assertThat(AcbReference.issue(2026, new ContractCode("STD01"), 123)).hasToString(KNOWN);
        assertThat(AcbReference.parse(KNOWN).orElseThrow().contract()).isEqualTo(new ContractCode("STD01"));
    }

    @Test
    @DisplayName("SPD-009: every single wrong character is caught")
    void spd009CatchesEveryWrongCharacter() {
        for (int i = "ACB-".length(); i < KNOWN.length(); i++) {
            if (KNOWN.charAt(i) == '-') {
                continue;
            }
            for (char wrong : "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()) {
                if (wrong != KNOWN.charAt(i)) {
                    String typed = KNOWN.substring(0, i) + wrong + KNOWN.substring(i + 1);
                    assertThat(AcbReference.parse(typed)).as(typed).isEmpty();
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ACB", "ACB-2026-STD01-123-6", "XYZ-2026-STD01-000123-6", "ACB-2026-STD01-000123-6-6"})
    @DisplayName("SPD-009: anything in another form is refused")
    void spd009WrongForm(String typed) {
        assertThat(AcbReference.parse(typed)).isEmpty();
    }

    @Test
    @DisplayName("SPD-INV-3: numbers never run past six digits or start again")
    void spdInv3NumbersRunOut() {
        ContractCode code = new ContractCode("STD01");
        assertThat(AcbReference.issue(2026, code, 999_999).value()).contains("-999999-");
        assertThatThrownBy(() -> AcbReference.issue(2026, code, 1_000_000)).hasMessageStartingWith("SPD-009");
    }
}
