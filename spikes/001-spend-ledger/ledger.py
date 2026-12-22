"""Spend ledger prototype (SPIKE-001, throwaway code).

Everything that changes state is an event in an append-only log. Each event
is signed by the contractor's key. Public events never contain personal
information. Worker pay is kept in a private store and only a salted
commitment to it appears in public.
"""

import hashlib
import hmac
import json
import secrets
from decimal import Decimal

from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey, Ed25519PublicKey
from cryptography.exceptions import InvalidSignature

import merkle

REF_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
REALLOCATION_FLAG_SHARE = Decimal("0.10")  # SPD-004, proposed threshold


class LedgerError(Exception):
    """A rule in the spend ledger rules was broken."""


def canonical(obj) -> bytes:
    return json.dumps(obj, sort_keys=True, separators=(",", ":"), default=str).encode()


def rand(amount) -> Decimal:
    value = Decimal(str(amount))
    if value != value.quantize(Decimal("0.01")):
        raise LedgerError("amounts must be in whole cents")
    return value


# ACB references (question S2)

def _check_char(body: str) -> str:
    """Luhn mod 36 check character. Catches every single wrong character and
    most swaps of two neighbouring characters."""
    n = len(REF_ALPHABET)
    factor, total = 2, 0
    for ch in reversed(body):
        addend = factor * REF_ALPHABET.index(ch)
        factor = 1 if factor == 2 else 2
        total += addend // n + addend % n
    return REF_ALPHABET[(n - total % n) % n]


def make_reference(year: int, contract: str, seq: int) -> str:
    body = f"{year}{contract}{seq:06d}"
    return f"ACB-{year}-{contract}-{seq:06d}-{_check_char(body)}"


def make_private_reference(year: int, contract: str) -> str:
    """Unguessable reference for payslips. Sequential numbers would let anyone
    enumerate every worker's pay (SPIKE-001 finding F2)."""
    token = "".join(secrets.choice(REF_ALPHABET) for _ in range(10))
    body = f"{year}{contract}{token}"
    return f"ACB-{year}-{contract}-{token}-{_check_char(body)}"


def reference_is_well_formed(ref: str) -> bool:
    parts = ref.strip().upper().split("-")
    if len(parts) != 5 or parts[0] != "ACB" or len(parts[4]) != 1:
        return False
    body = "".join(parts[1:4])
    if any(ch not in REF_ALPHABET for ch in body):
        return False
    return _check_char(body) == parts[4]


