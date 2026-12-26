# Spend Ledger Rules

## Responsibility
Keeps a public, line-by-line record of how each awarded tender's funds are used. Issues ACB references. Never holds or moves money. See [ADR-007](../../architecture/decision-records/ADR-007-tender-spend-ledger.md).

## Invariants
- SPD-INV-1: Budget = award value + published variations.
- SPD-INV-2: Sum of line item budgets = budget.
- SPD-INV-3: Every ACB reference is unique across the whole system and never reused.

## Opening a ledger
- SPD-023: A contract MUST have only one spend ledger. A second opening MUST be refused.
- SPD-024: A contract code MUST be 3 to 10 characters, using only the letters A to Z and the digits 0 to 9. It never changes, because it is part of every ACB reference.
  Valid: `STD01`. Invalid: `std-01`.

## Budget rules
- SPD-001: A ledger MUST be opened with line items taken from the contract's bill of quantities or pricing schedule. Each line has a name, a Rand budget and a description of what it covers. Names MUST be different, ignoring capital letters, and each budget MUST be more than zero.
- SPD-002: Line items MUST NOT overlap. Each kind of cost belongs to exactly one line. Overlap cannot be detected by code, so line descriptions MUST be reviewed by a person when the ledger opens. A ledger MUST NOT open without confirmation that this was done, and the confirmation is part of the event.
  Valid: scoreboards only in "Seating and fixtures". Invalid: scoreboards in both "Seating and fixtures" and "Equipment and furniture".
- SPD-003: Amounts MUST be in Rand, to the cent. Line budgets and balances MUST include VAT. Ledger entries are records only. They MUST NOT be tokens, have no value, and cannot be transferred.
- SPD-004: Moving budget between lines MUST be recorded as a reallocation with a reason. A reallocation over 10% of either line's original budget MUST be flagged. (Proposed threshold.)
- SPD-005: Every drawdown from a contingency line MUST state what it paid for. A line is marked as contingency when the ledger opens.

## Funds in
- SPD-006: Each payment the contractor receives from the public body MUST be recorded as "funds in", with its date, amount and source: public body data, contractor record, or both. When both exist and differ, both are shown.

## Spend entries
- SPD-007: Each order, purchase, subcontract payment or payroll run MUST be recorded as a spend entry with: line item, amount (VAT shown separately), payee, description, date, and quantity and unit price where they apply.
- SPD-008: The payee MUST be a company identified by registered name and registration number, or "Payroll" for wages. A registration number has the form `2015/123456/07`.
- SPD-025: An entry's total MUST include VAT, and MUST be more than zero. VAT MUST be zero or more, and less than the total. Where quantity and unit price are given, both MUST be given, the unit price includes VAT, and quantity times unit price, rounded to the cent, MUST equal the total.
  Valid: 2,000 bags at R95.00, total R190,000.00. Invalid: 2,000 bags at R95.00, total R195,000.00.
- SPD-026: The date of an order or payment MUST NOT be later than the day it is recorded, in South African time.
- SPD-009: Recording an entry issues an ACB reference in the form `ACB-<year>-<contract code>-<6-digit number>-<check character>`. The check character MUST be a Luhn mod 36 check over the year, contract code and number, so that typing errors are caught at lookup. The year is the year the entry was recorded, in South African time. The number counts up from 1 for each contract and never starts again, even in a new year. The reference MUST appear on the matching order or invoice.
  Valid: `ACB-2026-STD01-000123-6`. Invalid: an invoice paid from the project with no ACB reference.
- SPD-010: An entry has two stages: **Committed** (order placed, reference issued) and **Paid** (payment made, proof of payment hash attached). Invoice files are hashed when uploaded.
- SPD-011: An entry MUST be recorded within 5 working days of the order or payment. Later entries are marked late.
- SPD-012: A spend MUST NOT take a line below zero. The contractor must record a reallocation first.
- SPD-013: Entries are append-only and signed by the contractor's account. A correction is a reversing entry with a reason, linked to the original. Reversing an entry returns its total to the line. A reversed entry MUST NOT be paid or reversed again.

