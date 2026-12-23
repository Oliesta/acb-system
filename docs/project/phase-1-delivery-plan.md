# Phase 1 Delivery Plan: Prototype

Status: Proposed
Date: 2026-12-22
Owner: @Oliesta

This plan turns Phase 1 of the [phased plan](../context/overview.md#phased-plan) into milestones, acceptance criteria and dates. Roles (R01 to R14) and work packages (WP01 to WP12) are defined in [Volunteer roles and work packages](roles.md).

## Goal

By **26 March 2027**, show a working prototype of the ACB System that runs the [village stadium example](../context/example-stadium.md) end to end, in public, with real anchoring, so that the project is ready to approach pilot partners and apply for funding (see [Funding](funding.md)).

The maintainer set the target on 23 December 2026: the whole prototype done before April. It relies on AI-assisted development, the working spikes, invented data, and volunteers giving about 2 hours a week.

AI tools shorten the coding. They do not shorten finding people, registering a company, legal advice or independent review, so those start first and are tracked separately below.

## Scope

### In scope

| Area | What the prototype does | Rules |
|------|-------------------------|-------|
| Spend ledger | Open a ledger, record funds in, spend entries, payroll, reallocations and reversals | SPD-001 to SPD-022 |
| ACB references | Issue references with check characters. Public lookup without an account | SPD-009, SPD-014, DSC-009 |
| Payee and worker checks | Payee confirm or dispute with a code sent by the platform, labelled by source. Search by company. Worker payslip lookup. Contacts are invented | SPD-015, SPD-018 to SPD-020 |
| Contractor entry | One demo contractor account that records entries through a simple web form | SPD-007, SPD-013 |
| Portal | Contract page with budget lines, entries, unaccounted balance and flags | DSC-001, DSC-005 to DSC-009 |
| Flags | F10 (unaccounted funds), F11 (late entries), F12 (large reallocation), F13 (disputed entry) | [Flags rules](../domains/flags/rules.md) |
| Anchoring | Platform-wide root per anchor through OpenTimestamps, completed proofs published | LED-001 to LED-008 |
| Verification | Downloadable batches, published verifier and verification steps | LED-003, LED-008 |
| Public data | One collector loading published tender and award data for the Western Cape, shown read-only | SRC-001 to SRC-004 |

### Out of scope

- Real contractors, real projects or any real personal information. All prototype data is invented.
- The watchdog field app, observation moderation and flags based on observations (Phase 2).
- Flags over public data (Phase 3, starting with F09, F02 and F04).
- Multiple contractor accounts, roles and permissions beyond the one demo account.
- Bank feeds, PAIA tracking and mobile apps (Phase 4).

A change to this scope MUST be agreed by the coordinator (R01) and recorded in this document before work starts on it.

## Milestones

| Milestone | Target date | Delivers | Exit check |
|-----------|-------------|----------|------------|
| **M0. Foundations** | 10 Jan 2027 | Technology and hosting ADRs, project skeleton, automated checks | WP03 accepted |
| **M1. Core demo** | 31 Jan 2027 | Stadium ledger with entries, references, lookup and anchoring, shown on a simple page | A visitor can look up a reference, and an anchored batch verifies |
| **M2. Portal** | 21 Feb 2027 | Full contract page, contractor form, disputes, flags F10 to F13 | WP04, WP05 and WP06 criteria met, awaiting second review |
| **M3. Public data** | 28 Feb 2027 | Western Cape award data, shown read-only | WP08 criteria met, awaiting second review |
| **M4. Tested and reviewed** | 19 Mar 2027 | Trial with at least 10 people outside the team, security review, fixes | WP04, WP05, WP06, WP08 and WP09 accepted |
| **M5. Prototype shown** | 26 Mar 2027 | End-to-end demonstration and video | All Phase 1 exit criteria met |

## Schedule

```text
                      Jan         Feb         Mar
Week starting         4 11 18 25  1  8 15 22  1  8 15 22
WP03 Foundations      #
WP04 Ledger              #  #  #  #  #
WP06 Anchoring              #  #  #
WP05 Portal                    #  #  #  #
WP08 Public data                        #  #
M4 Trial and fixes                            #  #  #
WP09 Security review                          #  #  #
M5 Demo                                                #
WP01 Entity           #  #  #  #  #  #
WP02 Legal review     #  #  #  #  #  #  #  #  #  #  #  #
WP07 Stadium BoQ            #  #  #  #  #  #
WP10 Funding          #  #  #  #  #  #  #  #  #  #  #  #
WP12 POPIA                          #  #  #  #  #  #  #
Recruiting            #  #  #  #  #  #  #  #  #  #  #  #
```

## Critical path

**WP03, then WP04, then WP05, then M5.**

The technical lead (R02) is @Oliesta, so WP03 and WP04 start in January 2027 without waiting for recruitment. Volunteers join as they arrive and pick up small tasks. The one person the plan cannot do without is a second reviewer (R13), needed by 1 March 2027 for M4.

The anchoring work (WP06) is smaller than first planned, because [ADR-008](../architecture/decision-records/ADR-008-anchor-with-opentimestamps.md) needs no wallet or chain integration, and [SPIKE-002](../../spikes/002-anchoring/README.md) already has a working verifier. The backend developer (R03) MAY take WP06 instead of recruiting a separate blockchain engineer (R05).

## Acceptance criteria

A work package is accepted when every criterion is met and the technical lead (R02) has approved it. Work packages that touch areas listed under [Review](../../CONTRIBUTING.md#review) also need the co-maintainer (R13) as second reviewer. Because R01 and R02 are the same person, those work packages MUST NOT be accepted on @Oliesta's approval alone.

| Work package | Acceptance criteria |
|--------------|---------------------|
| WP01 Legal entity | Written comparison of at least 2 entity types, covering cost, governance and funder eligibility (including UNICEF Venture Fund). Coordinator records the decision as an ADR. |
| WP02 Legal review | Written advice answering open question Q5. Any rule changes it requires are proposed as pull requests. |
| WP03 Foundations | Accepted ADRs for language, database and hosting. Coding and testing standards in `docs/standards/`. Automated checks on every pull request: tests, link check and no em dashes. |
| WP04 Ledger | Every SPD rule has at least one passing test named after it. Money uses exact decimals. All state changes are signed, append-only events. The [SPIKE-001](../../spikes/001-spend-ledger/README.md) and [SPIKE-003](../../spikes/003-confirmation-trust/README.md) findings are addressed. |
| WP05 Portal | A visitor without an account can open the stadium contract, see every line and entry, look up a reference, and see the unaccounted balance and flags F10 to F13. The pages work on a phone screen 360 pixels wide. No personal information appears on any page (DSC-002 scan passes). |
| WP06 Anchoring | Batches are submitted to at least 2 calendars every 24 hours and within 1 hour of a Paid entry. Proofs are completed within 48 hours. An alert fires when a proof is unconfirmed after 24 hours. The verifier and instructions are published. |
| WP07 Stadium example | A bill of quantities for the R10,000,000 stadium, benchmark unit prices for at least 10 common materials, and reviewed thresholds for flags F08 and F14. |
| WP08 Public data | One collector loads at least 12 months of published awards for the Western Cape, with a source and snapshot for every record (SRC-002, SRC-003). Written confirmation from National Treasury is on file, or the fallback in [SPIKE-004](../../spikes/004-etender-data/README.md#recommendation-for-wp08) is used. No personal information is published (SRC-008). |
| WP09 Security review | Written review of the prototype and threat model. Every high-severity finding is fixed or has an accepted plan before M5. Rules for threats T12 and T18 are written. |
| WP10 Funding | Funding list kept current. A draft application ready for the next suitable call. |
| WP12 POPIA assessment | Started before M5, with the personal information in Phases 1 and 2 listed. Completion is required before Phase 2, not Phase 1. |

## Definition of done

Any piece of work, not only a whole work package, is done when:

- the docs are updated first, or the pull request states `No doc impact, because <reason>`
- tests named after the affected Rule IDs pass
- automated checks pass
- review is complete under the [Contributing guide](../../CONTRIBUTING.md#review)
- the [documentation changelog](../CHANGELOG.md) has an entry

## Phase 1 exit criteria

Phase 1 is complete when all of these are met. They refine the exit criteria in the [Overview](../context/overview.md#phased-plan).

1. The stadium example runs end to end on a public website: ledger opened, funds in, spend entries, payroll, a disputed entry, flags and a completed anchor.
2. A person outside the team has verified an anchored entry using only the published verifier and instructions.
3. WP09 security review is complete, with no open high-severity findings.
4. The legal review (WP02) and the POPIA assessment (WP12) have started. Both MUST be complete before Phase 2.
5. A legal entity type has been chosen (WP01).
6. A 5-minute demonstration video or written walkthrough is published.

## Ways of working

- Each work package is a GitHub issue with its acceptance criteria, owner and target date.
- Progress is tracked on a GitHub project board with the columns To do, In progress, In review and Done.
- Volunteers give about 2 hours a week, and at least 6 hours a month. Tasks are sized to fit within 2 to 6 hours.
- The coordinator checks in with each active volunteer by message every 2 weeks.
- AI coding tools are welcome under the rules in the [Contributing guide](../../CONTRIBUTING.md#using-ai-tools).
- A short progress note is published at each milestone.
- If a work package will miss its date by more than 2 weeks, the owner tells the coordinator as soon as they know, and the plan is updated.

## Delivery risks

| ID | Risk | Likelihood | Impact | Response |
|----|------|------------|--------|----------|
| D1 | No second reviewer (R13) found by 1 March 2027 | High | High: M4 and M5 cannot be accepted | Recruit through the channels in [Volunteer outreach](outreach.md#where-to-recruit), including a go-between. As a fallback, ask an experienced engineer for one review of about 6 hours. The core demo MAY be shown before then if it is labelled "not independently reviewed". |
| D2 | Volunteers step back mid-work | High | Medium | Small, time-boxed work packages. Work lands in the repository through pull requests, so nothing is lost. Keep a shortlist of backup candidates for each role. |
| D3 | Legal review finds the publishing model unsafe | Low | High | WP02 starts in January. The stadium example uses invented data. Real supplier names (WP08) are not shown publicly until legal advice on doing so has been received. |
| D4 | Scope grows during the build | Medium | Medium | Scope changes need coordinator approval and an entry in this plan. |
| D5 | Dependence on one person: @Oliesta is coordinator and technical lead | High | High | Recruit the co-maintainer (R13) early. Decisions are recorded in docs, not in private messages. Repository admin access is shared with R13 once they reach [stage 3](outreach.md#building-trust-in-stages). |
| D6 | Published tender data is poor or unavailable. Confirmed as poor by [SPIKE-004](../../spikes/004-etender-data/README.md) | High | Low for Phase 1, medium for Phase 3 | Use the portal award list and cross-check amounts (SRC-007). Phase 3 starts with only the flags the data supports. WP08 is not on the critical path. M5 can pass with a smaller data set, noted in the progress note. |
| D7 | OpenTimestamps calendars are slow or unavailable | Low | Low | Submit to at least 2 calendars (LED-005) and resubmit on alert (LED-007). |
| D8 | A contributor or the maintainer is identified and threatened | Medium | High | Follow [ADR-010](../architecture/decision-records/ADR-010-protect-contributor-identities.md). Hold the [safety conversation](roles.md#safety-conversation) with every volunteer during onboarding. The maintainer agrees a personal safety plan with a specialist organisation before Phase 2. Work pauses if anyone is at risk. |
| D9 | AI-generated code hides mistakes | Medium | High | Tests are written from the rules, not from the code. A person reads and understands every change before it is merged. Security-sensitive changes need 2 people. |
| D10 | No suitable public partner (R14) found before the next blockchain call | High | Medium: the funding application waits, the prototype does not | Start looking in January. Do not lower the independence requirements to meet a deadline. |

## Indicative budget

Phase 1 is planned to run on volunteer time with minimal cash costs. Figures marked "quote needed" MUST be confirmed before they are used in a funding application.

| Item | Phase 1 cost | Notes |
|------|--------------|-------|
| Anchoring | R0 | Measured in [SPIKE-002](../../spikes/002-anchoring/README.md) |
| Hosting for the prototype | Quote needed | Depends on the hosting ADR in WP03. Free tiers or donated hosting SHOULD be sought first |
| Domain name | Quote needed | |
| Legal entity registration | Quote needed | Depends on the entity type chosen in WP01 |
| Legal advice | R0 | Pro bono (R06) |
| Security review | R0 | Volunteer review (R08). A paid, independent audit is planned before the Phase 2 pilot |
| Volunteer time | R0 | Unpaid |

## Links

- [Overview](../context/overview.md) and [ADR-006](../architecture/decision-records/ADR-006-phased-rollout-independent.md) for the phased plan
- [Volunteer roles and work packages](roles.md)
- [Funding](funding.md)
