# Flags Rules

## Responsibility
Calculates and publishes risk indicators on contract records and spend ledgers. A flag says "this is worth a closer look". It is **never** a finding of wrongdoing.

## Invariants
- FLG-INV-1: Every flag is produced by a published, versioned flag definition.

## Rules
- FLG-001: Every flag definition MUST be published with its method, data inputs and thresholds before it is used.
- FLG-002: Flags MUST be worded as facts and indicators, not accusations.
  Valid: "Awarded 9 days after the supplier was registered." Invalid: "Fraudulent award."
- FLG-003: Flags MUST be calculated from sourced data only, and every flag MUST link to the facts that triggered it.
- FLG-004: A named supplier or public body MUST be able to submit a reply to any flag. Replies MUST be shown next to the flag within 5 working days, unless they contain personal information or abuse. (Proposed timing.)
- FLG-005: A flag MUST NOT be based on a single unverified community observation.
- FLG-006: Flags MUST NOT name individual people.
- FLG-007: A change to a flag definition MUST be a new version. Past flags keep the version that produced them.
- FLG-008: A flag that was wrongly calculated MUST be withdrawn with a visible correction note, not silently deleted.

## Initial flag definitions (proposed, to be tested in the Phase 2 pilot)
| ID | Flag | Trigger |
|----|------|---------|
| F01 | Not advertised | Award found with no matching tender notice and no published deviation reason |
| F02 | Single bid | Only one bid received, where bid counts are published |
| F03 | New company | Supplier registered fewer than 90 days before tender closing, or a payee registered fewer than 90 days before its first spend entry |
| F04 | Possible split | Same public body and supplier, 2 or more awards within 30 days, each just under a procurement threshold |
| F05 | Large variation | Published variations total more than 20% of the original value |
| F06 | Overdue | Expected completion date passed with no published completion |
| F07 | Not observed | Verified community observations show a deliverable missing after its due date |
| F08 | Price outlier | Unit price more than 2 times the median of comparable awards or spend entries |
| F09 | Data removed | A source removed or changed a record after collection |
| F10 | Unaccounted funds | Unaccounted balance ([SPD-016](../spend/rules.md)) above 10% of funds in for more than 30 days |
| F11 | Late entries | More than 10% of a month's spend entries recorded later than 5 working days |
| F12 | Large reallocation | A reallocation over 10% of a line's original budget ([SPD-004](../spend/rules.md)) |
| F13 | Disputed entry | A payee or worker disputes the amount, payee or existence of a spend entry ([SPD-015](../spend/rules.md)). Worker disputes count only within the group limits in [PRV-013](../../architecture/decision-records/ADR-010-protect-contributor-identities.md) |
| F14 | Spend ahead of progress | A line is more than 75% spent, or payroll worker counts are more than 2 times observed counts, while verified observations show the work has not reached that stage |
| F15 | Unconfirmed payee | A spend entry over R100,000 not independently confirmed ([SPD-015](../spend/rules.md)) within 30 days |
| F16 | Not participating | A contract with no spend ledger, where participation was a contract condition |

### Data readiness for F01 to F09

Measured in [SPIKE-004](../../../spikes/004-etender-data/README.md) on published eTender data.

| Readiness | Flags | What is missing |
|-----------|-------|-----------------|
| Ready | F09 | Nothing. Needs our own snapshots |
| Partly ready | F02, F04 | F02: proof that bidder lists are complete. F04: supplier matching and procurement thresholds |
| Not ready | F01, F03, F05, F06, F07, F08 | F01: complete notices. F03: company registration dates. F05: variations. F06: completion dates. F07: community observations. F08: unit prices |

A flag that is not ready MUST NOT be published (see Missing data below).

### Phase 3 flags over public data

Decided by the maintainer on 22 December 2026: Phase 3 starts with F09, F02 and F04, in that order. The conditions below are proposed. Each MUST be met before that flag is published.

| Order | Flag | Conditions before publishing |
|-------|------|------------------------------|
| 1 | F09 Data removed | Changes are confirmed by a second successful retrieval at least 24 hours later. Failed retrievals never count ([SRC-010](../sources/rules.md)). The flag says what changed, not why |
| 2 | F02 Single bid | A person has checked the bidder list against the published award or bid documents. Where that is not possible, the record may show "One bidder listed on the eTender Portal" as a fact, but not as a flag |
| 3 | F04 Possible split | The threshold that applied to that public body on that date is published in the flag definition, and "just under" is defined as a percentage. A person has confirmed that the awards are to the same supplier, and has checked each amount ([SRC-007](../sources/rules.md)) |

F01, F03, F05, F06 and F08 are added over public data once a source supplies what is missing, by updating the readiness table first. F07 depends on community observations. This order does not limit flags calculated from spend ledgers or observations in Phase 2.

## Edge Cases
- **Missing data:** a flag that needs data that is not published MUST NOT fire. Missing publication may be its own flag (F01), but only where the source is known to be complete ([SRC-009](../sources/rules.md)).
- **Reply disputes the facts:** the flag stays, the reply is shown, and the facts are rechecked within 10 working days.
- **Legal demand to remove:** handled under the takedown process in [security.md](../../architecture/security.md), never by silent removal.

## Acceptance Criteria
- Every flag on the portal links to its definition version and its triggering facts.
- No flag text names an individual.

## Rule Ownership
| Rule ID | Module | Test |
|---------|--------|------|
| FLG-001 to FLG-008 | Flag engine, Right of reply | Planned |

## Owner
@Oliesta
