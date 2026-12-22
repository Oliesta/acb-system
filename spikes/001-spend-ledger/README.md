# SPIKE-001: Spend ledger, ACB references and anchoring

Status: Complete
Date: 2026-12-22
Owner: @Oliesta
Time box: 1 day

A spike is a time-boxed experiment. Its code is **throwaway**: it answers questions and is not the start of the production codebase. The technology choices for the real build belong to work package WP03 in [Volunteer roles and work packages](../../docs/project/roles.md).

## Questions

| # | Question | Rules tested |
|---|----------|--------------|
| S1 | Can the spend ledger rules be enforced by code, using only an append-only event log? | SPD-INV-1, SPD-INV-2, SPD-004, SPD-010, SPD-012, SPD-013, SPD-016 |
| S2 | What should an ACB reference look like so that it is unique, short enough for an invoice, and resistant to typing errors? | SPD-INV-3, SPD-009, SPD-014 |
| S3 | Can each entry be signed by the contractor so that a forged or altered entry is detectable? | SPD-013 |
| S4 | Can events be batched into a Merkle tree so that anyone can prove one entry is in an anchored batch, without the batch revealing anything else? | LED-001, LED-003, PRV-003 |
| S5 | Can payroll be public as totals while each worker can still check their own pay privately? | SPD-017, SPD-018 |
| S6 | Can payees confirm or dispute an entry with a private code? | SPD-015 |
| S7 | Is Merkle batching fast enough for a large project? | LED-002 |

## Scope

In scope: an in-memory ledger in Python, using only the standard library and the `cryptography` package, with tests named after Rule IDs and a demo of the [village stadium example](../../docs/context/example-stadium.md).

Out of scope: a real blockchain (anchoring is simulated with a local file), a web portal, user accounts, persistent storage and production security.

## Pass criteria

- Every rule listed under Questions has at least one passing test.
- Changing any recorded event after anchoring is detected.
- No personal information appears in public events, Merkle leaves or anchors.

## How to run

```sh
cd spikes/001-spend-ledger
python3 -m unittest -v
python3 demo.py
```

## Result

All 7 questions were answered. The answer to S6 was later corrected. 35 tests pass, covering every rule listed above. The demo runs the stadium example end to end, including a disputed entry and detected tampering.

## Answers

| # | Answer |
|---|--------|
| S1 | **Yes.** All ledger rules tested could be enforced on an append-only event log. Corrections are reversing events, and state is rebuilt from events. |
| S2 | **Yes.** Format `ACB-2026-STD01-000123-6`. The last character is a Luhn mod 36 check character. Measured over 2,000 references, it caught 100% of single wrong characters (1,260,000 cases) and 100% of swapped neighbouring characters (24,402 cases). |
| S3 | **Yes.** Each event is signed with an Ed25519 key. Changing an event, or re-signing it with another key, fails verification. |
| S4 | **Yes.** Events are batched into a Merkle tree with a random value per leaf. Anyone holding one event, its random value and a short proof can check it against the anchored root. The anchor reveals nothing about the events. |
| S5 | **Yes, after a fix.** Payroll is public as a total and a worker count, plus a commitment to the individual entries. Each worker can look up their own pay. See finding F2. |
| S6 | **Partly (corrected by [SPIKE-003](../003-confirmation-trust/README.md)).** The code check works and a dispute raises flag F13. But this spike hands the code to the contractor, so it does not prove that the payee confirmed anything. |
| S7 | **Yes.** A Merkle tree of 100,000 events builds in about 0.06 seconds, with a proof of 17 hashes. Anchoring every 24 hours, or within 1 hour of a payment (LED-002), is easily achievable. On-chain cost is one transaction per batch, whatever the batch size. |

## Findings

| ID | Finding | Classification | Action taken |
|----|---------|----------------|--------------|
| F1 | The original stadium budget lines add up to **R10,100,000**, not R10,000,000. The ledger rejected it under SPD-INV-2. | Error in the example | Contingency reduced to R400,000 in the [stadium example](../../docs/context/example-stadium.md) and README. **Maintainer to confirm.** |
| F2 | Sequential payslip references let anyone guess other workers' references and read their pay. | Doc Missing (privacy) | SPD-018 now requires at least 10 random characters. Fixed in the spike, with a test. |
| F3 | The rules did not say whether budgets include VAT, and the first version of the spike mixed both. | Doc Missing | SPD-003 now says line budgets and balances include VAT. |
| F4 | The random value per Merkle leaf must be kept and published, or the event can never be verified again. | Doc Missing | New rule LED-004 in [ADR-002](../../docs/architecture/decision-records/ADR-002-public-chain-anchoring.md). |
| F5 | Overlapping line items (SPD-002) cannot be detected by code. | Doc Missing | SPD-002 now requires a person to review line descriptions when the ledger opens. Suits the quantity surveyor role (R07). |
| F6 | The spike uses one signing key per contractor. Production needs a key per user, key rotation and a plan for lost or stolen keys. | Open | Input to threat T18 and work package WP09. |
| F7 | Payee codes are derived from a server secret. If the secret leaks, anyone can confirm or dispute entries. | Open | Production must keep it in a managed key service (threat T12). |

## Recommendations for the real build (WP03)

- Keep the event-log design. It made append-only history, reversals, signing and anchoring simple.
- Use exact decimal arithmetic for money, never floating point.
- Use a standard signature scheme (Ed25519) and SHA-256. Both are widely supported, so third parties can write their own verifiers.
- Publish the verification method openly, so journalists and auditors can check anchors without trusting the operator.
- Next spike: anchoring to a real public test network, to answer open question Q3 and measure real costs.
