-- Recalculates every event's hash (LED-010). Read-only. No rows means the history is intact.
-- Written separately from the application on purpose, so one mistake cannot hide in both.
with linked as (
    select seq, contract, salt, payload, prev_hash, hash,
           lag(hash, 1, decode(repeat('00', 32), 'hex')) over (order by seq) as expected_prev
    from ledger.event
)
select seq, contract,
       case when prev_hash <> expected_prev then 'does not follow the event before it'
            else 'content does not match its hash' end as problem
from linked
where prev_hash <> expected_prev
   or hash <> sha256('\x02'::bytea || prev_hash || sha256('\x00'::bytea || salt || convert_to(payload, 'UTF8')))
order by seq;
