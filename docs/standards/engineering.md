# Engineering Standard

How code is laid out, written, tested and run. The reasons are in [ADR-011](../architecture/decision-records/ADR-011-java-spring-boot-backend.md) to [ADR-014](../architecture/decision-records/ADR-014-portable-hosting.md).

## Layout

| Folder | Holds |
|--------|-------|
| `backend/` | Java application, one package per domain module |
| `database/` | Account set-up and Flyway migrations, in plain SQL |
| `portal/` | Next.js website, exported as static files |
| `scripts/` | Checks that people and GitHub both run |
| `spikes/` | Finished experiments. Not used by the product |

## Run it

Follow the [local environment guide](../operations/environments/local.md). If something goes wrong, see the [runbook](../operations/runbook.md).

## Check it

| Check | Command | Needs |
|-------|---------|-------|
| Documentation | `python3 scripts/check_docs.py` | Python 3.10 or later |
| Backend | `cd backend && ./mvnw verify` | Java 25 and Docker |
| Portal | `cd portal && npm ci && npm run typecheck && npm run build && npm run check` | Node.js 24 |
| Whole system | `./scripts/smoke_test.sh`, with the system running | Docker |

GitHub runs all of these on every pull request, and every push to `develop` or `main`. A separate scan checks our images for known vulnerabilities every week, and when dependencies change.

## Coding

- Give each domain its own package under `io.github.oliesta.acb`. Other modules may use only its top-level public types (STK-001).
- Split a larger module, such as `spend`, into `api` (web), `application` (use cases), `domain` (rules, no Spring or SQL) and `infrastructure`. Keep a small module, such as `ledger`, flat.
- Change a contract only through `EventLog.write`, which reads, checks and adds in one step (LED-011).
- Do not add an endpoint that writes to the ledger until entries can be signed (SPD-013, SPD-021).
- Keep classes and methods package-private unless another module needs them.
- Use `BigDecimal` for money in Java and `numeric(14, 2)` in PostgreSQL (STK-002, STK-004).
- Use constructor injection and records for data. Write SQL by hand with `JdbcClient`.
- Never put a visitor's address, a payee or a password in a log line or an error message.
- Comment on why, not what. Name the Rule ID where code enforces one.

## Database changes

- Add a new file, `V<number>__<what_it_does>.sql`. Never edit one that has been pushed (STK-015).
- Grant the application account only what it needs. It never gets update, delete or truncate on ledger events (STK-003).

## Testing

- Every rule has at least one test, with the Rule ID in its name, for example `stk003ApplicationAccountCannotChangeHistory`.
- Write the test from the rule, not from the code.
- Use a real PostgreSQL, never an in-memory replacement.
- Tests share one append-only database, so nothing can be cleaned up. Give each test its own contract code.
- Use invented data only.

## Dependencies

- Pin exact versions. Pin container images and GitHub Actions to their digest or commit as well.
- Wait 2 weeks before adopting a new release, unless it fixes a security problem.
- Say in the pull request why a new dependency is needed.
