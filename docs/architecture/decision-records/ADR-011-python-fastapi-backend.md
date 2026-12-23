# ADR-011: Build the backend in Python with FastAPI
Status: Proposed
Date: 2026-12-23
Owner: @Oliesta

## Context
The prototype is due on 26 March 2027, built by volunteers giving about 2 hours a week, with AI-assisted development. Three of the four spikes contain Python logic we can reuse: ledger, Merkle batches, signatures and anchoring. The OpenTimestamps client is also a Python library. The technical lead works in Python.

## Decision
The backend is one Python application using FastAPI, split into modules by domain (`spend`, `sources`, `flags`, `disclosure` and so on). Scheduled jobs, such as anchoring and collecting, run from the same code as separate processes.

- Python 3.14, supported until October 2030.
- SQLAlchemy and Alembic for database access and migrations. Pydantic for input checks.
- pytest for tests, and Ruff for formatting and code checks.
- Exact versions are pinned in a lock file. New releases are adopted at least 2 weeks after they come out.

## Alternatives
- Node.js with TypeScript: one language for front and back, but the spike code and the OpenTimestamps work would need rewriting.
- Django: includes an admin site and accounts, but its editable-record style fits poorly with an append-only ledger.
- Separate services per domain: rejected for now. A small volunteer team should run one application.

## Consequences
- Easier: spike logic carries over, and many volunteers know Python.
- Harder: domain boundaries inside one application need discipline. FastAPI is still below version 1.0, so upgrades can break things.
- Spike code is throwaway. Its ideas and tests are reused, not copied unreviewed.

## Rules
- STK-001: A domain module MUST NOT read or write another domain's tables directly. It calls that domain's functions.
- STK-002: Money MUST use exact decimals, never floating point.

## Review Trigger
A module needs to scale or be deployed on its own, or FastAPI stops being maintained.

## References
- Spikes: [SPIKE-001](../../../spikes/001-spend-ledger/README.md), [SPIKE-002](../../../spikes/002-anchoring/README.md), [SPIKE-003](../../../spikes/003-confirmation-trust/README.md)
- Tests or validation: none yet
