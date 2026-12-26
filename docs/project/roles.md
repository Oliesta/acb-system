# Volunteer Roles and Work Packages

Status: Proposed. Owner: @Oliesta.

This document splits the work into **roles** (who) and **work packages** (what). Use it when recruiting volunteers, so every request names one role, one work package and a fixed time commitment. How to recruit safely, with message templates, is in [Volunteer outreach](outreach.md).

## Principles

- **2 hours a week.** Volunteers give about 2 hours a week, and at least 6 hours a month. More is welcome, never expected.
- **Small, time-boxed asks.** Volunteers commit to a work package for a set period, not to the project open-ended.
- **Every deliverable lands in the repository.** Work is done through pull requests and follows the [Contributing guide](../../CONTRIBUTING.md).
- **Docs first.** Most work packages produce or check documentation before any code.
- **Phase 1 first.** Recruit for the [Phase 1 prototype](phase-1-delivery-plan.md) before anything else. It is also the main requirement for funding (see [Funding](funding.md)).

## Roles

| ID | Role | Phase needed | Commitment (proposed) | Skills |
|----|------|--------------|-----------------------|--------|
| R01 | Project coordinator | Now | Maintainer | Planning, outreach, decisions. Held by @Oliesta |
| R02 | Technical lead | Now | Maintainer | Software architecture, technology choices, code review. Held by @Oliesta |
| R03 | Backend developer | Phase 1 | About 2 hours a week, to end March 2027 | Java, Spring Boot, PostgreSQL |
| R04 | Frontend developer | Phase 1 | About 2 hours a week, to end March 2027 | React or Next.js, TypeScript, accessible design |
| R05 | Blockchain engineer | Phase 1 | About 2 hours a week, January to February 2027 | Public chains, Merkle trees, key management |
| R06 | Legal adviser (pro bono) | Now | About 2 hours a week, 3 months | South African company law, POPIA, defamation |
| R07 | Quantity surveyor or construction cost professional | Phase 1 | About 2 hours a week, 2 months | Bills of quantities, construction pricing |
| R08 | Security reviewer | Phase 1 | 6 to 12 hours in total per review | Threat modelling, application security |
| R09 | Data engineer | Phase 1 | About 2 hours a week, to end March 2027 | Web data collection, open data standards (OCDS) |
| R10 | UX and content designer | Phase 1 | About 2 hours a week, to end March 2027 | Plain-language design, mobile-first interfaces |
| R11 | Funding and grant lead | Now | About 2 hours a week, ongoing | Grant writing, donor research |
| R12 | Community partnerships lead | Phase 2 | About 2 hours a week, 6 months | Community organising, civil society networks |
| R13 | Co-maintainer and second reviewer | Now | About 2 hours a week, 6 months | Experienced software engineer. Reviews pull requests as the second reviewer required by the [Contributing guide](../../CONTRIBUTING.md#review), and can act for the maintainer when they are away |
| R14 | Public partner and funding applicant | Now | About 2 hours a week, more near a deadline | Runs, or is willing to register, a South African private for-profit company. Comfortable being publicly linked to the project. See [Public partner](#public-partner) |

## Work packages

Each work package has one owning role, clear deliverables and the docs it updates.

| ID | Work package | Owner | Deliverables | Docs updated | Depends on |
|----|--------------|-------|--------------|--------------|------------|
| WP01 | Legal entity and funding eligibility | R06, R11 | Recommendation on entity type (non-profit company, trust or company), including whether a separate for-profit company is needed for [UNICEF funding](funding.md#unicef-venture-fund-fit) and what each means for funding eligibility | [Overview](../context/overview.md) Q6, Q7 | None |
| WP02 | Legal review of the publishing model | R06 | Written advice on defamation, POPIA basis for processing and the POPIA journalism exclusion | Overview Q5, [Flags rules](../domains/flags/rules.md) | None |
| WP03 | Architecture review and technology choices | R02 | ADRs for language, framework, database and hosting, building on the findings of [SPIKE-001](../../spikes/001-spend-ledger/README.md) | New ADRs | None |
| WP04 | Spend ledger service | R03 | Ledger API with budget lines, spend entries, ACB references and tests named after SPD rules | [Spend ledger rules](../domains/spend/rules.md) | WP03 |
| WP05 | Public portal and reference lookup | R04, R10 | Contract page, ledger view, ACB reference lookup | [Disclosure rules](../domains/disclosure/rules.md) | WP03, WP04 |
| WP06 | Anchoring | R05 | Anchoring service following [ADR-008](../architecture/decision-records/ADR-008-anchor-with-opentimestamps.md) and [SPIKE-002](../../spikes/002-anchoring/README.md), with a platform-wide root per anchor and published verification steps | [ADR-002](../architecture/decision-records/ADR-002-public-chain-anchoring.md) | WP03 |
| WP07 | Realistic stadium example | R07 | Bill of quantities for the [stadium example](../context/example-stadium.md), benchmark unit prices, review of thresholds for flags F08 and F14 | Stadium example, Flags rules | None |
| WP08 | Public data sources | R09 | One working collector, following the [SPIKE-004](../../spikes/004-etender-data/README.md) recommendation (Q2, Q10) | [Sources rules](../domains/sources/rules.md) | WP03 |
| WP09 | Security review | R08 | Review of the threat model and prototype, rules for T12 and T18 | [Threat model](../architecture/security.md) | WP04 |
| WP10 | Funding pipeline | R11, R14 | Maintained funding list and application drafts | [Funding](funding.md) | WP01 |
| WP11 | Pilot partner search | R12, R01 | Shortlist of pilot projects, contractors and community partners (Q4, Q8) | Overview | Phase 1 complete |
| WP12 | POPIA impact assessment | R06 | Completed assessment (PRV-004) | [ADR-003](../architecture/decision-records/ADR-003-personal-information-off-chain.md) | WP02 |

### Minimum team for Phase 1

R01 and R02 are both held by @Oliesta. Recruit these first: **R03, R04, R06, R07 and R13**. With them, WP01 to WP05 and WP07 can run in parallel, and the prototype can be shown to funders and pilot partners.

## Public partner

The maintainer decided on 23 December 2026 to work with a public partner instead of applying for funding under a real name. The partner's company applies for grants such as the [UNICEF Venture Fund](funding.md#unicef-venture-fund-fit) and is the project's public face for that purpose.

A partner MUST:

- choose this public role freely, after a full [safety conversation](#safety-conversation) as a visible role
- have no company, director or shareholder that bids for public tenders, and no link to a public body or political party that creates a conflict
- accept in writing that the company has no control over what the platform publishes (IND-004), and that the code stays under the MIT licence
- keep the identities of the coordinator and volunteers confidential (PRV-005)
- agree how grant money is held, spent and reported, before applying.

**Honesty with funders.** Applications MUST be truthful. The partner tells the funder that the project coordinator works under a pseudonym for safety, and asks **before applying** whether that is acceptable. Nobody may be left out of an answer that asks for them, and nobody may claim work they did not do.

A lawyer MUST review the agreement before it is signed.

## Volunteer terms

Every volunteer agrees to these terms before starting work:

- **Unpaid.** The role is voluntary. No payment, equity or future employment is promised.
- **Licence.** Contributions are licensed under the project's [MIT Licence](../../LICENSE).
- **Conflict of interest.** Volunteers MUST declare privately to the coordinator, never on GitHub, any current work for a public body, a bidder on public tenders or a political party. A declared conflict does not exclude someone, but they MUST NOT work on flags, sources or pilot selection that involve that organisation.
- **Representation.** Volunteers MUST NOT speak for the project to government, funders or the media without the coordinator's approval.
- **No real data.** Volunteers MUST use invented names and figures in examples and tests, and MUST NOT name or accuse individuals.
- **Safety.** Volunteers have the [safety conversation](#safety-conversation) before they agree to these terms. The project cannot guarantee anonymity.
- **Identity.** Volunteers choose whether to be public or use a pseudonym ([Contributing privately](../../CONTRIBUTING.md#contributing-privately)). Nobody may reveal another volunteer's identity, including after leaving.
- **Credit.** Credit is off by default and given only if the volunteer chooses it in writing (PRV-006). A volunteer who needs a reference should say so before starting. The coordinator uses a pseudonym, so it may have to come from a partner organisation, and it would link the volunteer to the project.
- **Access.** Access is earned in [stages](outreach.md#building-trust-in-stages). Roles with keys, moderation or personal information need an identity check by a go-between.
- **Stepping back.** A volunteer can step back at any time and should hand over their work in progress.

## Onboarding steps

1. Read the [README](../../README.md), the [Overview](../context/overview.md) and the [Contributing guide](../../CONTRIBUTING.md).
2. Have the [safety conversation](#safety-conversation) with the coordinator and choose to be public or use a pseudonym, ideally before any GitHub activity.
3. Confirm the volunteer terms and declare any conflict of interest privately to the coordinator.
4. Receive a GitHub issue for the assigned work package, with its deliverables and end date. The issue names the role, not the person, unless they chose to be public.
5. Join Slack if they want to, after reading what other members can see ([Using Slack](outreach.md#using-slack)).
6. Agree a check-in rhythm with the coordinator (proposed: a message every 2 weeks).

## Safety conversation

A short, calm conversation, matched to the role. The coordinator covers the points for the volunteer's group and answers questions honestly.

| Group | Roles | Level of risk | What to cover |
|-------|-------|---------------|---------------|
| Building the software | R03, R04, R05, R07, R08, R09, R10 | Low in Phase 1, which uses invented data and already published records | GitHub activity is public and permanent. Pseudonyms and credit are the volunteer's choice |
| Visible or trusted roles | R06, R11, R12, R13, R14 | Higher, because these people are known to others or hold access | The points above, plus why access is limited and what to do if approached or pressured |
| Working with real projects | Watchdogs, moderators, and anyone in the Phase 2 pilot | Highest. People have been harmed for exposing tender fraud | A full safety briefing by the community partner before any activity. See [ADR-010](../architecture/decision-records/ADR-010-protect-contributor-identities.md) |

Anyone who works for a public body or a bidder should get independent legal advice first, whatever their role. The levels are the project's own judgement and are reviewed before each phase.