## Checking entries
- SPD-014: Anyone with an ACB reference MUST be able to look it up and see: amount, line item, payee company, date and stage.
- SPD-015: A payee MAY confirm or dispute an entry using a code. The portal MUST show how the response was obtained: "through an independently sourced contact" or "through a contact supplied by the contractor". Only the first counts as **independently confirmed**. Disputes MUST be shown and feed the flags, with worker disputes limited by [PRV-013](../../architecture/decision-records/ADR-010-protect-contributor-identities.md). See [ADR-009](../../architecture/decision-records/ADR-009-payee-confirmation-levels.md).
  Valid: "Confirmed through a contact supplied by the contractor". Invalid: "Confirmed" with no source.
- SPD-019: The platform MUST send the code directly to the payee and MUST NOT show it to the contractor. Codes MUST be random, work once, and lock after 5 attempts. A contractor MUST NOT be able to replace an independently sourced contact.
- SPD-020: Anyone MUST be able to list all entries that name a company, by its registration number. A company MUST be able to dispute such an entry without having its ACB reference, once its identity has been checked.
- SPD-016: The portal MUST show the **unaccounted balance**: funds in minus paid spend entries.

## Payroll
- SPD-017: Wages MUST be published as totals per line item per pay period, with the number of workers. Individual wage entries MUST be stored off-chain and encrypted (see [ADR-003](../../architecture/decision-records/ADR-003-personal-information-off-chain.md)).
- SPD-018: Each worker MUST receive a private ACB reference on their payslip, so they can check their own entry was recorded with the right amount. The lookup MUST NOT show the worker's name. Payslip references MUST NOT be sequential: they MUST use at least 10 random characters, so nobody can guess other workers' references.

- SPD-022: A payroll total MUST NOT be published until it covers at least 5 different people. (Proposed minimum, subject to legal review.) Smaller runs are held and released together. Until then the portal shows "payroll held back to protect wages" with no amount, and leaves the amount out of public line balances and out of recorded spend.

## User keys
- SPD-021: Each contractor user MUST have their own signing key. Adding or revoking a key MUST be approved by 2 platform admins and recorded as a ledger event. A revoked key MUST NOT add entries. Entries signed after a suspected theft MUST be marked as suspect, never deleted. User names MUST NOT be public.

## Edge Cases
- **Fewer than 5 people paid over the whole contract:** the total is not published. How to show it is a question for the legal review (Q5).
- **A new worker joins a steady team:** comparing two months can reveal their wage. This is not solved yet and MUST be settled in the POPIA assessment before real payroll is published.
- **One invoice, several line items:** one entry per line, each with its own reference. The invoice carries all of them.
- **Reference reused on a second invoice:** the second use is flagged.
- **Order cancelled:** reversing entry, reference stays visible as reversed.
- **Reference typed wrongly:** lookup says that it looks mistyped, which is different from a well-formed reference that was never issued.
- **Payee without a company registration number** (sole trader, partnership or trust): cannot be recorded yet. A sole trader's name is personal information, so this MUST be settled in the legal review (Q5) before the pilot.
- **Retention money held back:** recorded as funds not yet received, not as spend.
- **Contractor stops recording:** the unaccounted balance grows and triggers a flag.
- **Contractor does not take part:** the contract record shows "spend ledger: not participating".
- **Subcontractor spends:** recorded as one entry by the main contractor. Nested ledgers for subcontractors MAY be added in Phase 4.

## Acceptance Criteria
- Every Paid entry has a reference, a line item and a proof of payment hash.
- A worker's payslip reference shows their amount and pay period, and nothing that identifies them.
- The unaccounted balance is visible on every contract page with a ledger.

## Rule Ownership
| Rule ID | Module | Test |
|---------|--------|------|
| SPD-INV-1 (no variations yet), SPD-INV-2, SPD-001 to SPD-003, SPD-023, SPD-024 | `backend`, module `spend` | `LedgerOpeningTest`, `SpendLedgerTest` |
| SPD-005, SPD-007 to SPD-010, SPD-012 to SPD-014, SPD-025, SPD-026, SPD-INV-3 | `backend`, module `spend` | `SpendEntryTest`, `AcbReferenceTest`, `SpendLedgerTest`. Signing (SPD-013), Payroll as a payee (SPD-008) and uploading files (SPD-010) are planned |
| All others | Spend ledger service, Contractor portal, Reference lookup | Planned |

## Owner
@Oliesta
