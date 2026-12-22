# SPIKE-003: Can confirmations, keys and payroll totals be trusted?

Status: Complete
Date: 2026-12-22
Owner: @Oliesta
Time box: 1 day

Follows [SPIKE-001](../001-spend-ledger/README.md), which showed that payee codes and signatures work mechanically. This spike attacks them. Code is throwaway.

## Questions

| # | Question | Rules involved |
|---|----------|----------------|
| C1 | Can a contractor confirm its own entries by pretending to be the payee? | SPD-015, EVD-010 |
| C2 | Which design stops that, and what can it not stop? | SPD-015, threat T14 |
| C3 | What can the portal honestly claim about a confirmed entry? | SPD-015, FLG-002 |
| C4 | How do per-user keys, lost keys and stolen keys work without rewriting history? | SPD-013, threat T18 |
| C5 | Do payroll totals reveal individual wages when few people are paid? | SPD-017, DSC-008 |

## Scope

In scope: attacks on the SPIKE-001 code, and a minimal in-memory model of each fix, with tests.

Out of scope: sending real messages, real supplier data, real identity checks, and key storage hardware.

## Pass criteria

- Each attack is reproduced by a test before a fix is proposed.
- Each fix has a test showing the attack fails, or the remaining weakness is written down.
- Rules that claim more than the evidence supports are corrected.

## Result

The first design was unsafe in two places: contractors could confirm their own entries, and payroll totals could reveal one person's wage. Both attacks are reproduced by tests. The fixes reduce them but do not remove them completely, and the remaining gaps are listed below. 19 tests pass. Tests whose names contain `REMAINING` pass because the weakness is still there.

## Answers

| # | Answer |
|---|--------|
| C1 | **Yes.** In SPIKE-001 the payee code is returned to whoever records the entry, which is the contractor. It can invent a supplier and confirm the entry itself. |
| C2 | The platform sends the code directly to a contact that did not come from the contractor. Companies can also search for every entry that names them, so they do not depend on the contractor giving them a reference. **Neither stops a supplier that colludes with the contractor.** |
| C3 | Only how the confirmation was obtained. Two labels are needed: through an independently sourced contact, or through a contact supplied by the contractor. Neither proves that goods were delivered. |
| C4 | Each user has their own key. Adding or revoking a key is a ledger event approved by 2 platform admins. A revoked key cannot add entries, even backdated ones. Entries made after a suspected theft are marked, not deleted. |
| C5 | **Yes.** A payroll run with 1 worker publishes that worker's exact wage, and the line balance reveals it even if the payroll event is hidden. Holding runs back until at least 5 different people are included fixes this case. **Comparing two months can still reveal the wage of one new worker.** |

## Findings

| ID | Finding | Classification | Action |
|----|---------|----------------|--------|
| F1 | Contractors could confirm their own entries. SPIKE-001 answered question S6 too strongly. | Decision Wrong | SPD-015 rewritten, SPD-019 added, [ADR-009](../../docs/architecture/decision-records/ADR-009-payee-confirmation-levels.md) proposed, SPIKE-001 corrected |
| F2 | EVD-010 said only the payee holds the code. That was false. | Decision Wrong | EVD-010 and flags F13 and F15 corrected |
| F3 | A supplier could only dispute an entry if the contractor gave it the reference. | Doc Missing | SPD-020: search by company registration number |
| F4 | No official public source of supplier contact details was found. Treasury's supplier database appears to be limited to government users. This was a short web search, not confirmed with Treasury or the CIPC. | Open | Open question Q9 |
| F5 | Lost and stolen keys had no process. | Doc Missing | SPD-021, threat T18 |
| F6 | Small payroll groups reveal individual wages. | Doc Missing (privacy) | SPD-022. The minimum of 5 is proposed and needs legal review (Q5) |
| F7 | Comparing payroll totals between months can still reveal one person's wage. | Open (privacy) | Input to the POPIA assessment (WP12). MUST be settled before real payroll is published |
| F8 | Private payslip references do not catch ghost workers, because the contractor holds those references too. | Decision Wrong | Threat T15 corrected. Only comparison with people seen on site helps |

## How to run

```sh
cd spikes/003-confirmation-trust
python3 -m unittest -v
```
