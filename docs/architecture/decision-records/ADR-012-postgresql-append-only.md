# ADR-012: Store the ledger in PostgreSQL as append-only events
Status: Accepted
Date: 2026-12-23
Owner: @Oliesta

## Context
[ADR-002](ADR-002-public-chain-anchoring.md) needs an append-only off-chain database. The ledger needs exact money values, reliable transactions and the ability to rebuild every balance from its history.

## Decision
Use PostgreSQL 18, supported until November 2030. Ledger events are the source of truth. Balances and portal pages are built from them and can be rebuilt at any time.

- Flyway runs the database changes from plain SQL files, using a separate owner account. It refuses to start if an applied file has been edited.
- The application's database account can only read and add ledger events.
- A trigger refuses changes, deletes and truncation as a second barrier.
- Each event stores the hash of the one before it, so a missing or changed event is visible.
- Personal information is kept in a separate, encrypted store and referenced by a random ID ([ADR-003](ADR-003-personal-information-off-chain.md)).

## Alternatives
- SQLite: simplest, but has no separate database accounts, so the application could rewrite history.
- A specialised ledger database: fewer people know them, and anchoring already gives independent proof.
- Liquibase instead of Flyway: more features, but plain SQL is easier for volunteers to review.
- MySQL: workable, but offers no advantage here.

## Consequences
- Easier: well known, open source, exact decimals, and the same database suits later phases.
- Harder: whoever owns the database can still switch the protection off. Only the hash chain and the Bitcoin anchor reveal that, so anchoring is not optional.

## Rules
- STK-003: The application account MUST NOT have permission to update, delete or truncate ledger events. An automated test MUST prove this.
- STK-004: Money columns MUST use `numeric` with 2 decimal places.
- STK-005: Balances MUST be rebuildable from events alone. An automated test MUST compare the rebuilt and stored balances.
- STK-006: Backups MUST be encrypted, taken daily, and restored in a test at least once before M4.
- STK-015: The application MUST NOT connect with the owner account. An applied migration MUST NOT be edited. A correction is a new migration.

## Review Trigger
Rebuilding balances takes longer than 10 minutes, or the ledger outgrows one server.

## References
- Documentation: [Architecture](../architecture.md#where-data-lives), [Engineering standard](../../standards/engineering.md)
- Tests: `backend/src/test/java/io/github/oliesta/acb/LedgerStorageTest.java`
- Validation: checked on PostgreSQL 16 on 23 December 2026. The application account was refused update, delete, truncate and drop. The owner account could switch the trigger off and change a record.
