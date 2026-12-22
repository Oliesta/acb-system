# ADR-008: Anchor to Bitcoin through OpenTimestamps
Status: Accepted
Date: 2026-12-22
Owner: @Oliesta

## Context
[ADR-002](ADR-002-public-chain-anchoring.md) decided to anchor batch hashes to a public chain but left the chain open (open question Q3). [SPIKE-002](../../../spikes/002-anchoring/README.md) compared four options with live measurements on 2026-12-22:

| Option | Cost per anchor | Per year at 1 anchor an hour | Operator keys | Time to final |
|--------|----------------:|-----------------------------:|---------------|---------------|
| Bitcoin through OpenTimestamps | Free | Free | None | Hours (next Bitcoin block from the calendars) |
| Base | R0.0036 | R31.71 | Funded wallet key | Seconds to minutes |
| Polygon PoS | R0.0060 | R52.67 | Funded wallet key | Seconds to minutes |
| Bitcoin, own transaction | R0.25 | R2,164.50 | Funded wallet key | About 1 hour |

All options are cheap, so cost does not decide. What matters for an independent platform is how hard it is to attack, how long proofs last, and how easily the public can check them.

## Decision
Anchor each batch by submitting the SHA-256 of its anchor record to public OpenTimestamps calendars, which commit it to Bitcoin. Store and publish the completed proof next to the anchor record, together with open-source verification steps.

## Alternatives
- Base or Polygon: not chosen now. Faster to finalise, but the operator must hold a funded wallet key, which is a target for theft (threat T12) and an ongoing cost to manage. Either MAY be added later as a second, faster anchor if partners need finality in minutes.
- Bitcoin, own transaction: rejected because it needs a wallet key and costs far more, with the same finality as OpenTimestamps.
- Permissioned chain: already rejected in ADR-002.

## Consequences
- Easier: no anchoring key to protect or fund, no running costs, and proofs anchored in the most widely replicated public chain. Anyone can verify with free, open-source tools and any Bitcoin block explorer.
- Harder: a proof is only final once Bitcoin confirms it, usually within a few hours. Until then it is pending at the calendars, which are run by third parties. If all calendars disappear before a proof is completed, that proof is lost, so proofs must be completed quickly and stored by the platform.

## Rules
- LED-005: Each anchor MUST be submitted to at least 2 independent calendars.
- LED-006: A proof MUST be completed (upgraded) within 48 hours of submission, and the completed proof MUST be stored and published with its anchor record.
- LED-007: A proof not confirmed in Bitcoin within 24 hours MUST raise an operations alert, and the anchor MUST be resubmitted.
- LED-008: The verification steps and verifier code MUST be published, so anyone can check an anchor without the platform's help.
- For LED-002, a batch counts as anchored when it is submitted. Confirmation follows under LED-006.

## Review Trigger
OpenTimestamps calendars become unreliable (LED-007 alerts more than once a month), or a pilot partner needs anchors final within minutes.

## References
- Documentation: [ADR-002](ADR-002-public-chain-anchoring.md), [Architecture](../architecture.md), [Threat model](../security.md)
- Spike and measurements: [SPIKE-002](../../../spikes/002-anchoring/README.md)
- Tests or validation: `spikes/002-anchoring/test_anchoring.py`, `spikes/002-anchoring/verify.py`
