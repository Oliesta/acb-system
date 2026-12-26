import { type Entry, day, rand } from "./api";

/** Everything the public can see about one entry (SPD-014). */
export function EntryDetails({ entry }: { entry: Entry }) {
  return (
    <dl>
      <dt>Stage</dt>
      <dd>{stage(entry)}</dd>
      {entry.reversalReason && (
        <>
          <dt>Reason</dt>
          <dd>{entry.reversalReason}</dd>
        </>
      )}
      <dt>Amount</dt>
      <dd>
        {rand(entry.total)}, including {rand(entry.vat)} VAT
      </dd>
      {entry.quantity && entry.unitPrice && (
        <>
          <dt>Quantity</dt>
          <dd>
            {entry.quantity} at {rand(entry.unitPrice)} each
          </dd>
        </>
      )}
      <dt>Supplier</dt>
      <dd>
        {entry.payee.name}, registration {entry.payee.registrationNumber}
      </dd>
      <dt>Budget line</dt>
      <dd>{entry.line}</dd>
      {entry.contingencyUse && (
        <>
          <dt>Needed for</dt>
          <dd>{entry.contingencyUse}</dd>
        </>
      )}
      <dt>Ordered</dt>
      <dd>{day(entry.date)}</dd>
      <dt>Reference</dt>
      <dd>{entry.reference}</dd>
    </dl>
  );
}

function stage(entry: Entry): string {
  switch (entry.stage) {
    case "Committed":
      return "Ordered, not paid yet";
    case "Paid":
      return entry.paidOn ? `Paid on ${day(entry.paidOn)}` : "Paid";
    case "Reversed":
      return "Reversed, no longer counted";
  }
}
