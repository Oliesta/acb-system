"""Builds a real batch from the SPIKE-001 ledger and writes the public files
a verifier needs (SPIKE-002, throwaway code). All names are invented.

Writes:
  batch-0001.json   every public event, its signature and its leaf salt
  anchor-0001.json  the anchor record whose SHA-256 is timestamped
"""

import json
import os
import sys
from decimal import Decimal

from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "001-spend-ledger"))

import merkle  # noqa: E402
from ledger import Ledger  # noqa: E402
from test_ledger import STADIUM_LINES  # noqa: E402


def dump(obj, name):
    with open(os.path.join(HERE, name), "w") as f:
        json.dump(obj, f, indent=2, sort_keys=True, default=str)
        f.write("\n")


def main():
    key = Ed25519PrivateKey.generate()
    ledger = Ledger("STD01", 2026, key, os.urandom(32))
    ledger.open(10_000_000, STADIUM_LINES)
    ledger.record_funds_in(4_000_000, "2026-03-01", "Municipal payment, first tranche")
    ref, _ = ledger.record_spend("Construction materials", Decimal("165217.39"), Decimal("24782.61"),
                                 "Example Building Supplies (Pty) Ltd", "2019/123456/07",
                                 "Cement, 2,000 bags", "2026-03-02")
    ledger.mark_paid(ref, "sha256:example-proof-of-payment", "2026-03-09")
    ledger.record_payroll("Labour and subcontractors", "2026-03", "2026-03-31",
                          [(f"worker-{i}", 6_500) for i in range(40)])

    chain = merkle.SimulatedChain()
    anchor = ledger.anchor(chain, "2026-12-22T00:00:00Z")
    public_key = key.public_key().public_bytes(serialization.Encoding.Raw, serialization.PublicFormat.Raw).hex()

    dump({"contract": ledger.contract, "contractor_public_key": public_key,
          "events": [{"record": ledger.events[i], "salt": ledger._salts[i].hex()} for i in range(len(ledger.events))]},
         "batch-0001.json")
    dump({"scheme": "ACB anchor v0 (SPIKE-002)", "contract": anchor["contract"], "batch": anchor["batch"],
          "first_seq": anchor["first_seq"], "last_seq": anchor["last_seq"], "root": anchor["root"],
          "batch_file_note": "Leaves are sha256(0x00 || salt || canonical record); nodes are sha256(0x01 || left || right)."},
         "anchor-0001.json")
    print("root", anchor["root"], "events", len(ledger.events))


if __name__ == "__main__":
    main()
