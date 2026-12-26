# Runbook

What to do when something fails. It covers the [local environment](environments/local.md), the only one that is running. See [Environments](environments/README.md). Entries for a hosted server MUST be added before the first public demo.

Commands are read-only unless marked **CHANGE**. Run them from the repository root.

## First look

```bash
docker compose ps --all                 # what is running, and is it healthy?
docker compose logs --tail 50           # what went wrong?
curl http://127.0.0.1:8080/api/status   # can the backend read the ledger?
```

A healthy system shows `database`, `backend` and `portal` as healthy, and `migrate` as `Exited (0)`. The `migrate` step is meant to stop.

## Quick fixes

| Message | Cause | Fix |
|---------|-------|-----|
| `failed to connect to the docker API` or `Could not find a valid Docker environment` | Docker is not running. The backend tests need it too | Start Docker, then try again |
| `required variable ACB_... is missing a value` | No `.env`, or an empty value | Follow [First-time setup](environments/local.md#first-time-setup) |
| `failed to bind host port` or `Port 8080 was already in use` | Something else uses the port, often Option 1 and Option 2 running together | Stop the other one. For the database, set `ACB_DEV_DB_PORT` |
| `release version 25 not supported` | Maven is using an older Java | Install JDK 25 and point `JAVA_HOME` to it. Check with `./mvnw --version` |

## Database password refused

Component: `database`, `migrate`, `backend`. Environments: local.

### Symptom

`FATAL: password authentication failed for user "acb_owner"` or `"acb_app"`. The portal says the ledger cannot be reached.

### Likely causes

- `.env` changed after the database was created. The database keeps its first passwords.
- The backend was started without loading `.env` first.

### Diagnose (read-only)

```bash
docker compose logs migrate backend | grep FATAL
docker volume inspect acb_database --format '{{.CreatedAt}}'   # older than your .env change?
```

### Fix

Put the old passwords back in `.env`. If they are gone and you do not need the data, start again:

```bash
docker compose down --volumes   # CHANGE: permanently deletes your local database
```

### Prevention

Create `.env` once and leave it.

## Migration refused

Component: `migrate`. Environments: local.

### Symptom

`Migrations have failed validation` and `Migration checksum mismatch`. The backend does not start.

### Likely causes

- A migration that already ran was edited. Flyway refuses this on purpose (STK-015).
- You switched to a branch with different migrations.

### Diagnose (read-only)

```bash
docker compose logs migrate
git log --oneline -- database/migrations
git status --short database/migrations
```

### Fix

- **The migration was already pushed:** undo your edit and add a new migration.
- **It exists only on your computer:** delete the local database as above and start again.

Never use `flyway repair` to hide a mismatch.

## Portal says the ledger cannot be reached

Component: `portal`, `backend`. Environments: local.

### Symptom

The page opens but shows "The ledger cannot be reached right now."

### Likely causes

- The backend is stopped, still starting, or cannot reach the database.

### Diagnose (read-only)

```bash
curl http://127.0.0.1:8080/api/status        # nothing: stopped. Status 500: database problem
curl http://127.0.0.1:8080/actuator/health   # Option 2 only. DOWN means the database is unreachable
docker compose ps --all
docker compose logs --tail 50 backend        # Option 1 only
```

### Fix

Start whichever part is missing, in the order database, migrate, backend, portal.

## Ledger history looks changed

Component: `database`. Environments: all.

### Symptom

An event is missing, or its content differs from an earlier copy.

### What to do

1. Do not fix, delete or restart anything.
2. Recalculate every hash. This is read-only. No rows means the history is intact:

   ```bash
   docker compose exec -T database psql -U postgres -d acb < database/checks/verify_history.sql
   ```

3. On your own computer with invented data, check whether you switched off the triggers while testing.
4. Anywhere else, treat it as a security incident and report it privately, as described in the [security policy](../../SECURITY.md).

This check cannot detect someone who rewrote the whole history from one point onwards. The command for checking Bitcoin anchors will be added with anchoring (WP06).

## Adding an entry

When a problem takes more than 15 minutes to solve, add it here: symptom, causes, read-only checks, fix and prevention. Leave out passwords, addresses and personal details.
