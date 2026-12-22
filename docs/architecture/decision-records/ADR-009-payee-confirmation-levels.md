# ADR-009: Show how each payee confirmation was obtained
Status: Accepted
Date: 2026-12-22
Owner: @Oliesta

## Context
Payee confirmation is a main defence against inflated and invented entries. [SPIKE-003](../../../spikes/003-confirmation-trust/README.md) showed that in the first design the contractor received the payee's code and could confirm its own entries. Sending the code from the platform helps only if the payee's contact details do not come from the contractor. No official public source of supplier contact details has been found yet (open question Q9).

## Decision
The platform sends confirmation codes itself, and the portal shows every confirmation with the way it was obtained: through an independently sourced contact, or through a contact supplied by the contractor. Only the first counts as independent evidence.

## Alternatives
- One "Confirmed" label for all: rejected because a contractor can produce it alone, so it would mislead the public.
- Accept only independently sourced contacts: rejected because many small suppliers could then not confirm at all.
- No payee confirmation: rejected because honest suppliers are still the best witnesses to inflated invoices.

## Consequences
- Easier: the portal never claims more than the evidence supports.
- Harder: independent contacts take work to find, and two labels need plain-language explanation. A supplier that colludes with the contractor can still confirm a false entry at the stronger level.

## Rules
SPD-015, SPD-019 and SPD-020 in the [Spend ledger rules](../../domains/spend/rules.md).

## Review Trigger
An official source of supplier contact details becomes available, or fewer than half of pilot entries over R100,000 are independently confirmed after 3 months.

## References
- Documentation: [Spend ledger rules](../../domains/spend/rules.md), [Flags rules](../../domains/flags/rules.md), [Threat model](../security.md)
- Tests or validation: `spikes/003-confirmation-trust/test_trust.py`
