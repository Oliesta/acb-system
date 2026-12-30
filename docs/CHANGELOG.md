# Documentation Changelog

## 2026-12-28

- Added a [feature backlog](project/backlog.md), and made the README say clearly that it describes the finished system. A volunteer pointed out that it read as if ACB references already worked.

## 2026-12-26

- The maintainer accepted [ADR-015](architecture/decision-records/ADR-015-branches-and-environments.md): work merges into `develop`, and `main` is production. Added guides for [environments](operations/environments/README.md) and [releasing](operations/releasing.md), and rules STK-017 to STK-021.
- First step of the spend ledger (WP04): opening a contract with its budget lines, shown on a public page. Nobody can write through the web until entries can be signed.
- Added the [ledger rules](domains/ledger/rules.md) (LED-009 to LED-012, event format and history check), rules SPD-023 and SPD-024, and the [API specification](api/specification.md). SPD-001 and SPD-002 are more exact.
- Second step of the spend ledger (WP04): orders, payments, reversals and ACB references, with a public page to [look up a reference](api/specification.md). Entries can only be recorded by the example data until they can be signed.
- Added rules SPD-025 (amounts must agree) and SPD-026 (no future dates). SPD-005, SPD-008, SPD-009 and SPD-013 are more exact. Payees without a company registration number are an open question for the legal review.
- Added [Slack](project/outreach.md#using-slack) for day-to-day volunteer conversation, with privacy rules.
- Recorded that the [letter to National Treasury](project/national-treasury-letter.md) was sent, with a follow-up date of 11 January 2027.

## 2026-12-23 (operations)

- Added the [local environment guide](operations/environments/local.md) and the [runbook](operations/runbook.md). The guide replaces the "Run it" steps in the Engineering standard.
- Added `compose.dev.yaml`, so the backend and portal can run outside Docker during development.

## 2026-12-23 (project skeleton)

- Added the project skeleton for WP03: backend, database accounts and first migration, portal, containers, and automated checks. WP03 still needs a second reviewer, because it touches ledger storage and account permissions.
- Added the [Engineering standard](standards/engineering.md).
- Spring Boot 4.2.1 and Flyway 13.15.0 were adopted before the 2-week waiting period, because the older versions or their images had known critical vulnerabilities with fixes available.
- Flyway runs as a separate step, so the application never receives the database owner's password.

## 2026-12-23 (technology accepted)

- The maintainer accepted ADR-011 to ADR-014 after three changes: Java 25 with Spring Boot instead of Python, Flyway for database changes, and Next.js exported as static files. Anchoring stays a small Python job.
- Docker Compose is used for the prototype. Kubernetes is a review trigger, not a current choice. Added rules STK-015 and STK-016.

## 2026-12-23 (technology proposals and public partner)

- Proposed [ADR-011](architecture/decision-records/ADR-011-java-spring-boot-backend.md) (Python and FastAPI, later changed to Java), [ADR-012](architecture/decision-records/ADR-012-postgresql-append-only.md) (PostgreSQL, append-only), [ADR-013](architecture/decision-records/ADR-013-nextjs-static-portal.md) (React static portal) and [ADR-014](architecture/decision-records/ADR-014-portable-hosting.md) (hosting), with rules STK-001 to STK-014.
- Added role R14, [public partner](project/roles.md#public-partner), with an outreach template, risk D10 and open question Q14.

## 2026-12-23 (faster Phase 1)

- The maintainer moved the prototype target from 30 June to before April 2027. The [delivery plan](project/phase-1-delivery-plan.md) now has a core demo on 31 January and the full prototype on 26 March 2027.
- Volunteer time is now about 2 hours a week, and at least 6 hours a month.
- Completing the legal review moved from a Phase 1 exit criterion to a condition for starting Phase 2. Real supplier names are not shown publicly before legal advice.
- Checked UNICEF Venture Fund requirements at the source and updated [Funding](project/funding.md): only for-profit companies are eligible and real names are required.
- Added rules for [using AI tools](../CONTRIBUTING.md#using-ai-tools) and risk D9.

## 2026-12-23 (welcoming outreach)

- Rewrote the [outreach templates](project/outreach.md#templates) to lead with the purpose, the work and what volunteers gain. Safety detail moved to a [safety conversation](project/roles.md#safety-conversation) during onboarding, matched to each role.
- Softened the wording in the README and [Contributing privately](../CONTRIBUTING.md#contributing-privately). The rules in ADR-010 are unchanged.

## 2026-12-23 (outreach under an alias)

- Rewrote [Volunteer outreach](project/outreach.md) for recruiting under an alias: contact channels, where to recruit, go-betweens, trust in stages, warning signs and new templates. Personal LinkedIn is no longer used.
- Added threat T25. Changed the volunteer terms on references and access. Raised delivery risk D1 to High.

## 2026-12-23 (decisions accepted)

- The maintainer accepted [ADR-002](architecture/decision-records/ADR-002-public-chain-anchoring.md), [ADR-005](architecture/decision-records/ADR-005-independent-transparency-platform.md), [ADR-006](architecture/decision-records/ADR-006-phased-rollout-independent.md), [ADR-007](architecture/decision-records/ADR-007-tender-spend-ledger.md) and [ADR-010](architecture/decision-records/ADR-010-protect-contributor-identities.md).
- [ADR-003](architecture/decision-records/ADR-003-personal-information-off-chain.md) stays Proposed until the legal review, and is followed as a working rule until then.

## 2026-12-23 (contributor safety)

- Proposed [ADR-010](architecture/decision-records/ADR-010-protect-contributor-identities.md) with rules PRV-005 to PRV-016: identities are protected by default and mostly not collected.
- Added [Contributing privately](../CONTRIBUTING.md#contributing-privately) and a notice in [SECURITY.md](../SECURITY.md) that the project is not a whistleblower channel.
- Changed the volunteer terms, onboarding and outreach templates: credit is off by default, risks are explained first, and conflicts of interest are declared privately.
- Added threats T20 to T24, risk D8, and open questions Q12 and Q13. Worker disputes are now limited to group counts.

## 2026-12-22 (first anchor confirmed)

- The [SPIKE-002](../spikes/002-anchoring/README.md) test anchor is confirmed in Bitcoin block 981179. The completed proof is stored in the repository.

## 2026-12-22 (Phase 3 flags)

- Phase 3 starts with flags F09, F02 and F04, decided by the maintainer. Answers open question Q11.
- Proposed the conditions each of the three MUST meet before it is published. Updated the Phase 3 exit criteria, ADR-006 (still Proposed) and risk D6.

## 2026-12-22 (National Treasury letter)

- Western Cape confirmed by the maintainer as the Phase 1 province (Q4).
- Drafted the [letter to National Treasury](project/national-treasury-letter.md) asking to collect the eTender award list and reporting the amount fault (Q10). Not sent.

## 2026-12-22 (SPIKE-004)

- ADR-009 accepted by the maintainer.
- Ran [SPIKE-004](../spikes/004-etender-data/README.md): quality of published eTender award data. Answers open question Q2. Award amounts in the official open data feed are 10 or 100 times too high in almost every record compared, and most awards are missing.
- Proposed rules SRC-007 to SRC-010: unconfirmed amounts, personal information in snapshots, wording for missing records, and failed retrievals.
- Added data readiness for flags F01 to F09. Only F09 is ready.
- Proposed Western Cape for Phase 1. Added open questions Q10 and Q11, and updated WP08 and risk D6.

## 2026-12-22 (SPIKE-003)

- Ran [SPIKE-003](../spikes/003-confirmation-trust/README.md): attacks on payee confirmation, user keys and payroll totals. 19 tests pass.
- Corrected the SPIKE-001 answer S6: contractors could confirm their own entries.
- Proposed [ADR-009](architecture/decision-records/ADR-009-payee-confirmation-levels.md). Rewrote SPD-015 and EVD-010, added SPD-019 to SPD-022, and updated flag F15 and DSC-008.
- Corrected threats T14, T15 and T18, and added T19. Added open question Q9.

## 2026-12-22 (technical lead and repository settings)

- @Oliesta holds the technical lead role (R02) as well as coordinator (R01).
- Added role R13, co-maintainer and second reviewer, so sensitive changes are never accepted on one person's approval. Updated the Phase 1 plan's minimum team, critical path and risks D1 and D5, and added an outreach template for R13.
- Added [Repository settings](project/repository.md) with the GitHub description and topics, to be applied on GitHub by the maintainer.

## 2026-12-22 (Phase 1 plan)

- ADR-008 accepted by the maintainer.
- Added the [Phase 1 delivery plan](project/phase-1-delivery-plan.md): fixed prototype scope, milestones M0 to M5 ending 30 June 2027, acceptance criteria per work package, critical path, delivery risks D1 to D7 and an indicative budget.
- Linked the plan from the overview, roles, funding and README.

## 2026-12-22 (SPIKE-002)

- Ran [SPIKE-002](../spikes/002-anchoring/README.md): a real anchor through OpenTimestamps, live cost measurements on Base, Polygon PoS and Bitcoin, and an independent verifier.
- Added [ADR-008](architecture/decision-records/ADR-008-anchor-with-opentimestamps.md) (Proposed) with rules LED-005 to LED-008. Proposed answer to open question Q3.
- Updated ADR-002, the architecture, threat T12 and work package WP06 to match.

## 2026-12-22 (SPIKE-001)

- Ran [SPIKE-001](../spikes/001-spend-ledger/README.md): spend ledger, ACB references, signing, Merkle anchoring and private payroll lookups. 35 tests pass.
- Corrected the stadium example: its lines totalled R10,100,000. Contingency is now R400,000.
- SPD-002: overlap needs human review. SPD-003: budgets include VAT. SPD-009: references end with a Luhn mod 36 check character. SPD-018: payslip references must be random.
- Added LED-004 to ADR-002: each leaf's random value must be kept and published.

## 2026-12-22

- Added [Volunteer roles and work packages](project/roles.md): 12 roles, 12 work packages, volunteer terms including conflict of interest declarations, and onboarding steps.
- Added [Volunteer outreach](project/outreach.md) with LinkedIn message templates.
- Added [Funding](project/funding.md) with a readiness checklist and the UNICEF Venture Fund blockchain call (closed 10 March 2026).
- Linked open questions Q6 and Q7 to the funding document.

## 2026-11-05 (contributor guide)

- Added the [Contributing guide](../CONTRIBUTING.md) and a pull request template.
- Moved the change process and writing standards from the documentation index into the Contributing guide.
- Rewrote the project README in a more formal style, without icons.

## 2026-11-05 (spend ledger)

- Restored the original ACB idea as the core: a per-tender spend ledger with ACB references printed on invoices. See [ADR-007](architecture/decision-records/ADR-007-tender-spend-ledger.md).
- Added Spend ledger rules (`SPD`) and the [village stadium example](context/example-stadium.md).
- Amended IND-002 in ADR-005 (still Proposed): the spend ledger needs the contractor to take part. Other features stay independent.
- Amended ADR-006 (still Proposed): Phase 1 is now a ledger prototype and Phase 2 a pilot project.
- Added flags F10 to F16, rules EVD-009, EVD-010, TND-006, DSC-008, DSC-009, and threats T13 to T18.
- Changed LED-002 in ADR-002 to also anchor after Paid spend entries.

## 2026-11-05 (later)

- Clarified the core purpose: the ACB System is an independent public transparency platform. It does not approve, block or hold payments. See [ADR-005](architecture/decision-records/ADR-005-independent-transparency-platform.md).
- Superseded ADR-001 by ADR-005, and ADR-004 by ADR-006.
- Archived the payments (`PAY`) and milestones (`MIL`) rules. Their IDs are retired.
- Added Sources (`SRC`) and Flags (`FLG`) rules. Rewrote Tenders, Evidence and Disclosure rules.
- Rewrote the overview, glossary, architecture and threat model around independence, provenance, right of reply and watchdog safety.
- Changed LED-002 in ADR-002 to anchor after new flags and observations instead of payment authorisations.

## 2026-11-05

- Created the documentation structure.
- Refined the concept: the system is an evidence and approval layer over existing government payment rails, not a custodian of public funds. See [ADR-001](architecture/decision-records/ADR-001-funds-stay-on-government-rails.md).
- Added ADR-001 to ADR-004 as Proposed.
- Added domain rules for tenders, milestones, evidence, payments and disclosure.
- Removed all references to a former lead company. The project has no lead company.
