-- Every event belongs to a contract, and its columns must agree with the hashed text (LED-009).
alter table ledger.event
    add column contract text not null check (contract ~ '^[A-Z0-9]{3,10}$'),
    -- The time is inside the hashed text. A second, unhashed copy could disagree with it.
    drop column recorded_at,
    add constraint event_matches_payload check (
        coalesce(payload::json ->> 'type' = kind, false)
        and coalesce(payload::json ->> 'contract' = contract, false)
    );

create index event_contract_seq on ledger.event (contract, seq);
