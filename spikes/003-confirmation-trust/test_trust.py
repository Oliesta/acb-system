"""Attacks first, then fixes. Test names follow the spike questions."""

import os
import sys
import unittest
from decimal import Decimal

from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "001-spend-ledger"))
from test_ledger import new_ledger  # noqa: E402
from trust import (CONTRACTOR_CONTACT, INDEPENDENT, Confirmations, KeyLog, PayrollRelease, TrustError,  # noqa: E402
                   entries_naming)

REG = "2019/123456/07"


class C1_AttackOnSpike001(unittest.TestCase):
    def test_contractor_confirms_an_invented_supplier(self):
        ledger = new_ledger()
        ref, code = ledger.record_spend("Construction materials", 400_000, 60_000, "Invented Supplies (Pty) Ltd",
                                        "2025/000000/07", "Cement", "2026-03-02")
        ledger.payee_respond(ref, code, agrees=True)  # the contractor, using the code it was handed
        self.assertEqual(ledger.lookup(ref)["payee_response"], "Confirmed")


class C2_Confirmation(unittest.TestCase):
    def setUp(self):
        self.inbox = {}
        self.service = Confirmations(lambda address, ref, code: self.inbox.setdefault(address, {}).update({ref: code}))

    def test_contractor_never_receives_the_code(self):
        self.service.set_contact(REG, "supplier", independent=True)
        self.assertIsNone(self.service.request("R1", REG))
        self.assertNotIn("contractor", self.inbox)

    def test_independent_contact_gives_the_stronger_level(self):
        self.service.set_contact(REG, "supplier", independent=True)
        self.service.request("R1", REG)
        self.assertEqual(self.service.respond("R1", self.inbox["supplier"]["R1"], True)["level"], INDEPENDENT)

    def test_contractor_supplied_contact_still_allows_self_confirmation_but_is_labelled(self):
        self.service.set_contact(REG, "contractor-second-phone", independent=False)
        self.service.request("R1", REG)
        result = self.service.respond("R1", self.inbox["contractor-second-phone"]["R1"], True)
        self.assertEqual(result["level"], CONTRACTOR_CONTACT)

    def test_contractor_cannot_replace_an_independent_contact(self):
        self.service.set_contact(REG, "supplier", independent=True)
        with self.assertRaises(TrustError):
            self.service.set_contact(REG, "contractor-second-phone", independent=False)

    def test_later_upgrade_does_not_raise_an_old_code(self):
        self.service.set_contact(REG, "contractor-second-phone", independent=False)
        self.service.request("R1", REG)
        self.service.set_contact(REG, "supplier", independent=True)
        result = self.service.respond("R1", self.inbox["contractor-second-phone"]["R1"], True)
        self.assertEqual(result["level"], CONTRACTOR_CONTACT)

    def test_code_is_single_use_and_guessing_is_limited(self):
        self.service.set_contact(REG, "supplier", independent=True)
        self.service.request("R1", REG)
        for _ in range(5):
            with self.assertRaises(TrustError):
                self.service.respond("R1", "wrong", True)
        with self.assertRaises(TrustError):
            self.service.respond("R1", self.inbox["supplier"]["R1"], True)
        self.service.request("R2", REG)
        self.service.respond("R2", self.inbox["supplier"]["R2"], False)
        with self.assertRaises(TrustError):
            self.service.respond("R2", self.inbox["supplier"]["R2"], True)

    def test_REMAINING_colluding_supplier_passes_the_strong_level(self):
        self.service.set_contact(REG, "friend-of-contractor", independent=True)
        self.service.request("R1", REG)
        result = self.service.respond("R1", self.inbox["friend-of-contractor"]["R1"], True)
        self.assertEqual(result["level"], INDEPENDENT)

    def test_company_finds_entries_naming_it_without_a_reference(self):
        ledger = new_ledger()
        ref, _ = ledger.record_spend("Construction materials", 1_000, 150, "Real Supplier (Pty) Ltd", REG,
                                     "Order the supplier never received", "2026-03-02")
        self.assertEqual([e["ref"] for e in entries_naming(ledger.entries.values(), REG)], [ref])


