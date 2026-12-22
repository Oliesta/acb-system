"""Models for SPIKE-003 (throwaway code): payee confirmation, user keys, payroll release."""

import hashlib
import hmac
import json
import secrets
from decimal import Decimal

from cryptography.exceptions import InvalidSignature

UNCONFIRMED = "Not confirmed"
CONTRACTOR_CONTACT = "Confirmed through a contact supplied by the contractor"
INDEPENDENT = "Confirmed through an independently sourced contact"
MAX_ATTEMPTS = 5


class TrustError(Exception):
    pass


def canonical(obj) -> bytes:
    return json.dumps(obj, sort_keys=True, separators=(",", ":"), default=str).encode()


class Confirmations:
    """Run by the platform. The contractor never receives a code from it."""

    def __init__(self, send):
        self._send = send        # send(address, ref, code): stands in for email or SMS
        self._contacts = {}      # registration number -> (address, independent?)
        self._codes = {}         # ref -> state

    def set_contact(self, reg, address, independent):
        current = self._contacts.get(reg)
        if current and current[1] and not independent:
            raise TrustError("a contractor cannot replace an independent contact")
        self._contacts[reg] = (address, independent)

    def request(self, ref, reg):
        """Returns nothing, so the caller cannot learn the code."""
        if reg not in self._contacts:
            raise TrustError("no contact for this payee")
        address, independent = self._contacts[reg]
        code = secrets.token_hex(8).upper()
        # The level is fixed when the code is sent, not when it is used.
        self._codes[ref] = {"hash": hashlib.sha256(code.encode()).digest(), "independent": independent,
                            "attempts": 0, "used": False}
        self._send(address, ref, code)

    def respond(self, ref, code, agrees):
        state = self._codes.get(ref)
        if not state or state["used"]:
            raise TrustError("no open request for this reference")
        if state["attempts"] >= MAX_ATTEMPTS:
            raise TrustError("too many attempts")
        state["attempts"] += 1
        if not hmac.compare_digest(hashlib.sha256(code.encode()).digest(), state["hash"]):
            raise TrustError("wrong code")
        state["used"] = True
        level = INDEPENDENT if state["independent"] else CONTRACTOR_CONTACT
        return {"ref": ref, "response": "Confirmed" if agrees else "Disputed", "level": level}


def entries_naming(entries, reg):
    """A company finds every entry that names it, without needing a reference."""
    return [e for e in entries if e["payee_reg"] == reg]


class KeyLog:
    """Append-only log in which each user has a key. Keys are added and revoked by events."""

    def __init__(self, first_user, first_key, admin_keys):
        self.log = []
        self._keys = {first_user: {"key": first_key, "from": 0, "until": None}}
        self._admins = admin_keys   # admin id -> public key

    def _active(self, user, seq):
        k = self._keys.get(user)
        return bool(k) and k["from"] <= seq and (k["until"] is None or seq < k["until"])

    def body(self, user, kind, data):
        return canonical({"seq": len(self.log), "user": user, "type": kind, "data": data})

    def append(self, user, kind, data, signature):
        seq = len(self.log)
        if not self._active(user, seq):
            raise TrustError("this user has no active key")
        try:
            self._keys[user]["key"].verify(signature, self.body(user, kind, data))
        except InvalidSignature:
            raise TrustError("bad signature")
        self.log.append({"seq": seq, "user": user, "type": kind, "data": data})
        return seq

    def admin_action(self, action, target, key, approvals, suspect_from=None):
        """Add or revoke a key. Needs signatures from 2 different platform admins."""
        body = self.body("platform", action, {"target": target, "suspect_from": suspect_from,
                                              "key": key.public_bytes_raw().hex() if key else None})
        valid = set()
        for admin, signature in approvals.items():
            try:
                self._admins[admin].verify(signature, body)
                valid.add(admin)
            except (InvalidSignature, KeyError):
                pass
        if len(valid) < 2:
            raise TrustError("needs 2 platform admins")
        seq = len(self.log)
        if action == "add_key":
            if target in self._keys:
                raise TrustError("user ids are never reused")
            self._keys[target] = {"key": key, "from": seq + 1, "until": None}
        else:
            self._keys[target]["until"] = seq
        self.log.append({"seq": seq, "user": "platform", "type": action,
                         "data": {"target": target, "suspect_from": suspect_from}})

    def suspect_entries(self):
        """Entries signed by a key after the point it is believed stolen. Shown, never deleted."""
        out = []
        for r in self.log:
            if r["type"] == "revoke_key" and r["data"]["suspect_from"] is not None:
                out += [e["seq"] for e in self.log
                        if e["user"] == r["data"]["target"] and r["data"]["suspect_from"] <= e["seq"] < r["seq"]]
        return out


class PayrollRelease:
    """Holds back small payroll groups until enough different people are in the total."""

    def __init__(self, minimum=5):
        self.minimum = minimum
        self._held = []
        self.published = []

    def add(self, workers):
        self._held += workers
        people = {w for w, _ in self._held}
        if len(people) >= self.minimum:
            self.published.append({"total": sum((Decimal(str(a)) for _, a in self._held), Decimal(0)),
                                   "workers": len(people)})
            self._held = []

    @property
    def has_held_payroll(self):
        return bool(self._held)
