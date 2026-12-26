# Repository Settings

Owner: @Oliesta.

The GitHub "About" settings for [Oliesta/acb-system](https://github.com/Oliesta/acb-system). This document is the source of truth. Change it here first, then apply the change on GitHub.

## Description

At most 350 characters.

```text
Open-source transparency platform that makes the use of South African public tender funds visible to the public, line by line, while projects run. Spend ledger with ACB references, community flags and Bitcoin anchoring. Never holds or approves funds.
```

## Topics

| Topic | Why |
|-------|-----|
| `anti-corruption` | Core purpose |
| `transparency` | Core purpose |
| `accountability` | Core purpose |
| `public-procurement` | Domain |
| `tenders` | Domain |
| `south-africa` | Focus country |
| `civic-tech` | Community the project belongs to |
| `govtech` | Community the project belongs to |
| `open-government` | Community the project belongs to |
| `open-data` | Published data (DSC-003) |
| `open-contracting` | Open Contracting Data Standard (DSC-003) |
| `digital-public-good` | Licensing and public benefit intent |
| `blockchain` | Anchoring approach (ADR-002) |
| `opentimestamps` | Anchoring method (ADR-008) |
| `merkle-tree` | Batching method (ADR-002) |
| `documentation-first` | How the project works |

## Website

None yet. Set it to the prototype's public address once it exists (Phase 1, milestone M5 in the [Phase 1 delivery plan](phase-1-delivery-plan.md)).

## Branches

For [ADR-015](../architecture/decision-records/ADR-015-branches-and-environments.md). Not applied yet.

| Setting | `develop` | `main` |
|---------|-----------|--------|
| Default branch | Yes | No |
| Pull request required | Yes | Yes |
| Approvals required | 0 now, 1 once there is a second maintainer | 0 now, 1 once there is a second maintainer |
| Checks that must pass | `documentation`, `backend`, `portal`, `system` | The same, and `release-source` |
| Force pushes and deletion | Blocked | Blocked |
| Merge method | Squash. Merge commit when bringing a hotfix back | Merge commit |

Also turn on "Automatically delete head branches". The two protected branches are not affected.

## Features

| Feature | Setting | Why |
|---------|---------|-----|
| Issues | On | Work packages are tracked as issues |
| Projects | On | The Phase 1 project board |
| Wiki | Proposed: off | Docs live in the repository so they are reviewed and versioned (one fact, one place). Awaiting maintainer decision |
| Discussions | Proposed: on | A place for volunteers and the public to ask questions without opening issues. Awaiting maintainer decision |
| Private vulnerability reporting | Proposed: on (currently off) | Lets people report security and identity problems without a public issue. Awaiting maintainer decision |
