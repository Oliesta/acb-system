#!/bin/sh
# Checks a running system started with docker compose. Run from the repository root.
set -eu

fail() {
  echo "FAILED: $1" >&2
  exit 1
}

page=$(curl -fsS --max-time 10 http://127.0.0.1:8080/) || fail "the portal does not answer"
case "$page" in *"ACB System"*) ;; *) fail "the portal page is wrong" ;; esac

status=$(curl -fsS --max-time 10 "http://127.0.0.1:8080/api/status?check=log-marker") || fail "the backend does not answer"
case "$status" in *'"ledger":"available"'*) ;; *) fail "the ledger is not available: $status" ;; esac

ledger=$(curl -fsS --max-time 10 http://127.0.0.1:8080/api/contracts/STD01/ledger) || fail "the example stadium is missing"
case "$ledger" in *'"budget":"10000000.00"'*) ;; *) fail "the example stadium is wrong: $ledger" ;; esac

for path in contract reference; do
  curl -fsS --max-time 10 -o /dev/null "http://127.0.0.1:8080/$path" || fail "the $path page does not open"
done

reference=$(printf '%s' "$ledger" | grep -o 'ACB-[0-9A-Z-]*' | head -n 1)
found=$(curl -fsS --max-time 10 "http://127.0.0.1:8080/api/references/$reference") || fail "a published reference cannot be looked up (SPD-014)"
case "$found" in *"$reference"*) ;; *) fail "the lookup is wrong: $found" ;; esac

problems=$(docker compose exec -T database psql -U postgres -d acb -At < database/checks/verify_history.sql) || fail "the history check did not run"
[ -z "$problems" ] || fail "ledger history does not match its hashes (LED-010): $problems"

code=$(curl -s --max-time 10 -o /dev/null -w '%{http_code}' http://127.0.0.1:8080/actuator/health)
[ "$code" = 404 ] || fail "internal health page is public (got $code)"

logs=$(docker compose logs portal backend 2>&1)
case "$logs" in *log-marker* | *"$reference"*) fail "a visitor request was logged (STK-011)" ;; esac

for service in portal backend database; do
  user=$(docker compose exec -T "$service" id -u)
  [ "$user" != 0 ] || fail "$service runs as root (STK-016)"
done

echo "All smoke checks passed."