class Ledger:
    def __init__(self, contract: str, year: int, contractor_key: Ed25519PrivateKey, secret: bytes):
        if not contract.isalnum() or contract.upper() != contract:
            raise LedgerError("contract code must be upper-case letters and digits")
        self.contract = contract
        self.year = year
        self._key = contractor_key
        self.public_key = contractor_key.public_key()
        self._secret = secret

        self.events = []          # public, append-only
        self._salts = []          # one per event, kept off-chain
        self._anchored_upto = 0   # number of events already anchored
        self._batches = []        # (first_seq, levels) per anchored batch

        self.budget = Decimal(0)
        self.lines = {}           # name -> {"original", "budget", "used"}
        self.entries = {}         # ref -> public view of a spend entry
        self.funds_in = Decimal(0)
        self._ref_seq = 0

        self._worker_pay = {}     # private: worker ref -> {"worker_id", "period", "amount"}

    # Event log

    def _append(self, kind: str, data: dict) -> dict:
        event = {"seq": len(self.events), "contract": self.contract, "type": kind, "data": data}
        signature = self._key.sign(canonical(event)).hex()
        record = {"event": event, "signature": signature}
        self.events.append(record)
        self._salts.append(merkle.new_salt())
        return record

    def _next_reference(self) -> str:
        self._ref_seq += 1
        return make_reference(self.year, self.contract, self._ref_seq)

    def _payee_code(self, ref: str) -> str:
        return hmac.new(self._secret, ref.encode(), hashlib.sha256).hexdigest()[:8].upper()

    # Budget (SPD-001 to SPD-005)

    def open(self, award, lines):
        if self.lines:
            raise LedgerError("ledger is already open")
        award = rand(award)
        total = Decimal(0)
        for name, amount, covers in lines:
            amount = rand(amount)
            if amount < 0:
                raise LedgerError("line budgets cannot be negative")
            if name in self.lines:
                raise LedgerError(f"duplicate line item: {name}")
            self.lines[name] = {"original": amount, "budget": amount, "used": Decimal(0), "covers": covers}
            total += amount
        if total != award:
            raise LedgerError(f"line items total {total}, award is {award} (SPD-INV-2)")
        self.budget = award
        self._append("ledger_opened", {"award": award, "lines": [
            {"name": n, "budget": a, "covers": c} for n, a, c in lines]})

    def add_variation(self, line: str, amount, reason: str):
        amount = rand(amount)
        self._line(line)["budget"] += amount
        self.budget += amount
        self._append("variation", {"line": line, "amount": amount, "reason": reason})

    def reallocate(self, from_line: str, to_line: str, amount, reason: str) -> bool:
        amount = rand(amount)
        if not reason.strip():
            raise LedgerError("a reallocation needs a reason (SPD-004)")
        src, dst = self._line(from_line), self._line(to_line)
        if src["budget"] - src["used"] < amount:
            raise LedgerError("not enough unused budget on the source line")
        src["budget"] -= amount
        dst["budget"] += amount
        flagged = amount > REALLOCATION_FLAG_SHARE * min(src["original"], dst["original"])
        self._append("reallocation", {"from": from_line, "to": to_line, "amount": amount,
                                      "reason": reason, "flag_F12": flagged})
        return flagged

    def _line(self, name: str) -> dict:
        if name not in self.lines:
            raise LedgerError(f"unknown line item: {name}")
        return self.lines[name]

    # Funds in (SPD-006)

    def record_funds_in(self, amount, date: str, source: str):
        amount = rand(amount)
        self.funds_in += amount
        self._append("funds_in", {"amount": amount, "date": date, "source": source})

    # Spend entries (SPD-007 to SPD-013)

    def record_spend(self, line, amount, vat, payee_name, payee_reg, description, date,
                     quantity=None, unit_price=None, contingency_reason=None):
        amount, vat = rand(amount), rand(vat)
        target = self._line(line)
        if not payee_reg:
            raise LedgerError("payee must be identified by registration number (SPD-008)")
        if quantity is not None and unit_price is not None:
            if rand(unit_price) * Decimal(str(quantity)) != amount:
                raise LedgerError("quantity times unit price does not equal amount")
        if line.lower().startswith("contingency") and not contingency_reason:
            raise LedgerError("contingency drawdowns must say what they paid for (SPD-005)")
        gross = amount + vat  # budgets are VAT-inclusive (SPIKE-001 finding F3)
        if target["used"] + gross > target["budget"]:
            raise LedgerError(f"spend would take line '{line}' below zero (SPD-012)")
        ref = self._next_reference()
        target["used"] += gross
        entry = {"ref": ref, "line": line, "amount": amount, "vat": vat, "payee": payee_name,
                 "payee_reg": payee_reg, "description": description, "date": date,
                 "quantity": quantity, "unit_price": unit_price, "stage": "Committed",
                 "payee_response": None, "contingency_reason": contingency_reason}
        self.entries[ref] = entry
        self._append("spend_committed", {k: v for k, v in entry.items() if k not in ("stage", "payee_response")})
        return ref, self._payee_code(ref)

    def mark_paid(self, ref: str, proof_of_payment_hash: str, date: str):
        entry = self._entry(ref)
        if entry["stage"] != "Committed":
            raise LedgerError(f"only Committed entries can be paid, {ref} is {entry['stage']}")
        entry["stage"] = "Paid"
        entry["proof_hash"] = proof_of_payment_hash
        self._append("spend_paid", {"ref": ref, "proof_of_payment_hash": proof_of_payment_hash, "date": date})

    def reverse(self, ref: str, reason: str):
        entry = self._entry(ref)
        if entry["stage"] == "Reversed":
            raise LedgerError("entry is already reversed")
        if not reason.strip():
            raise LedgerError("a reversal needs a reason (SPD-013)")
        self.lines[entry["line"]]["used"] -= entry["amount"] + entry["vat"]
        was_paid = entry["stage"] == "Paid"
        entry["stage"] = "Reversed"
        self._append("spend_reversed", {"ref": ref, "reason": reason, "was_paid": was_paid})

    def _entry(self, ref: str) -> dict:
        ref = ref.strip().upper()
        if not reference_is_well_formed(ref):
            raise LedgerError("not a valid ACB reference (check character failed)")
        if ref not in self.entries:
            raise LedgerError("unknown ACB reference")
        return self.entries[ref]

    # Checking entries (SPD-014 to SPD-016)

    def lookup(self, ref: str) -> dict:
        e = self._entry(ref)
        return {k: e[k] for k in ("ref", "line", "amount", "vat", "payee", "date", "stage", "payee_response")}

    def payee_respond(self, ref: str, code: str, agrees: bool, note: str = ""):
        entry = self._entry(ref)
        if not hmac.compare_digest(code.strip().upper(), self._payee_code(entry["ref"])):
            raise LedgerError("payee code does not match this reference")
        entry["payee_response"] = "Confirmed" if agrees else "Disputed"
        self._append("payee_response", {"ref": entry["ref"], "response": entry["payee_response"],
                                        "note": note, "flag_F13": not agrees})

    def unaccounted_balance(self) -> Decimal:
        paid = sum((e["amount"] + e["vat"] for e in self.entries.values() if e["stage"] == "Paid"), Decimal(0))
        return self.funds_in - paid

    # Payroll (SPD-017, SPD-018)

    def record_payroll(self, line: str, period: str, date: str, workers):
        """workers: list of (internal_worker_id, amount). Returns {worker_id: private ref}."""
        target = self._line(line)
        if len({w for w, _ in workers}) != len(workers):
            raise LedgerError("a worker appears twice in one payroll run")
        total = sum((rand(a) for _, a in workers), Decimal(0))
        if target["used"] + total > target["budget"]:
            raise LedgerError(f"payroll would take line '{line}' below zero (SPD-012)")
        refs, leaves = {}, []
        for worker_id, amount in workers:
            ref = make_private_reference(self.year, self.contract)
            refs[worker_id] = ref
            salt = merkle.new_salt()
            self._worker_pay[ref] = {"worker_id": worker_id, "period": period, "amount": rand(amount), "salt": salt}
            leaves.append(merkle.leaf_hash(salt, canonical({"ref": ref, "period": period, "amount": rand(amount)})))
        commitment = merkle.root(leaves).hex()
        target["used"] += total
        run_ref = self._next_reference()
        self.entries[run_ref] = {"ref": run_ref, "line": line, "amount": total, "vat": Decimal(0), "payee": "Payroll",
                                 "payee_reg": "PAYROLL", "description": f"Wages for {period}", "date": date,
                                 "stage": "Paid", "payee_response": None, "workers": len(workers)}
        self._append("payroll", {"ref": run_ref, "line": line, "period": period, "date": date,
                                 "total": total, "workers": len(workers), "commitment": commitment})
        return refs

    def worker_lookup(self, worker_ref: str) -> dict:
        ref = worker_ref.strip().upper()
        if not reference_is_well_formed(ref) or ref not in self._worker_pay:
            raise LedgerError("unknown payslip reference")
        w = self._worker_pay[ref]
        return {"ref": ref, "period": w["period"], "amount": w["amount"]}

    # Anchoring (LED-001 to LED-003)

    def anchor(self, chain: merkle.SimulatedChain, time: str):
        first = self._anchored_upto
        batch = self.events[first:]
        if not batch:
            return None
        leaves = [merkle.leaf_hash(self._salts[r["event"]["seq"]], canonical(r)) for r in batch]
        levels = merkle.build_levels(leaves)
        self._batches.append((first, levels))
        self._anchored_upto = len(self.events)
        return chain.write({"batch": len(self._batches) - 1, "contract": self.contract,
                            "first_seq": first, "last_seq": len(self.events) - 1,
                            "root": levels[-1][0].hex(), "time": time})

    def inclusion_bundle(self, seq: int) -> dict:
        """Everything a member of the public needs to check one event."""
        for batch_no, (first, levels) in enumerate(self._batches):
            if first <= seq < first + len(levels[0]):
                return {"record": self.events[seq], "salt": self._salts[seq].hex(), "batch": batch_no,
                        "path": merkle.proof(levels, seq - first)}
        raise LedgerError("event is not anchored yet")


def verify_bundle(bundle: dict, chain: merkle.SimulatedChain, public_key: Ed25519PublicKey) -> bool:
    """Independent check, using only public data: signature plus Merkle inclusion."""
    record = bundle["record"]
    try:
        public_key.verify(bytes.fromhex(record["signature"]), canonical(record["event"]))
    except InvalidSignature:
        return False
    leaf = merkle.leaf_hash(bytes.fromhex(bundle["salt"]), canonical(record))
    return merkle.verify(leaf, bundle["path"], bytes.fromhex(chain.get(bundle["batch"])["root"]))
