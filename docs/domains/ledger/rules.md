# Ledger Rules

## Responsibility
Keeps every change on the platform as an event in one append-only history, linked so that a missing or changed event is visible. Knows nothing about budgets or spending: other modules decide what an event means.

LED-001 to LED-004 are defined in [ADR-002](../../architecture/decision-records/ADR-002-public-chain-anchoring.md), and LED-005 to LED-008 in [ADR-008](../../architecture/decision-records/ADR-008-anchor-with-opentimestamps.md).

## Rules
- LED-009: The exact text of an event MUST be stored and hashed as written. It MUST NOT be reformatted, because any change to the text changes the hash.
- LED-010: Each event MUST store its salt and its chain hash, calculated as described under [Event format](#event-format), so anyone can check history with SHA-256 alone.
- LED-011: Reading a contract's history, checking a new event against it and adding the event MUST happen as one step. Two changes made at the same moment MUST NOT both be accepted if together they break a rule.
- LED-012: An event MUST NOT contain a worker's or volunteer's personal information.

## Event format

The event text is a JSON object in UTF-8:

```json
{"version":1,"type":"ledger-opened","contract":"STD01","recordedAt":"2027-01-04T08:00:00Z","data":{"awardValue":"10000000.00"}}
```

Money is text with 2 decimal places, never a JSON number.

| Value | How it is calculated |
|-------|----------------------|
| Salt | 32 random bytes, new for each event |
| Leaf hash | SHA-256 of the byte `00`, the salt, then the event text. Used for the Merkle tree |
| Chain hash | SHA-256 of the byte `02`, the previous event's chain hash, then this event's leaf hash |

The first event uses 32 zero bytes as the previous chain hash. The byte `01` is reserved for Merkle tree nodes.

The chain shows that history was altered somewhere. It cannot stop a database owner from rewriting every event after that point. Only the Bitcoin anchor reveals that ([ADR-012](../../architecture/decision-records/ADR-012-postgresql-append-only.md)).

## Checking history

`database/checks/verify_history.sql` recalculates every hash inside PostgreSQL, without using the application. It returns one row per broken event, so no rows means the history is intact. See the [runbook](../../operations/runbook.md#ledger-history-looks-changed).

## Rule Ownership
| Rule ID | Where | Test |
|---------|-------|------|
| LED-001 | `database/migrations` | `LedgerStorageTest` |
| LED-009 to LED-011 | `backend`, module `ledger` | `EventLogTest` |
| LED-012 | Every module that writes events | Review |
| LED-002 to LED-008 | Anchoring | Planned (WP06) |

## Owner
@Oliesta
