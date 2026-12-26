package io.github.oliesta.acb.spend.infrastructure;

import io.github.oliesta.acb.spend.application.SpendLedger;
import io.github.oliesta.acb.spend.domain.BudgetLine;
import io.github.oliesta.acb.spend.domain.ContractCode;
import io.github.oliesta.acb.spend.domain.LedgerAlreadyOpen;
import io.github.oliesta.acb.spend.domain.LedgerOpened;
import io.github.oliesta.acb.spend.domain.Rand;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Loads the invented stadium from docs/context/example-stadium.md, once. Runs only with the "demo" profile. */
@Component
@Profile("demo")
class ExampleStadium implements ApplicationRunner {

    private final SpendLedger ledger;

    ExampleStadium(SpendLedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            ledger.open(new ContractCode("STD01"), stadium());
        } catch (LedgerAlreadyOpen alreadyLoaded) {
            // Expected on every start after the first.
        }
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
        return new BudgetLine(name, covers, Rand.of(budget));
    }
}
