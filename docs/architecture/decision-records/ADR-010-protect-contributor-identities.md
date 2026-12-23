# ADR-010: Protect the identities of contributors
Status: Accepted
Date: 2026-12-23
Owner: @Oliesta

## Context
People who expose tender irregularities in South Africa have been killed, threatened and dismissed. A health official was [murdered in 2021](https://www.ewn.co.za/2025/09/29/timeline-the-murder-of-babita-deokaran-and-the-siu-investigation) after flagging R850 million in suspicious payments. A municipal audit head was [shot dead in June 2025](https://ewn.co.za/2025/10/20/slain-auditors-report-on-r1-8-billion-chemical-toilet-tender-details-revealed) days after submitting a report on a R1.8 billion tender. Police had not officially confirmed the motive in the second case in the reports we read. The project MUST assume that anyone linked to it could be at risk.

Open source helps in one way: the work does not depend on any one person, and anyone can inspect, copy and continue it. It does **not** hide who contributes. Git and GitHub publish usernames, commit names, email addresses and activity times, and copies of them cannot be recalled.

Three weaknesses existed before this decision: volunteers were credited by default, work was assigned to them in public issues, and no rule covered disputes or tips that reveal who sent them.

## Decision
Identities are protected by default. The main protection is not to collect them: what the project does not hold cannot be leaked, stolen or demanded.

A **protected person** is anyone who contributes code, documents, reviews, advice, observations, disputes or information, including volunteers, watchdogs, payees and workers.

## Alternatives
- Rely on open source for anonymity: rejected because public contribution history does the opposite.
- Require full anonymity for everyone: rejected because some roles need a known, accountable person (legal adviser, directors of a legal entity), and some people choose to be public.
- Collect identities and promise confidentiality: rejected because insiders, theft and coercion can all defeat a promise.
- Run our own whistleblower channel now: rejected because an insecure channel is more dangerous than none.

## Consequences
- Easier: a leak, theft or legal demand reveals little. Volunteers can take part at lower risk.
- Harder: conflicts of interest and fake contributors are harder to detect. Reviews rely on the quality of work, not on who did it.
- Harder: the community partner holds watchdog identities and needs its own protection.
- Not solved: a public maintainer remains visible, and nobody can be promised complete anonymity.

## Rules
- PRV-005: The project MUST NOT publish or share anything that identifies a protected person, or links a pseudonym to a person, without that person's written choice.
- PRV-006: Public credit MUST be off by default. Before choosing credit, a person MUST be told that Git history and copies of it cannot be recalled.
- PRV-007: Anyone MUST be able to contribute code and documents under a pseudonym. A legal name MUST NOT be requested unless the role needs it. Roles with access to personal information, keys or moderation need identity checks.
- PRV-008: Where the project must hold an identity, it MUST be stored encrypted, outside GitHub, readable by at most 2 people, and deleted within 30 days after the person leaves, unless the law requires longer.
- PRV-009: Watchdog names and contact details MUST be held only by the community partner. The platform holds a random ID per watchdog. The partner confirms that watchdogs are real, separate people.
- PRV-010: The portal, reference lookup and dispute form MUST NOT record IP addresses or device identifiers together with what was viewed or submitted, and MUST NOT use third-party analytics.
- PRV-011: Location, device details and other metadata MUST be removed from every public photo and file.
- PRV-012: Before someone disputes an entry or submits an observation, they MUST be told in plain language that its content may reveal who they are, for example when only one supplier or worker could know it.
- PRV-013: Disputes by workers MUST be published only as a count per contract, in a weekly update, and only once at least 5 different workers have disputed. They MUST NOT show the payslip reference, amount or pay period. Smaller counts are held back.
- PRV-014: The project MUST NOT invite confidential documents or whistleblower disclosures until a secure channel has passed a security review and a legal review. Until then it refers people to specialist organisations.
- PRV-015: Identity information MUST NOT be given to any public body, supplier, funder or journalist, except where the law compels it after legal advice. The person MUST be warned first where the law allows.
- PRV-016: If an identity may have been exposed, the person MUST be warned within 24 hours of discovery, before any public statement. POPIA breach duties also apply.

All numbers above are proposed and need legal and security review.

## Review Trigger
Any suspected exposure or threat, the Protected Disclosures Bill becoming law, or the start of Phase 2.

## References
- Documentation: [Threat model](../security.md), [Evidence rules](../../domains/evidence/rules.md), [Volunteer roles](../../project/roles.md), [Contributing privately](../../../CONTRIBUTING.md#contributing-privately)
- Law: [draft Protected Disclosures Bill, 2026](https://bowmanslaw.com/insights/south-africa-draft-protected-disclosures-bill-2026-published-for-public-comment/)
- Tests or validation: none yet
