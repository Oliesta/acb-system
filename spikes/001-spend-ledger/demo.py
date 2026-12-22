"""Runs the village stadium example end to end (SPIKE-001). All names are invented."""

from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

import merkle
from ledger import Ledger, verify_bundle
from test_ledger import STADIUM_LINES


def rand(x):
    return f"R{x:,.2f}"


ledger = Ledger("STD01", 2026, Ed25519PrivateKey.generate(), b"demo-secret")
ledger.open(10_000_000, STADIUM_LINES)
chain = merkle.SimulatedChain("anchors.json")

print("1. Ledger opened: award R10,000,000 across", len(ledger.lines), "line items")
ledger.record_funds_in(4_000_000, "2026-03-01", "Municipal payment, first tranche")
print("2. Funds in:", rand(4_000_000))

ref, payee_code = ledger.record_spend(
    "Construction materials", 165_217.39, 24_782.61, "Example Building Supplies (Pty) Ltd",
    "2019/123456/07", "Cement, 2,000 bags", "2026-03-02")
print(f"3. Cement order recorded. ACB reference {ref} (payee code sent privately: {payee_code})")
ledger.mark_paid(ref, "sha256:9f2c...proof", "2026-03-09")
print("   Paid. Line balance:", rand(ledger.lines["Construction materials"]["budget"]
                                   - ledger.lines["Construction materials"]["used"]))

refs = ledger.record_payroll("Labour and subcontractors", "2026-03", "2026-03-31",
                             [(f"worker-{i}", 6_500) for i in range(40)])
print("4. March payroll: 40 workers, R260,000 published as a total. Worker 7's payslip reference:",
      refs["worker-7"])
print("   Worker 7 checks their pay:", ledger.worker_lookup(refs["worker-7"]))

anchor = ledger.anchor(chain, "2026-03-31T23:00:00Z")
print(f"5. Batch {anchor['batch']} anchored: events {anchor['first_seq']} to {anchor['last_seq']}, "
      f"root {anchor['root'][:16]}...")

print("6. Supplier looks up the reference on the portal:", ledger.lookup(ref))
ledger.payee_respond(ref, payee_code, agrees=False, note="Our invoice was R90,000 including VAT")
print("   Supplier disputes the amount. Flag F13 raised:", ledger.events[-1]["event"]["data"]["flag_F13"])

print("7. Unaccounted balance:", rand(ledger.unaccounted_balance()),
      "(funds in minus paid entries, flag F10 if above 10% for 30 days)")

bundle = ledger.inclusion_bundle(2)
print("8. Independent check of the cement entry against the anchor:",
      "VALID" if verify_bundle(bundle, chain, ledger.public_key) else "INVALID")
bundle["record"]["event"]["data"]["amount"] = "65217.39"
print("   Same check after someone edits the amount:",
      "VALID" if verify_bundle(bundle, chain, ledger.public_key) else "INVALID (tampering detected)")
