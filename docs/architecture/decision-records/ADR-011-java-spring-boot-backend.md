# ADR-011: Build the backend in Java with Spring Boot
Status: Accepted
Date: 2026-12-23
Owner: @Oliesta

## Context
The prototype is due on 26 March 2027, built by volunteers giving about 2 hours a week, with AI-assisted development. AI writes code quickly in any language, but a person MUST read and understand every change. The technical lead works in Java daily and reviews everything until more reviewers join.

## Decision
The backend is one Java 25 application using Spring Boot 4.2, built with Maven and split into modules by domain (`spend`, `sources`, `flags`, `disclosure` and so on). Spring Modulith tests the boundaries between modules.

Anchoring is a small, separate Python job, because the OpenTimestamps client is a Python tool. It submits and completes proofs. It has no access to change ledger records.

- Java 25 has long-term support until September 2033.
- Spring Boot 4.2 is supported until December 2027, so an upgrade is needed before then.
- Exact versions are pinned. New releases are adopted at least 2 weeks after they come out, except urgent security fixes.

## Alternatives
- Python with FastAPI: proposed first, because the spikes are in Python. Rejected because the technical lead reviews Java better, and the spike logic is only about 700 lines.
- Node.js with TypeScript: one language for front and back, but weaker support for exact money and less experience in the team.
- Separate services per domain: rejected for now. A small volunteer team should run one application.
- Anchoring in Java: rejected for now. No OpenTimestamps library was found on Maven Central under the name checked (`com.eternitywall:java-opentimestamps`).

## Consequences
- Easier: strict types, exact decimals, tested module boundaries and mature security tools.
- Harder: more code and memory than Python, a second language for anchoring, and the spike logic must be rewritten. The spike tests become the checklist.

## Rules
- STK-001: A domain module MUST NOT read or write another domain's tables, or use its internal classes. An automated test MUST check the class boundaries.
- STK-002: Money MUST use `BigDecimal`, never `float` or `double`.

## Review Trigger
A module needs to scale or be deployed on its own, or fewer than 2 active contributors can review Java.

## References
- Spikes: [SPIKE-001](../../../spikes/001-spend-ledger/README.md), [SPIKE-002](../../../spikes/002-anchoring/README.md), [SPIKE-003](../../../spikes/003-confirmation-trust/README.md)
- Tests or validation: `backend/src/test`
