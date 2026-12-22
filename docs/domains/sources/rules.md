# Sources Rules

## Responsibility
Collects procurement data from public sources, keeps snapshots, and records where every fact came from.

## Invariants
- SRC-INV-1: Every fact on the portal traces back to at least one source record.

## Rules
- SRC-001: Data MUST come only from lawful public sources, community observations, or data a party chose to share. See [ADR-005](../../architecture/decision-records/ADR-005-independent-transparency-platform.md).
- SRC-002: Every source record MUST store: source name, source URL or reference, retrieval time, and a hash of the retrieved content.
- SRC-003: A snapshot of every retrieved document MUST be archived, so later removal or change at the source can be proven.
- SRC-004: If a source changes or removes a record already collected, that change MUST be recorded as a new event and shown on the portal.
- SRC-005: Collectors MUST respect each source's terms of use and robots rules, and MUST NOT send more than 1 request per second to any single source. (Proposed limit.)
- SRC-006: Voluntarily shared data MUST be labelled as such, and MUST NOT overwrite data from an independent public source.
- SRC-007: A monetary value MUST be shown exactly as the source published it. It MUST NOT be used in a flag or a total until it agrees with a second source or a person has checked it. (Proposed. See [SPIKE-004](../../../spikes/004-etender-data/README.md).)
- SRC-008: Names, email addresses and phone numbers of individuals MUST be removed before a source record or snapshot is published. The unredacted snapshot is kept with restricted access as proof (SRC-003). (Proposed.)
- SRC-009: A record that cannot be found MUST be described as "not found in" the named source. It MUST NOT be described as not existing, not advertised or not awarded. (Proposed.)
- SRC-010: A failed or incomplete retrieval MUST NOT be recorded as a change or removal at the source. (Proposed.)

## Initial sources (to be confirmed)
| Source | What it provides |
|--------|------------------|
| eTender Publication Portal award list | Tender notices and awards. Recommended for WP08, once National Treasury confirms it may be collected |
| National Treasury open data feed (OCDS) | Tender notices and awards. Cross-check only: award amounts are unreliable, see [SPIKE-004](../../../spikes/004-etender-data/README.md) |
| National Treasury procurement payments data | Payments to suppliers by national and provincial departments. To be assessed |
| Public body websites | Award notices, bid committee results, deviation reports |
| National Treasury budget and municipal finance publications | Budgets and spending reports |
| Auditor-General reports | Irregular expenditure findings |
| CIPC company records (where public) | Company registration date and status |
| Community observations | Site reports, see [Evidence rules](../evidence/rules.md) |
| Contractor spend ledgers | Spend entries recorded by participating contractors, see [Spend ledger rules](../spend/rules.md) |

## Edge Cases
- **Two sources disagree** (for example on award value): both values are shown with their sources. The system MUST NOT silently pick one.
- **Source offline:** collection retries later. Existing data stays, marked with its last retrieval time.
- **Scanned PDF only:** text extracted by OCR MUST be marked as machine-read until checked by a person.
- **Same record from two sources:** linked as one record with two sources.

## Acceptance Criteria
- For any fact on the portal, a user can open its source reference and the archived snapshot, with personal information removed (SRC-008).

## Rule Ownership
| Rule ID | Module | Test |
|---------|--------|------|
| SRC-001 to SRC-010 | Source collectors, Snapshot archive | Planned |

## Owner
@Oliesta
