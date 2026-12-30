package io.github.oliesta.acb.spend.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class SpendEntryTest {

    private static final LocalDate TODAY = LocalDate.parse("2026-12-31");
    private static final String PROOF = "ab".repeat(32);
    private static final Payee PAYEE = new Payee("Example Supplies (Pty) Ltd", "2015/000001/07");

    private final BudgetLine materials = new BudgetLine("Materials", "Cement and steel", Rand.of("1000"), false);
    private final BudgetLine contingency = new BudgetLine("Unforeseen", "Unforeseen costs", Rand.of("100"), true);
    private final ContractLedger ledger = new ContractLedger(
            new ContractCode("TEST1"),
            Instant.EPOCH,
            new LedgerOpened(
                    "Clinic", "Example Municipality", "Example Builders", Rand.of("1100"),
                    List.of(materials, contingency), true));

    private static Order order(String line, String total) {
        return new Order(line, PAYEE, "Goods", TODAY, Rand.of(total), Rand.ZERO, null, null, null);
    }

    private static Order priced(String total, String vat, String quantity, String unitPrice) {
        return new Order(
                "Materials", PAYEE, "Goods", TODAY, Rand.of(total), Rand.of(vat),
                quantity == null ? null : Quantity.of(quantity), unitPrice == null ? null : Rand.of(unitPrice), null);
    }

    private AcbReference record(Order order) {
        SpendCommitted event = ledger.commit(order, TODAY);
        ledger.apply(event);
        return event.reference();
    }

    private void pay(AcbReference reference) {
        ledger.apply(ledger.pay(reference, TODAY, PROOF, TODAY));
    }

    @Test
    @DisplayName("SPD-012: a line can be used to the last cent, and not one cent more")
    void spd012LineLimit() {
        record(order("Materials", "999.99"));
        assertThatThrownBy(() -> ledger.commit(order("Materials", "0.02"), TODAY)).hasMessageStartingWith("SPD-012");
        record(order("Materials", "0.01"));
        assertThat(ledger.left(materials)).isEqualTo(Rand.ZERO);
        assertThat(ledger.left(contingency)).isEqualTo(Rand.of("100"));
    }

    @Test
    @DisplayName("SPD-013: reversing returns the money to the line and keeps the entry visible")
    void spd013Reverse() {
        AcbReference committed = record(order("Materials", "600"));
        AcbReference paid = record(order("Materials", "400"));
        pay(paid);
        ledger.apply(ledger.reverse(committed, "Order cancelled"));
        ledger.apply(ledger.reverse(paid, "Goods returned"));
        assertThat(ledger.left(materials)).isEqualTo(Rand.of("1000"));
        assertThat(ledger.entries()).hasSize(2).allMatch(entry -> entry.stage() == SpendEntry.Stage.REVERSED);
        assertThat(ledger.entry(paid).orElseThrow().payment()).isNotNull();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    @DisplayName("SPD-013: a reversal needs a reason")
    void spd013NeedsReason(String reason) {
        AcbReference reference = record(order("Materials", "1"));
        assertThatThrownBy(() -> ledger.reverse(reference, reason)).hasMessageStartingWith("SPD-013");
    }

    @Test
    @DisplayName("SPD-010, SPD-013: an entry cannot be paid twice, or changed once reversed")
    void spd010StagesOnlyMoveForward() {
        AcbReference reference = record(order("Materials", "1"));
        pay(reference);
        assertThatThrownBy(() -> pay(reference)).hasMessageStartingWith("SPD-010");
        ledger.apply(ledger.reverse(reference, "Goods returned"));
        assertThatThrownBy(() -> pay(reference)).hasMessageStartingWith("SPD-010");
        assertThatThrownBy(() -> ledger.reverse(reference, "Again")).hasMessageStartingWith("SPD-013");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "abc", "ABABABABABABABABABABABABABABABABABABABABABABABABABABABABABABABAB"})
    @DisplayName("SPD-010: a payment needs a proof of payment hash")
    void spd010NeedsProof(String hash) {
        AcbReference reference = record(order("Materials", "1"));
        assertThatThrownBy(() -> ledger.pay(reference, TODAY, hash, TODAY)).hasMessageStartingWith("SPD-010");
    }

    @Test
    @DisplayName("SPD-009: only a reference issued for this contract can be paid or reversed")
    void spd009UnknownReference() {
        AcbReference other = AcbReference.issue(2026, new ContractCode("OTHER"), 1);
        assertThatThrownBy(() -> pay(other)).hasMessageStartingWith("SPD-009");
        assertThatThrownBy(() -> ledger.reverse(other, "Reason")).hasMessageStartingWith("SPD-009");
    }

    @Test
    @DisplayName("SPD-INV-3: a reversed reference is never used again, and numbers continue in a new year")
    void spdInv3NeverReused() {
        AcbReference first = record(order("Materials", "1"));
        ledger.apply(ledger.reverse(first, "Cancelled"));
        SpendCommitted next = ledger.commit(order("Materials", "1"), TODAY.plusDays(1));
        assertThat(first.value()).startsWith("ACB-2026-TEST1-000001-");
        assertThat(next.reference().value()).startsWith("ACB-2027-TEST1-000002-");
    }

    @Test
    @DisplayName("SPD-005: a contingency line needs to say what the money paid for")
    void spd005Contingency() {
        assertThatThrownBy(() -> ledger.commit(order("Unforeseen", "1"), TODAY)).hasMessageStartingWith("SPD-005");
        record(new Order("Unforeseen", PAYEE, "Pumps", TODAY, Rand.of("1"), Rand.ZERO, null, null, "Flooding"));
    }

    @Test
    @DisplayName("SPD-007: the line must exist")
    void spd007UnknownLine() {
        assertThatThrownBy(() -> ledger.commit(order("Catering", "1"), TODAY)).hasMessageStartingWith("SPD-007");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "2015/1/07", "201500000107", "Payroll"})
    @DisplayName("SPD-008: a payee needs a company registration number")
    void spd008Registration(String number) {
        assertThatThrownBy(() -> new Payee("Someone", number)).hasMessageStartingWith("SPD-008");
    }

    @ParameterizedTest
    @CsvSource({
        "190000.00, 24782.61, 2000, 95.00",
        "10.01, 0.00, 1.001, 10.00",
        "115.00, 15.00, ,"
    })
    @DisplayName("SPD-025: totals that agree with quantity and unit price are accepted")
    void spd025Accepted(String total, String vat, String quantity, String unitPrice) {
        assertThat(priced(total, vat, quantity, unitPrice).total()).isEqualTo(Rand.of(total));
    }

    @ParameterizedTest
    @CsvSource({
        "195000.00, 0, 2000, 95.00",
        "10.00, 0, 1.001, 10.00",
        "100, 0, 5, ",
        "100, 0, , 5",
        "0, 0, , ",
        "-1, 0, , ",
        "100, 100, , ",
        "100, -1, , ",
        "100, 0, 0, 100",
        "100, 0, 1.0001, 100"
    })
    @DisplayName("SPD-025: totals, VAT and quantities that cannot be right are refused")
    void spd025Refused(String total, String vat, String quantity, String unitPrice) {
        assertThatThrownBy(() -> priced(total, vat, quantity, unitPrice)).hasMessageStartingWith("SPD-025");
    }

    @Test
    @DisplayName("SPD-026: future orders and payments are refused")
    void spd026NoFutureDates() {
        LocalDate yesterday = TODAY.minusDays(1);
        assertThatThrownBy(() -> ledger.commit(order("Materials", "1"), yesterday)).hasMessageStartingWith("SPD-026");
        AcbReference reference = record(order("Materials", "1"));
        assertThatThrownBy(() -> ledger.pay(reference, TODAY, PROOF, yesterday)).hasMessageStartingWith("SPD-026");
    }
}
