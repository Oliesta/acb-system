#!/bin/sh
# Runs once, when the database is first created.
# acb_owner changes the structure, through Flyway only. acb_app is used by the application (STK-015).
set -eu
psql -v ON_ERROR_STOP=1 -v owner_password="$ACB_OWNER_PASSWORD" -v app_password="$ACB_APP_PASSWORD" \
  --username "$POSTGRES_USER" --dbname postgres <<'SQL'
create role acb_owner login password :'owner_password';
create role acb_app login password :'app_password';
create database acb owner acb_owner;
revoke all on database acb from public;
grant connect on database acb to acb_app;
SQL
