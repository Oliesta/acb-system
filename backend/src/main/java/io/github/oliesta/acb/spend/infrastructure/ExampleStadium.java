package io.github.oliesta.acb.spend.infrastructure;

import io.github.oliesta.acb.spend.application.SpendLedger;
import io.github.oliesta.acb.spend.domain.AcbReference;
import io.github.oliesta.acb.spend.domain.BudgetLine;
import io.github.oliesta.acb.spend.domain.ContractCode;
import io.github.oliesta.acb.spend.domain.LedgerAlreadyOpen;
import io.github.oliesta.acb.spend.domain.LedgerOpened;
import io.github.oliesta.acb.spend.domain.Order;
import io.github.oliesta.acb.spend.domain.Payee;
import io.github.oliesta.acb.spend.domain.Quantity;
import io.github.oliesta.acb.spend.domain.Rand;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Loads the invented stadium from docs/context/example-stadium.md, once. Runs only with the "demo" profile. */
@Component
@Profile("demo")
class ExampleStadium implements ApplicationRunner {

    private static final ContractCode STADIUM = new ContractCode("STD01");
    private static final Payee BUILDING_SUPPLIES = new Payee("Example Building Supplies (Pty) Ltd", "2015/000001/07");
    private static final Payee EARTHWORKS = new Payee("Example Earthworks (Pty) Ltd", "2012/000002/07");
    private static final Payee FENCING = new Payee("Example Fencing (Pty) Ltd", "2019/000003/07");

    /** Not the hash of any real document. */
    private static final String INVENTED_PROOF = "0".repeat(64);

    private final SpendLedger ledger;

    ExampleStadium(SpendLedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            ledger.open(STADIUM, stadium());
        } catch (LedgerAlreadyOpen alreadyLoaded) {
            // Expected on every start after the first.
        }
        if (ledger.find(STADIUM).orElseThrow().entries().isEmpty()) {
            recordSpending();
        }
    }

    private void recordSpending() {
        AcbReference cement = ledger.commit(STADIUM, order(
                "Construction materials", BUILDING_SUPPLIES, "Cement, 50 kg bags", "2026-12-01",
                "190000.00", "24782.61", Quantity.of("2000"), Rand.of("95.00"), null));
        ledger.pay(cement, LocalDate.parse("2026-12-08"), INVENTED_PROOF);

        AcbReference levelling = ledger.commit(STADIUM, order(
                "Land and site preparation", EARTHWORKS, "Site levelling", "2026-12-02",
                "230000.00", "30000.00", null, null, null));
        ledger.pay(levelling, LocalDate.parse("2026-12-15"), INVENTED_PROOF);

        AcbReference wrongAmount = ledger.commit(STADIUM, order(
                "Safety and security", FENCING, "Temporary site fence", "2026-12-03",
                "87000.00", "11347.83", null, null, null));
        ledger.reverse(wrongAmount, "Amount entered incorrectly. Recorded again with the right amount");
        ledger.commit(STADIUM, order(
                "Safety and security", FENCING, "Temporary site fence", "2026-12-03",
                "78000.00", "10173.91", null, null, null));

        ledger.commit(STADIUM, order(
                "Contingency", EARTHWORKS, "Pumping and drainage", "2026-12-10",
                "46000.00", "6000.00", null, null, "Flooded foundations after heavy rain"));
    }

    private static Order order(
            String line, Payee payee, String description, String date, String total, String vat,
            Quantity quantity, Rand unitPrice, String contingencyUse) {
        return new Order(
                line, payee, description, LocalDate.parse(date), Rand.of(total), Rand.of(vat),
                quantity, unitPrice, contingencyUse);
    }

    static LedgerOpened stadium() {
        return new LedgerOpened(
                "Example Village Stadium",
                "Example Local Municipality",
                "Example Construction (Pty) Ltd",
                Rand.of("10000000.00"),
                List.of(
                        line("Land and site preparation", "500000.00", "Grading, excavation, levelling"),
                        line("Design and planning", "750000.00",
                                "Architects, engineers, permits, construction documents"),
                        line("Construction materials", "2500000.00", "Steel, concrete, masonry, roofing, insulation"),
                        line("Labour and subcontractors", "3500000.00",
                                "Foundations, framing, roofing, electrical, plumbing, HVAC, finishing"),
                        line("Seating and fixtures", "1250000.00", "Seating, bleachers, scoreboards, sound, lighting"),
                        line("Safety and security", "250000.00", "Fencing, gates, barriers, cameras, security staff"),
                        line("Concessions and restrooms", "500000.00", "Concession stands, restrooms"),
                        line("Landscaping and site amenities", "250000.00",
                                "Sidewalks, parking, landscaping, irrigation"),
                        line("Equipment and furniture", "100000.00", "Goal posts, furniture, loose equipment"),
                        line("Contingency", "400000.00", "Unforeseen costs, change orders, insurance")),
                true);
    }

    private static BudgetLine line(String name, String budget, String covers) {
        return new BudgetLine(name, covers, Rand.of(budget), name.equals("Contingency"));
    }
}
