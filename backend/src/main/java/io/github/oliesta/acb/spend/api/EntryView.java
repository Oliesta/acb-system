package io.github.oliesta.acb.spend.api;

import io.github.oliesta.acb.spend.domain.AcbReference;
import io.github.oliesta.acb.spend.domain.Payee;
import io.github.oliesta.acb.spend.domain.Quantity;
import io.github.oliesta.acb.spend.domain.Rand;
import io.github.oliesta.acb.spend.domain.SpendEntry;
import java.time.LocalDate;

/** An entry as the public sees it. */
record EntryView(
        AcbReference reference,
        String stage,
        String line,
        Payee payee,
        String description,
        LocalDate date,
        Rand total,
        Rand vat,
        Quantity quantity,
        Rand unitPrice,
        String contingencyUse,
        LocalDate paidOn,
        String proofOfPaymentHash,
        String reversalReason) {

    static EntryView of(SpendEntry entry) {
        var order = entry.order();
        var payment = entry.payment();
        var reversal = entry.reversal();
        String stage = switch (entry.stage()) {
            case COMMITTED -> "Committed";
            case PAID -> "Paid";
            case REVERSED -> "Reversed";
        };
        return new EntryView(
                entry.reference(),
                stage,
                order.line(),
                order.payee(),
                order.description(),
                order.date(),
                order.total(),
                order.vat(),
                order.quantity(),
                order.unitPrice(),
                order.contingencyUse(),
                payment == null ? null : payment.date(),
                payment == null ? null : payment.proofOfPaymentHash(),
                reversal == null ? null : reversal.reason());
    }
}
