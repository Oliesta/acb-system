"""Tests for SPIKE-001. Test names follow the Rule IDs they cover."""

import copy
import json
import time
import unittest
from decimal import Decimal

from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

import merkle
from ledger import Ledger, LedgerError, canonical, make_reference, reference_is_well_formed, verify_bundle

STADIUM_LINES = [
    ("Site preparation", 500_000, "Grading, excavation, levelling"),
    ("Design and planning", 750_000, "Architects, engineers, permits"),
    ("Construction materials", 2_500_000, "Steel, concrete, masonry, roofing"),
    ("Labour and subcontractors", 3_500_000, "Foundations to finishing"),
    ("Seating and fixtures", 1_250_000, "Seating, scoreboards, sound, lighting"),
    ("Safety and security", 250_000, "Fencing, gates, cameras"),
    ("Concessions and restrooms", 500_000, "Concession stands, restrooms"),
    ("Landscaping and site amenities", 250_000, "Sidewalks, parking, irrigation"),
    ("Equipment and furniture", 100_000, "Goal posts, furniture"),
    ("Contingency", 400_000, "Unforeseen costs"),
]


def new_ledger():
    ledger = Ledger("STD01", 2026, Ed25519PrivateKey.generate(), b"spike-secret")
    ledger.open(10_000_000, STADIUM_LINES)
    return ledger


def cement(ledger, amount=165_217.39, vat=24_782.61):
    return ledger.record_spend("Construction materials", amount, vat, "Example Building Supplies (Pty) Ltd",
                               "2019/123456/07", "Cement, 2,000 bags", "2026-03-02")


class BudgetRules(unittest.TestCase):
    def test_SPD_INV_2_lines_must_sum_to_award(self):
        ledger = Ledger("STD01", 2026, Ed25519PrivateKey.generate(), b"s")
        with self.assertRaises(LedgerError):
            ledger.open(10_000_000, STADIUM_LINES[:-1])

    def test_SPD_001_duplicate_line_rejected(self):
        ledger = Ledger("STD01", 2026, Ed25519PrivateKey.generate(), b"s")
        with self.assertRaises(LedgerError):
            ledger.open(1_000, [("A", 500, ""), ("A", 500, "")])

    def test_SPD_INV_1_variation_increases_budget(self):
        ledger = new_ledger()
        ledger.add_variation("Seating and fixtures", 200_000, "Extra 500 seats")
        self.assertEqual(ledger.budget, Decimal(10_200_000))

    def test_SPD_004_large_reallocation_is_flagged(self):
        ledger = new_ledger()
        self.assertFalse(ledger.reallocate("Contingency", "Safety and security", 20_000, "Extra fencing"))
        self.assertTrue(ledger.reallocate("Contingency", "Safety and security", 60_000, "Guard house"))

    def test_SPD_004_reallocation_needs_reason(self):
        with self.assertRaises(LedgerError):
            new_ledger().reallocate("Contingency", "Safety and security", 1_000, " ")

    def test_SPD_005_contingency_needs_reason(self):
        ledger = new_ledger()
        with self.assertRaises(LedgerError):
            ledger.record_spend("Contingency", 10_000, 1_500, "X (Pty) Ltd", "2020/1/07", "Misc", "2026-04-01")
        ledger.record_spend("Contingency", 10_000, 1_500, "X (Pty) Ltd", "2020/1/07", "Insurance", "2026-04-01",
                            contingency_reason="Contractor all-risk insurance")


