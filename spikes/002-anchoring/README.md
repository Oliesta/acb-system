# SPIKE-002: Anchoring to a public blockchain

Status: Complete (anchor confirmed in Bitcoin block 981179)
Date: 2026-12-22
Owner: @Oliesta
Time box: 1 day

Follows [SPIKE-001](../001-spend-ledger/README.md), which anchored batch roots to a simulated chain. This spike anchors to real public networks, to answer open question Q3 in the [Overview](../../docs/context/overview.md#open-questions): which public chain do we anchor to? Code is throwaway.

## Candidates

| Candidate | How anchoring works |
|-----------|---------------------|
| **Bitcoin via OpenTimestamps** | The batch root is sent to free public calendar servers, which combine many roots and write one hash into a Bitcoin transaction. |
| **Base** (Ethereum layer 2) | The operator sends a transaction carrying the 32-byte root. |
| **Polygon PoS** | The operator sends a transaction carrying the 32-byte root. |

## Questions

| # | Question | Rules involved |
|---|----------|----------------|
| A1 | Can a real batch root be anchored from this environment? | LED-002 |
| A2 | What does anchoring cost on each candidate, in Rand, per anchor and per year? | LED-002, ADR-002 Review Trigger |
| A3 | How long until an anchor is final? | LED-002 |
| A4 | Can a member of the public verify an anchor with free tools, without trusting the operator? | LED-003 |
| A5 | What keys must the operator hold, and what happens if they are stolen? | Threat T12 |
| A6 | What happens if the anchoring service or chain disappears? | ADR-002 |

## Scope

In scope: one real anchor through OpenTimestamps, live cost measurements on Base and Polygon using public endpoints, an independent verification script, and a recommendation.

Out of scope: sending real transactions on Base or Polygon. That needs a funded wallet, and test network faucets need a person to complete them. Costs are measured with the networks' own estimation calls instead.

## Assumptions for yearly cost

LED-002 requires an anchor at least every 24 hours and within 1 hour of a Paid spend entry. The worst case per contract is one anchor an hour: **8,760 anchors a year**. Batching all contracts into one anchor removes the per-contract factor.

## Pass criteria

- A real batch root is submitted, and its proof file is saved in this folder.
- Live per-anchor cost is measured for Base and Polygon.
- Verification steps a member of the public can follow are written down.
- A recommendation is recorded as a Proposed ADR.

## Result

A real batch from the stadium example was anchored on 2026-12-22 at 13:10 UTC. Its anchor record was accepted by 4 independent OpenTimestamps calendars. Live costs were measured on Base, Polygon PoS and Bitcoin. 8 offline tests pass, and the independent verifier passes on the real batch and catches an edited amount.

Recommendation: **anchor through OpenTimestamps to Bitcoin.** Recorded as [ADR-008](../../docs/architecture/decision-records/ADR-008-anchor-with-opentimestamps.md) (Proposed).

## Answers

| # | Answer |
|---|--------|
| A1 | **Yes.** `anchor-0001.json` was submitted to 4 calendars. Its proof is `anchor-0001.json.ots`. It was submitted on 22 December 2026 at about 13:10 UTC and is confirmed in Bitcoin block 981179, with a block time of 13:37 UTC the same day. The completed proof is stored in the repository, and `verify.py` confirms it against the block header. |
| A2 | **Cheap on every option.** See the cost table below. |
| A3 | Base and Polygon: seconds to minutes. Bitcoin: about an hour for an own transaction, a few hours through OpenTimestamps calendars. |
| A4 | **Yes.** `verify.py` uses only the published files and a public block explorer. It checks every signature, rebuilds the Merkle root, matches the anchor record to the proof, and matches the proof to the real Bitcoin block header. |
| A5 | OpenTimestamps needs **no keys** and no funds. Base, Polygon and an own Bitcoin transaction all need a funded wallet key, which becomes a theft target (threat T12). |
| A6 | A completed OpenTimestamps proof stays valid as long as Bitcoin exists, even if the calendars and the platform disappear. A pending proof is lost if every calendar disappears first, which is why proofs must be completed and stored quickly (LED-006). |

## Measured costs

Measured 2026-12-22T13:11:14Z with live network fees and prices (R26,159 per ETH, R0.966791 per POL, R807,481 per BTC). Full data: `costs.json`.

| Candidate | Per anchor | Per year, hourly | Per year, daily |
|-----------|-----------:|-----------------:|----------------:|
| Base | R0.0036 | R31.71 | R1.32 |
| Polygon PoS | R0.0060 | R52.67 | R2.19 |
| Bitcoin, own transaction | R0.2471 | R2,164.50 | R90.19 |
| Bitcoin via OpenTimestamps | R0.0000 | R0.00 | R0.00 |

Fees change. Bitcoin fees were unusually low (0.2 satoshi per virtual byte) and have been more than 100 times higher at busy times, which would make an own Bitcoin transaction cost over R200,000 a year at one anchor an hour. OpenTimestamps is unaffected because the calendars combine many submissions into one transaction.

## Findings

| ID | Finding | Action |
|----|---------|--------|
| F1 | Cost does not separate the options. All are under R2,200 a year even at the worst-case anchoring rate. | Decide on security, independence and verifiability instead. |
| F2 | OpenTimestamps removes the anchoring key entirely, which removes the main anchoring risk in threat T12. | Recorded in ADR-008. |
| F3 | OpenTimestamps proofs are pending for hours and depend on third-party calendars until completed. | Rules LED-005 to LED-007 in ADR-008. |
| F4 | LED-002 ("within 1 hour") is only achievable for submission, not Bitcoin confirmation. | ADR-008 clarifies that submission counts as anchoring. |
| F5 | One anchor per contract per hour does not scale well. Combining all contracts' batch roots into one platform-wide root per anchor gives one anchor however many contracts there are. | Input to WP06. |
| F6 | The verifier is about 100 lines and needs only free tools. Publishing it lets journalists and auditors check anchors themselves. | Rule LED-008 in ADR-008. |

## How to run

```sh
cd spikes/002-anchoring
python3 -m venv .venv && .venv/bin/pip install -r requirements.txt
.venv/bin/python -m unittest -v      # offline tests
.venv/bin/python verify.py           # verify the real batch and its proof
.venv/bin/ots upgrade anchor-0001.json.ots   # complete the proof once Bitcoin confirms
.venv/bin/python measure_costs.py    # re-measure live costs (read-only calls)
.venv/bin/python make_batch.py       # build a new batch (overwrites the files)
```
