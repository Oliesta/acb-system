# ADR-015: Merge work into develop, and release from main
Status: Accepted
Date: 2026-12-26
Owner: @Oliesta

## Context
Volunteers are joining. Until now every change went straight to `main`, with nothing between a contributor's work and what the public would see. The maintainer treats `main` as production.

## Decision
`develop` collects finished work and is the default branch. `main` holds only what has been released, and always matches production. Each long-lived branch belongs to one environment.

| Branch | Environment | Who changes it |
|--------|-------------|----------------|
| `feature/...`, `fix/...`, `docs/...` | Local | Anyone, usually in their own fork |
| `develop` | Staging | Pull requests from the branches above |
| `main` | Production | A release from `develop`, or an urgent `hotfix/...` |

## Alternatives
- One long-lived branch, with releases marked by tags: less merging, and a strong option for experienced teams. Rejected because one mistaken merge would be in the released branch, and new volunteers need an obvious safe place to merge.
- Full Gitflow with release branches: rejected because it adds steps that a small team giving 2 hours a week does not need.
- A branch per environment with different code or settings: rejected. Environments differ by settings only.

## Consequences
- Easier: a clear answer to "where do I merge?", and a chance to test on staging before the public sees a change.
- Harder: `develop` and `main` can drift apart, so releases must be regular and every hotfix must return to `develop`.

## Rules
- STK-017: `main` MUST change only through a pull request from `develop` or a `hotfix/` branch in this repository. An automated check MUST refuse any other source.
- STK-018: `develop` MUST change only through a pull request with passing checks.
- STK-019: Environments MUST run the same code and images. They differ only by settings and secrets. Each environment MUST have its own database and passwords.
- STK-020: Every release MUST have a version tag, for example `v0.1.0`, so it can be rebuilt.
- STK-021: Staging MUST use invented data only. Production data MUST NOT be copied to another environment.

## Review Trigger
Releases happen more than once a week, or `develop` and `main` conflict more than twice in 3 months.

## References
- Documentation: [Contributing guide](../../../CONTRIBUTING.md#branches), [Environments](../../operations/environments/README.md), [Releasing](../../operations/releasing.md)
- Hosting: [ADR-014](ADR-014-portable-hosting.md)
- Tests or validation: `release-source` check in `.github/workflows/checks.yml` (STK-017)