class SpendRules(unittest.TestCase):
    def test_SPD_008_payee_needs_registration_number(self):
        with self.assertRaises(LedgerError):
            new_ledger().record_spend("Construction materials", 100, 15, "Someone", "", "Sand", "2026-03-01")

    def test_SPD_007_quantity_times_unit_price_must_match(self):
        with self.assertRaises(LedgerError):
            new_ledger().record_spend("Construction materials", 190_000, 0, "X (Pty) Ltd", "2020/1/07", "Cement",
                                      "2026-03-01", quantity=2_000, unit_price=90)

    def test_SPD_010_committed_then_paid(self):
        ledger = new_ledger()
        ref, _ = cement(ledger)
        self.assertEqual(ledger.lookup(ref)["stage"], "Committed")
        ledger.mark_paid(ref, "sha256:proof", "2026-03-09")
        self.assertEqual(ledger.lookup(ref)["stage"], "Paid")
        with self.assertRaises(LedgerError):
            ledger.mark_paid(ref, "sha256:proof", "2026-03-10")

    def test_SPD_012_cannot_overspend_line(self):
        ledger = new_ledger()
        with self.assertRaises(LedgerError):
            ledger.record_spend("Equipment and furniture", 100_000.01, 0, "X (Pty) Ltd", "2020/1/07",
                                "Goal posts", "2026-05-01")

    def test_SPD_013_reversal_restores_balance_and_keeps_history(self):
        ledger = new_ledger()
        ref, _ = cement(ledger)
        events_before = len(ledger.events)
        ledger.reverse(ref, "Order cancelled")
        self.assertEqual(ledger.lines["Construction materials"]["used"], 0)
        self.assertEqual(ledger.lookup(ref)["stage"], "Reversed")
        self.assertEqual(len(ledger.events), events_before + 1)

    def test_SPD_012_line_budgets_are_vat_inclusive(self):
        ledger = new_ledger()
        cement(ledger)
        line = ledger.lines["Construction materials"]
        self.assertEqual(line["budget"] - line["used"], Decimal(2_310_000))
        with self.assertRaises(LedgerError):
            ledger.record_spend("Equipment and furniture", 90_000, 13_500, "X (Pty) Ltd", "2020/1/07",
                                "Goal posts", "2026-05-01")

    def test_amounts_must_be_whole_cents(self):
        with self.assertRaises(LedgerError):
            new_ledger().record_spend("Construction materials", "10.001", 0, "X", "2020/1/07", "Sand", "2026-03-01")


class ReferenceRules(unittest.TestCase):
    def test_SPD_INV_3_references_are_unique(self):
        ledger = new_ledger()
        refs = {cement(ledger, 1_000, 150)[0] for _ in range(500)}
        self.assertEqual(len(refs), 500)

    def test_SPD_009_reference_format(self):
        ref, _ = cement(new_ledger())
        self.assertRegex(ref, r"^ACB-2026-STD01-\d{6}-[0-9A-Z]$")
        self.assertTrue(reference_is_well_formed(ref))

    def test_SPD_009_check_character_catches_single_typos(self):
        ref = make_reference(2026, "STD01", 123)
        body = ref[:-2]
        for i, ch in enumerate(body):
            if not ch.isalnum():
                continue
            for wrong in "0123456789":
                if wrong != ch:
                    typo = body[:i] + wrong + body[i + 1:] + ref[-2:]
                    self.assertFalse(reference_is_well_formed(typo), typo)

    def test_SPD_009_check_character_catches_digit_swaps(self):
        ref = make_reference(2026, "STD01", 123)
        swapped = ref.replace("000123", "000213")
        self.assertFalse(reference_is_well_formed(swapped))

    def test_SPD_014_lookup_shows_public_fields_only(self):
        ledger = new_ledger()
        ref, code = cement(ledger)
        view = ledger.lookup(ref.lower())
        self.assertEqual(set(view), {"ref", "line", "amount", "vat", "payee", "date", "stage", "payee_response"})
        self.assertNotIn(code, json.dumps(view, default=str))


class PayeeRules(unittest.TestCase):
    def test_SPD_015_payee_can_confirm(self):
        ledger = new_ledger()
        ref, code = cement(ledger)
        ledger.payee_respond(ref, code, agrees=True)
        self.assertEqual(ledger.lookup(ref)["payee_response"], "Confirmed")

    def test_SPD_015_payee_dispute_raises_flag_F13(self):
        ledger = new_ledger()
        ref, code = cement(ledger)
        ledger.payee_respond(ref, code, agrees=False, note="Our invoice was R90,000")
        self.assertEqual(ledger.lookup(ref)["payee_response"], "Disputed")
        self.assertTrue(ledger.events[-1]["event"]["data"]["flag_F13"])

    def test_SPD_015_wrong_code_rejected(self):
        ledger = new_ledger()
        ref, _ = cement(ledger)
        with self.assertRaises(LedgerError):
            ledger.payee_respond(ref, "00000000", agrees=False)

    def test_SPD_016_unaccounted_balance(self):
        ledger = new_ledger()
        ledger.record_funds_in(1_000_000, "2026-03-01", "public body and contractor")
        ref, _ = cement(ledger)
        self.assertEqual(ledger.unaccounted_balance(), Decimal(1_000_000))
        ledger.mark_paid(ref, "sha256:proof", "2026-03-09")
        self.assertEqual(ledger.unaccounted_balance(), Decimal(810_000))