class C4_Keys(unittest.TestCase):
    def setUp(self):
        self.keys = {u: Ed25519PrivateKey.generate() for u in ("user-1", "user-2", "admin-a", "admin-b")}
        self.log = KeyLog("user-1", self.keys["user-1"].public_key(),
                          {a: self.keys[a].public_key() for a in ("admin-a", "admin-b")})

    def spend(self, user, data):
        return self.log.append(user, "spend", data, self.keys[user].sign(self.log.body(user, "spend", data)))

    def admin(self, action, target, admins=("admin-a", "admin-b"), suspect_from=None):
        key = self.keys[target].public_key() if action == "add_key" else None
        body = self.log.body("platform", action, {"target": target, "suspect_from": suspect_from,
                                                  "key": key.public_bytes_raw().hex() if key else None})
        self.log.admin_action(action, target, key, {a: self.keys[a].sign(body) for a in admins}, suspect_from)

    def test_lost_key_is_replaced_and_history_stays(self):
        self.spend("user-1", {"amount": 1})
        self.admin("revoke_key", "user-1")
        self.admin("add_key", "user-2")
        self.spend("user-2", {"amount": 2})
        self.assertEqual([e["user"] for e in self.log.log if e["type"] == "spend"], ["user-1", "user-2"])

    def test_revoked_key_cannot_add_even_a_backdated_entry(self):
        self.admin("revoke_key", "user-1")
        with self.assertRaises(TrustError):
            self.spend("user-1", {"amount": 1, "date": "2020-01-01"})

    def test_entries_after_theft_are_marked_not_deleted(self):
        self.spend("user-1", {"amount": 1})
        stolen = self.spend("user-1", {"amount": 999})
        self.admin("revoke_key", "user-1", suspect_from=stolen)
        self.assertEqual(self.log.suspect_entries(), [stolen])
        self.assertEqual(len(self.log.log), 3)

    def test_one_admin_cannot_add_or_revoke_a_key(self):
        for action, target in (("add_key", "user-2"), ("revoke_key", "user-1")):
            with self.assertRaises(TrustError):
                self.admin(action, target, admins=("admin-a",))

    def test_signature_cannot_be_replayed(self):
        signature = self.keys["user-1"].sign(self.log.body("user-1", "spend", {"amount": 1}))
        self.log.append("user-1", "spend", {"amount": 1}, signature)
        with self.assertRaises(TrustError):
            self.log.append("user-1", "spend", {"amount": 1}, signature)


class C5_Payroll(unittest.TestCase):
    def test_attack_single_worker_wage_is_public(self):
        ledger = new_ledger()
        ledger.record_payroll("Safety and security", "2026-03", "2026-03-31", [("guard", 7_250)])
        data = ledger.events[-1]["event"]["data"]
        self.assertEqual((data["workers"], data["total"]), (1, Decimal(7_250)))

    def test_attack_line_balance_leaks_the_wage_even_without_the_payroll_event(self):
        ledger = new_ledger()
        before = ledger.lines["Safety and security"]["used"]
        ledger.record_payroll("Safety and security", "2026-03", "2026-03-31", [("guard", 7_250)])
        self.assertEqual(ledger.lines["Safety and security"]["used"] - before, Decimal(7_250))

    def test_small_groups_are_held_then_released_together(self):
        release = PayrollRelease(minimum=5)
        release.add([("guard", 7_250)])
        self.assertEqual(release.published, [])
        self.assertTrue(release.has_held_payroll)
        release.add([(f"w{i}", 6_500) for i in range(4)])
        self.assertEqual(release.published, [{"total": Decimal(33_250), "workers": 5}])

    def test_one_worker_paid_five_times_does_not_count_as_five(self):
        release = PayrollRelease(minimum=5)
        for _ in range(5):
            release.add([("guard", 7_250)])
        self.assertEqual(release.published, [])

    def test_REMAINING_new_worker_wage_found_by_comparing_two_months(self):
        release = PayrollRelease(minimum=5)
        team = [(f"w{i}", 6_500) for i in range(40)]
        release.add(team)
        release.add(team + [("new", 9_100)])
        march, april = release.published
        self.assertEqual(april["total"] - march["total"], Decimal(9_100))


if __name__ == "__main__":
    unittest.main()
