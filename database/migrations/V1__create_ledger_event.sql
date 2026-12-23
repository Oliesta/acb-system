-- The append-only event log (LED-001, ADR-012).
create schema ledger;

create table ledger.event (
    seq         bigint generated always as identity primary key,
    kind        text        not null check (kind <> ''),
    -- The exact text that is hashed. Kept as text because jsonb would reorder it.
    payload     text        not null check (payload is json object),
    -- Random value for the Merkle leaf (LED-004).
    salt        bytea       not null check (octet_length(salt) = 32),
    -- Unique, so two events can never follow the same one.
    prev_hash   bytea       not null unique check (octet_length(prev_hash) = 32),
    hash        bytea       not null unique check (octet_length(hash) = 32),
    recorded_at timestamptz not null default now()
);

-- First barrier: the application account can only read and add (STK-003).
grant usage on schema ledger to acb_app;
grant select, insert on ledger.event to acb_app;

-- Second barrier: changes are refused for every account while these triggers are on.
create function ledger.refuse_change() returns trigger
    language plpgsql as
$$
begin
    raise exception 'ledger events are append-only (LED-001)';
end
$$;

create trigger event_no_change
    before update or delete on ledger.event
    for each row execute function ledger.refuse_change();

create trigger event_no_truncate
    before truncate on ledger.event
    for each statement execute function ledger.refuse_change();