class PayrollRules(unittest.TestCase):
    def setUp(self):
        self.ledger = new_ledger()
        self.workers = [(f"worker-{i}", 6_500) for i in range(40)]
        self.refs = self.ledger.record_payroll("Labour and subcontractors", "2026-03", "2026-03-31", self.workers)

    def test_SPD_017_public_event_has_totals_only(self):
        data = self.ledger.events[-1]["event"]["data"]
        self.assertEqual(data["total"], Decimal(260_000))
        self.assertEqual(data["workers"], 40)
        public = json.dumps([r["event"] for r in self.ledger.events], default=str)
        self.assertNotIn("worker-", public)

    def test_SPD_018_worker_can_check_own_pay_without_name(self):
        view = self.ledger.worker_lookup(self.refs["worker-7"])
        self.assertEqual(view["amount"], Decimal(6_500))
        self.assertNotIn("worker_id", view)

    def test_SPD_018_payslip_references_cannot_be_guessed(self):
        refs = list(self.refs.values())
        self.assertEqual(len(set(refs)), 40)
        for ref in refs:
            self.assertTrue(reference_is_well_formed(ref))
            self.assertRegex(ref, r"^ACB-2026-STD01-[0-9A-Z]{10}-[0-9A-Z]$")
        guessed = 0
        for seq in range(1, 200):
            try:
                self.ledger.worker_lookup(make_reference(2026, "STD01", seq))
                guessed += 1
            except LedgerError:
                pass
        self.assertEqual(guessed, 0)

    def test_SPD_017_duplicate_worker_rejected(self):
        with self.assertRaises(LedgerError):
            self.ledger.record_payroll("Labour and subcontractors", "2026-04", "2026-04-30",
                                       [("w1", 100), ("w1", 100)])


class AnchoringRules(unittest.TestCase):
    def setUp(self):
        self.ledger = new_ledger()
        self.ref, _ = cement(self.ledger)
        self.ledger.mark_paid(self.ref, "sha256:proof", "2026-03-09")
        self.chain = merkle.SimulatedChain()
        self.ledger.anchor(self.chain, "2026-03-09T23:00:00Z")

    def test_LED_003_anyone_can_verify_an_anchored_event(self):
        for seq in range(len(self.ledger.events)):
            bundle = self.ledger.inclusion_bundle(seq)
            self.assertTrue(verify_bundle(bundle, self.chain, self.ledger.public_key))

    def test_LED_001_altered_event_is_detected(self):
        bundle = copy.deepcopy(self.ledger.inclusion_bundle(1))
        bundle["record"]["event"]["data"]["amount"] = "90000.00"
        self.assertFalse(verify_bundle(bundle, self.chain, self.ledger.public_key))

    def test_LED_001_resigned_forgery_is_detected(self):
        forger = Ed25519PrivateKey.generate()
        bundle = copy.deepcopy(self.ledger.inclusion_bundle(1))
        bundle["record"]["event"]["data"]["amount"] = "90000.00"
        bundle["record"]["signature"] = forger.sign(canonical(bundle["record"]["event"])).hex()
        self.assertFalse(verify_bundle(bundle, self.chain, forger.public_key()))

    def test_SPD_013_forged_signature_is_detected(self):
        other_key = Ed25519PrivateKey.generate().public_key()
        self.assertFalse(verify_bundle(self.ledger.inclusion_bundle(0), self.chain, other_key))

    def test_PRV_003_anchor_contains_no_event_data(self):
        anchor = json.dumps(self.chain.anchors)
        for word in ("Cement", "Example Building", "165217"):
            self.assertNotIn(word, anchor)

    def test_PRV_003_same_event_gives_different_leaves(self):
        payload = canonical({"amount": "6500.00", "period": "2026-03"})
        self.assertNotEqual(merkle.leaf_hash(merkle.new_salt(), payload),
                            merkle.leaf_hash(merkle.new_salt(), payload))

    def test_second_batch_only_contains_new_events(self):
        cement(self.ledger)
        anchor = self.ledger.anchor(self.chain, "2026-03-10T23:00:00Z")
        self.assertEqual(anchor["first_seq"], anchor["last_seq"])

    def test_merkle_proofs_for_odd_sized_trees(self):
        for n in (1, 2, 3, 5, 7, 8, 13):
            leaves = [merkle.leaf_hash(b"", bytes([i])) for i in range(n)]
            levels = merkle.build_levels(leaves)
            for i in range(n):
                self.assertTrue(merkle.verify(leaves[i], merkle.proof(levels, i), levels[-1][0]))


class Performance(unittest.TestCase):
    def test_LED_002_batch_of_100k_events_is_fast(self):
        leaves = [merkle.leaf_hash(merkle.new_salt(), str(i).encode()) for i in range(100_000)]
        start = time.perf_counter()
        levels = merkle.build_levels(leaves)
        elapsed = time.perf_counter() - start
        print(f"\n  Merkle tree of 100,000 leaves: {elapsed:.3f}s, proof length {len(merkle.proof(levels, 0))}")
        self.assertLess(elapsed, 5)


if __name__ == "__main__":
    unittest.main()
