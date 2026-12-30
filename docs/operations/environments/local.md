# Local Environment Guide

## Purpose

Run and develop the ACB System on your own computer, with invented data only. Nothing here is reachable from another computer.

## What you need

| Tool | Version | Needed for |
|------|---------|------------|
| Git | Any recent version | Everything |
| Docker with Compose | Compose 2.24 or later | Everything |
| Java (JDK) | 25 | Changing the backend |
| Node.js | 24 | Changing the portal |
| Python | 3.10 or later | The documentation check |

Maven is not needed, because `./mvnw` downloads it. On Windows, use WSL 2 and run every command inside it.

If you contribute under a pseudonym, set your Git name and email **before your first commit**. See [Contributing privately](../../../CONTRIBUTING.md#contributing-privately).

## First-time setup

Run every command in this guide from the repository root, unless it says otherwise.

```bash
git clone https://github.com/Oliesta/acb-system.git
cd acb-system
git switch develop
```

Work happens on `develop`, not `main`. See [Branches](../../../CONTRIBUTING.md#branches).

Create `.env` with 3 random passwords. Do this once: the database keeps the first passwords it is given.

```bash
[ -e .env ] || for name in SUPERUSER OWNER APP; do
  echo "ACB_${name}_PASSWORD=$(openssl rand -hex 24)"
done > .env
```

## Option 1: run everything in Docker

Use this to see the system working, or to check a finished change.

```bash
docker compose up --build --detach --wait
./scripts/smoke_test.sh
```

This has been run on Linux and macOS. The first run downloads images and takes several minutes. Open http://127.0.0.1:8080. You should see "The ledger is available" and the example stadium.

## Option 2: develop with fast feedback

Only the database runs in Docker. The backend and portal run on your computer. Stop Option 1 first with `docker compose down`, because both use port 8080.

**1. Start the database and apply migrations**

```bash
docker compose -f compose.yaml -f compose.dev.yaml up --detach --wait database
docker compose -f compose.yaml -f compose.dev.yaml run --rm migrate
```

**2. Start the backend**, in a second terminal

```bash
set -a; . ./.env; set +a
cd backend
SPRING_PROFILES_ACTIVE=demo SERVER_ADDRESS=127.0.0.1 ACB_DB_PASSWORD="$ACB_APP_PASSWORD" ./mvnw spring-boot:run
```

The `demo` profile loads the invented [village stadium](../../context/example-stadium.md). `SERVER_ADDRESS` keeps the backend closed to other computers on your network. Check it with `curl http://127.0.0.1:8080/api/status`. Restart it after a Java change.

**3. Start the portal**, in a third terminal

```bash
cd portal
npm ci
npm run dev
```

Open http://127.0.0.1:3000. Changes appear as you save. Calls to `/api` go to the backend from step 2.

Stop the backend and portal with Ctrl+C, and the database with `docker compose down`.

## Common tasks

**Look inside the database**

```bash
docker compose exec database psql -U postgres -d acb
```

Try `\d ledger.event` to see the event table, and `\q` to leave.

**Add a migration.** Create the next numbered file in `database/migrations/`, following [Database changes](../../standards/engineering.md#database-changes). Then run the `migrate` command from Option 2, step 1. The backend tests apply it to a fresh database as well.

**Run one backend test class**

```bash
cd backend
./mvnw test -Dtest=LedgerStorageTest
```

Tests start their own temporary database, so they never touch your local data.

**Run every check before you push.** See [Check it](../../standards/engineering.md#check-it).

**Start again with an empty database.** CHANGE: this permanently deletes your local database.

```bash
docker compose down --volumes
```

## Resources

| Type | Name | Address |
|------|------|---------|
| Portal, in Docker | `portal` | http://127.0.0.1:8080 |
| Portal, development | `npm run dev` | http://127.0.0.1:3000 |
| Backend, development | `spring-boot:run` | http://127.0.0.1:8080 |
| Database, Option 2 only | `database` | `127.0.0.1:5432`, database `acb` |
| Database storage | Docker volume `acb_database` | |

To use another database port, set `ACB_DEV_DB_PORT` in `.env`, then start the backend with `ACB_DB_URL=jdbc:postgresql://localhost:<port>/acb`.

## Secrets

All of them live in `.env`, which Git ignores. Never commit it or paste it into an issue or an AI tool.

| Name | Used by |
|------|---------|
| `ACB_SUPERUSER_PASSWORD` | Database set-up only |
| `ACB_OWNER_PASSWORD` | The `migrate` service (STK-015) |
| `ACB_APP_PASSWORD` | The backend, as `ACB_DB_PASSWORD` |

## Safe and unsafe

- **Safe:** everything above except deleting the volume. Your copy is yours to break.
- **Never:** load real names, ID numbers, bank details or invoices. Use invented data (STK-012).
- **Never:** change the `127.0.0.1` addresses to open the system to your network.

## Links

- [Runbook](../runbook.md)
- [Engineering standard](../../standards/engineering.md)
- [ADR-014: hosting](../../architecture/decision-records/ADR-014-portable-hosting.md)
