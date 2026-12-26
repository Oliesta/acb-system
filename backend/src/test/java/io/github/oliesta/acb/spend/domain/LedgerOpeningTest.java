package io.github.oliesta.acb.spend.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class LedgerOpeningTest {

    private static BudgetLine line(String name, String budget) {
        return new BudgetLine(name, "Something specific", Rand.of(budget), false);
    }

    private static LedgerOpened open(String award, boolean reviewed, BudgetLine... lines) {
        return new LedgerOpened("Clinic", "Example Municipality", "Example Builders", Rand.of(award), List.of(lines), reviewed);
    }

    @Test
    @DisplayName("SPD-INV-2: lines that add up to the award are accepted, to the cent")
    void spdInv2ExactTotal() {
        assertThat(open("0.30", true, line("A", "0.10"), line("B", "0.20")).lines()).hasSize(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"99.99", "100.01"})
    @DisplayName("SPD-INV-2: a difference of one cent is refused")
    void spdInv2OneCentOut(String award) {
        assertThatThrownBy(() -> open(award, true, line("A", "60"), line("B", "40")))
                .isInstanceOf(RuleBroken.class)
                .hasMessageStartingWith("SPD-INV-2");
    }

    @Test
    @DisplayName("SPD-001: at least one line is required")
    void spd001NeedsLines() {
        assertThatThrownBy(() -> open("0", true)).hasMessageStartingWith("SPD-001");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    @DisplayName("SPD-001: a line needs a name and a description")
    void spd001NeedsNameAndDescription(String missing) {
        assertThatThrownBy(() -> new BudgetLine(missing, "Covers", Rand.of("1"), false)).hasMessageStartingWith("SPD-001");
        assertThatThrownBy(() -> new BudgetLine("Name", missing, Rand.of("1"), false)).hasMessageStartingWith("SPD-001");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01"})
    @DisplayName("SPD-001: a line budget must be more than zero")
    void spd001PositiveBudget(String budget) {
        assertThatThrownBy(() -> line("A", budget)).hasMessageStartingWith("SPD-001");
    }

    @Test
    @DisplayName("SPD-001: line names must differ, ignoring capitals and outer spaces")
    void spd001UniqueNames() {
        assertThatThrownBy(() -> open("2", true, line("Seating", "1"), line(" SEATING ", "1")))
                .hasMessageStartingWith("SPD-001");
    }

    @Test
    @DisplayName("SPD-002: a person must confirm that lines do not overlap")
    void spd002NeedsReview() {
        assertThatThrownBy(() -> open("1", false, line("A", "1"))).hasMessageStartingWith("SPD-002");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.001", "10.999", "1000000000000"})
    @DisplayName("SPD-003: amounts are whole cents, within the size the database can hold")
    void spd003WholeCents(String amount) {
        assertThatThrownBy(() -> Rand.of(amount)).hasMessageStartingWith("SPD-003");
    }

    @Test
    @DisplayName("SPD-003: equal amounts are equal however they are written")
    void spd003SameAmount() {
        assertThat(Rand.of("1E+3")).isEqualTo(Rand.of("1000.00")).hasToString("1000.00");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "AB", "ABCDEFGHIJK", "std01", "STD-1", "STD01\n", "\u00c9TD01"})
    @DisplayName("SPD-024: a contract code uses A to Z and 0 to 9, 3 to 10 characters")
    void spd024Format(String code) {
        assertThatThrownBy(() -> new ContractCode(code)).hasMessageStartingWith("SPD-024");
    }
}
