# ACB System Documentation

These docs are the source of truth for the ACB System. Code is derived from them. If code and docs disagree, the docs win until a human decides otherwise.

## Start here

1. [Overview](context/overview.md): the problem, who it is for, what it does and does not do, and the phased plan.
2. [Village stadium example](context/example-stadium.md): the original ACB idea, worked through for a R10,000,000 tender.
3. [Glossary](context/glossary.md): the exact meaning of every project term.
4. [Architecture](architecture/architecture.md): components, data flow and trust model.
5. [Security and threat model](architecture/security.md): how the system can be attacked, including by insiders.
6. [Engineering standard](standards/engineering.md): how to run, check and write the code.

## API

The public API is described in the [API specification](api/specification.md).

## Operations

| Document | Purpose |
|----------|---------|
| [Environments](operations/environments/README.md) | Local, staging and production, and which branch each one runs |
| [Releasing](operations/releasing.md) | How work moves from `develop` to `main`, and how to fix or undo a release |
| [Local environment guide](operations/environments/local.md) | Run and develop the system on your own computer |
| [Runbook](operations/runbook.md) | What to do when something fails |

## Project

| Document | Purpose |
|----------|---------|
| [Volunteer roles and work packages](project/roles.md) | Who is needed, for what, and on what terms |
| [Volunteer outreach](project/outreach.md) | How to recruit volunteers safely under an alias, with templates |
| [Funding](project/funding.md) | Funding readiness and opportunities |
| [Feature backlog](project/backlog.md) | What works today, and what is still to come |
| [Phase 1 delivery plan](project/phase-1-delivery-plan.md) | Prototype scope, milestones, acceptance criteria, risks and budget |
| [Letter to National Treasury](project/national-treasury-letter.md) | Request to collect eTender award data, and report of the amount fault |
| [Repository settings](project/repository.md) | GitHub description, topics and features |

## Spikes

Time-boxed technical experiments. Their code is throwaway; their findings feed the docs.

| Spike | Question | Status |
|-------|----------|--------|
| [SPIKE-001](../spikes/001-spend-ledger/README.md) | Can the spend ledger, ACB references and anchoring work as designed? | Complete |
| [SPIKE-002](../spikes/002-anchoring/README.md) | Which public chain should we anchor to, and what does it cost? | Complete |
| [SPIKE-003](../spikes/003-confirmation-trust/README.md) | Can confirmations, keys and payroll totals be trusted? | Complete |
| [SPIKE-004](../spikes/004-etender-data/README.md) | Is the public eTender award data usable? | Complete |

## Decisions

Architecture Decision Records (ADRs) live in [decision-records](architecture/decision-records/).

| ADR | Title | Status |
|-----|-------|--------|
| [ADR-001](architecture/decision-records/ADR-001-funds-stay-on-government-rails.md) | Funds stay on government payment rails | Superseded by ADR-005 |
| [ADR-002](architecture/decision-records/ADR-002-public-chain-anchoring.md) | Anchor batched hashes to a public chain | Accepted |
| [ADR-003](architecture/decision-records/ADR-003-personal-information-off-chain.md) | Personal information stays off-chain | Proposed, followed as a working rule until the legal review |
| [ADR-004](architecture/decision-records/ADR-004-phased-rollout.md) | Phased rollout, transparency first | Superseded by ADR-006 |
| [ADR-005](architecture/decision-records/ADR-005-independent-transparency-platform.md) | Independent transparency platform, no role in approving funds | Accepted |
| [ADR-006](architecture/decision-records/ADR-006-phased-rollout-independent.md) | Phased rollout for an independent platform | Accepted |
| [ADR-007](architecture/decision-records/ADR-007-tender-spend-ledger.md) | Tender spend ledger with ACB references | Accepted |
| [ADR-008](architecture/decision-records/ADR-008-anchor-with-opentimestamps.md) | Anchor to Bitcoin through OpenTimestamps | Accepted |
| [ADR-009](architecture/decision-records/ADR-009-payee-confirmation-levels.md) | Show how each payee confirmation was obtained | Accepted |
| [ADR-010](architecture/decision-records/ADR-010-protect-contributor-identities.md) | Protect the identities of contributors | Accepted |
| [ADR-011](architecture/decision-records/ADR-011-java-spring-boot-backend.md) | Build the backend in Java with Spring Boot | Accepted |
| [ADR-012](architecture/decision-records/ADR-012-postgresql-append-only.md) | Store the ledger in PostgreSQL as append-only events | Accepted |
| [ADR-013](architecture/decision-records/ADR-013-nextjs-static-portal.md) | Build the portal in Next.js as static files | Accepted |
| [ADR-014](architecture/decision-records/ADR-014-portable-hosting.md) | Host the prototype in containers on one small server | Accepted |
| [ADR-015](architecture/decision-records/ADR-015-branches-and-environments.md) | Merge work into develop, and release from main | Accepted |

## Domain rules

Each domain has a `rules.md` with Rule IDs, edge cases and acceptance criteria.

| Domain | Prefix | Responsibility |
|--------|--------|----------------|
| [Ledger](domains/ledger/rules.md) | `LED` | The append-only event history that every other domain writes to |
| [Spend ledger](domains/spend/rules.md) | `SPD` | Budget lines, spend entries and ACB references per tender |
| [Sources](domains/sources/rules.md) | `SRC` | Collecting public data, snapshots and provenance |
| [Tenders](domains/tenders/rules.md) | `TND` | One linked record per tender and contract |
| [Evidence](domains/evidence/rules.md) | `EVD` | Community observations and the watchdog programme |
| [Flags](domains/flags/rules.md) | `FLG` | Risk indicators and the right of reply |
| [Disclosure](domains/disclosure/rules.md) | `DSC` | What the public portal shows, and what it never shows |

Retired rule sets (`MIL`, `PAY`) are in the [archive](archive/).

## Changing the docs or code

The change process, writing standards and review requirements are in the [Contributing guide](../CONTRIBUTING.md).
