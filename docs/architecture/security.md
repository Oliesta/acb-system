# Security and Threat Model

Status: Proposed.

An independent transparency platform will have powerful enemies. The main risks are **contractors recording a false picture of their spending**, **false information getting published**, **people being harmed for reporting**, and **pressure to take content down**.

## Threats and controls

| ID | Threat | Control | Rule |
|----|--------|---------|------|
| T1 | False observations planted to smear a competitor or official | Only verified observations feed flags. Moderation before publication | [EVD-006](../domains/evidence/rules.md), [FLG-005](../domains/flags/rules.md) |
| T2 | Many fake watchdog accounts (Sybil attack) | Watchdogs are trained and onboarded through a community partner, not open sign-up | [Evidence rules](../domains/evidence/rules.md) |
| T3 | Fake or reused photos | In-app capture with time, GPS and hash. Duplicate fingerprints flagged | [EVD-002](../domains/evidence/rules.md), [EVD-003](../domains/evidence/rules.md) |
| T4 | GPS spoofing | GPS is one signal, never proof on its own | [EVD-004](../domains/evidence/rules.md) |
| T5 | Watchdogs identified and threatened | Identity never published and not held by the platform. Observations delayed 72 hours and location coarsened. Public places only | [EVD-007](../domains/evidence/rules.md), [DSC-004](../domains/disclosure/rules.md), [PRV-009](decision-records/ADR-010-protect-contributor-identities.md) |
| T6 | Defamation claims over flags | Factual wording, published methods, linked facts, right of reply, visible corrections | [FLG-001 to FLG-008](../domains/flags/rules.md) |
| T7 | Source documents removed to hide evidence | Snapshots of every document, and removal shown as a flag | [SRC-003](../domains/sources/rules.md), [SRC-004](../domains/sources/rules.md) |
| T8 | Operator quietly edits or deletes records | Append-only ledger anchored on-chain. Anyone can verify | [ADR-002](decision-records/ADR-002-public-chain-anchoring.md) |
| T9 | Pressure or capture through funding | No funder may control what is published | [IND-004](decision-records/ADR-005-independent-transparency-platform.md) |
| T10 | Takedown demands or platform shutdown | Takedown process below. Open data downloads and public code let others mirror the platform | [DSC-003](../domains/disclosure/rules.md) |
| T11 | Personal information leaks | No personal information on-chain. Automated scans of public files | [ADR-003](decision-records/ADR-003-personal-information-off-chain.md), [DSC-002](../domains/disclosure/rules.md) |
| T12 | Admin or anchoring keys stolen | No anchoring key exists under [ADR-008](decision-records/ADR-008-anchor-with-opentimestamps.md). Admin keys in a managed key service. Admin actions need 2 people and are ledger events | To be written before Phase 1 |
| T13 | Contractor records inflated amounts | Payees and workers can look up their reference and dispute it | [SPD-014](../domains/spend/rules.md), [SPD-015](../domains/spend/rules.md), flag F13 |
| T14 | Contractor pays a fake or related company, or confirms its own entries | Codes sent by the platform, confirmation source shown, new company check, price comparison. A colluding supplier can still confirm | [SPD-015, SPD-019, SPD-020](../domains/spend/rules.md), flags F03, F08, F15 |
| T15 | Ghost workers on payroll | Worker counts compared with site observations. Payslip references do not help, because the contractor holds them too | Flag F14 |
| T16 | Contractor simply does not record spending | Unaccounted balance is public | [SPD-016](../domains/spend/rules.md), flag F10 |
| T17 | One ACB reference reused on several invoices | Every reference is unique, reuse is flagged | [SPD-INV-3](../domains/spend/rules.md) |
| T18 | Contractor account taken over | A key per user, revoked by 2 admins, with later entries marked as suspect. 2-step sign-in and activity alerts | [SPD-021](../domains/spend/rules.md). Sign-in and alert rules to be written before Phase 2 |
| T19 | Payroll totals reveal one person's wage | Totals held until 5 different people are included. Comparing months remains a risk | [SPD-022](../domains/spend/rules.md), WP12 |
| T20 | Volunteers identified through Git, GitHub or LinkedIn, then threatened | Pseudonyms allowed, credit off by default, guidance before the first contribution. Past public activity cannot be recalled | [PRV-005 to PRV-007](decision-records/ADR-010-protect-contributor-identities.md) |
| T21 | Supplier or worker identified by what they dispute | Warning before submitting. Worker disputes shown only as delayed group counts. A supplier dispute on a named entry still reveals the supplier | [PRV-012, PRV-013](decision-records/ADR-010-protect-contributor-identities.md) |
| T22 | An insider leaks identities, or is forced to | Identities not collected, or held by at most 2 people. The community partner remains a target | [PRV-008, PRV-009](decision-records/ADR-010-protect-contributor-identities.md) |
| T23 | A whistleblower sends evidence through an unsafe channel | No tips accepted until a secure channel is reviewed. Referral to specialists | [PRV-014](decision-records/ADR-010-protect-contributor-identities.md) |
| T24 | The public maintainer is threatened to stop or change the project | Second maintainer, public code that others can continue, anchored records. Personal safety plan to be agreed privately | WP09, risk D8 |
| T25 | Someone volunteers in order to identify contributors, gain access or damage the project | Access earned in stages, identity check for trusted roles, 2 reviewers for sensitive changes, warning signs listed | [Volunteer outreach](../project/outreach.md#building-trust-in-stages) |

## Takedown process

1. Every takedown or correction demand is logged as a ledger event, without personal information of the requester.
2. Content is only removed if it is wrong, contains personal information, or a court orders it.
3. Removal is shown publicly as "removed" with the reason. Content is never silently deleted.
4. Legal demands go to the operating entity's legal adviser (open question Q6 in the [Overview](../context/overview.md)).

## What the system cannot do

- It cannot stop a payment or an award. It can only make problems visible.
- It cannot see what is never published, recorded or observed. Spending a contractor never records shows only as an unaccounted balance.
- It cannot detect a supplier and contractor who agree on the same false entry. Only prices, site observations and bank records can point to that.
- It cannot promise anyone complete anonymity, and it cannot provide physical protection.
- It cannot prove wrongdoing. Flags point to where people with authority should look.

## Review requirements

Changes to these areas MUST have a second human reviewer: authentication, authorisation, keys and secrets, personal information, watchdog data, payroll data, the spend ledger, flag definitions, moderation rules, and anything that changes what the portal shows.

## Reporting vulnerabilities

See [SECURITY.md](../../SECURITY.md).
