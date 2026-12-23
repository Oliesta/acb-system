# ADR-014: Host the prototype in containers on one small server
Status: Accepted
Date: 2026-12-23
Owner: @Oliesta

## Context
The prototype uses invented data and expects few visitors. The project has no money yet, must be easy to move or mirror, and must not depend on a company or public body that it may one day report on. Hosting accounts and domain names need a real person or company for billing.

## Decision
Run every part as a Docker container, started with Docker Compose, on one small virtual server, described entirely by files in the repository, so it can be rebuilt with any provider. Use Hetzner Cloud in Germany or Finland for the prototype.

Late-2026 [price listings](https://www.eucloudcost.com/providers/hetzner/) put its smallest server at about 5.49 euros a month before VAT and an IPv4 address. Confirm the price and availability before ordering.

## Alternatives
- Kubernetes: the technical lead knows it well, but one server and few visitors gain little, and it adds memory use, security work and a barrier for volunteers. The containers are built so it can be added later.
- AWS Cape Town: closest to users, but costs more for this size. Not needed for a prototype of this size.
- Free hosting tiers: useful for a demo, but they often sleep, limit databases or log visitors.
- A South African hosting company: best speed and local law. Reconsider for the pilot after legal advice.

## Consequences
- Easier: low cost, simple to understand, and quick to rebuild elsewhere.
- Harder: slower from South Africa, and one server means some downtime. Both are acceptable for a prototype.
- The provider still sees visitor IP addresses. We control only our own logs, and MUST say so on the privacy page.
- The hosting account holder's details are private to the provider, but can be demanded by a court. The account SHOULD belong to the legal entity once it exists.

## Rules
- STK-010: The whole environment MUST be rebuildable from the repository plus a backup, in under 2 hours.
- STK-011: The web server MUST NOT log visitor IP addresses together with pages or references (PRV-010).
- STK-012: No real personal information MAY be stored on the prototype server.
- STK-013: The domain name MUST be registered with private contact details, checked in a public lookup before the site is announced.
- STK-014: Keys, passwords and account details MUST NOT be stored in the repository.
- STK-016: Containers MUST run without root access, take settings from the environment, report their health and shut down cleanly. Images MUST be pinned to exact versions.

## Review Trigger
Before the Phase 2 pilot, which needs legal advice on storing personal information outside South Africa. Reconsider Kubernetes when more than one server is needed, downtime is not acceptable, or other organisations want to run their own copy.

## References
- Documentation: [Threat model](../security.md)
- Tests: `scripts/smoke_test.sh` (STK-011, STK-016)
