"""Independent verifier (SPIKE-002, throwaway code).

Uses only the published files and a public block explorer. It does not trust
the operator:
  1. every event's signature is checked against the contractor's public key
  2. the Merkle root is rebuilt from the events and compared with the anchor record
  3. the SHA-256 of the anchor record is compared with the timestamp proof
  4. each Bitcoin attestation in the proof is compared with the real block header

Usage: python verify.py [batch-0001.json] [anchor-0001.json]
"""

import hashlib
import json
import os
import sys
import urllib.request

from cryptography.exceptions import InvalidSignature
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey
from opentimestamps.core.notary import BitcoinBlockHeaderAttestation, PendingAttestation
from opentimestamps.core.serialize import StreamDeserializationContext
from opentimestamps.core.timestamp import DetachedTimestampFile

HERE = os.path.dirname(os.path.abspath(__file__))
EXPLORER = "https://blockstream.info/api"


def canonical(obj):
    return json.dumps(obj, sort_keys=True, separators=(",", ":"), default=str).encode()


def sha(b):
    return hashlib.sha256(b).digest()


def merkle_root(leaves):
    level = list(leaves)
    while len(level) > 1:
        nxt = [sha(b"\x01" + level[i] + level[i + 1]) for i in range(0, len(level) - 1, 2)]
        if len(level) % 2:
            nxt.append(level[-1])
        level = nxt
    return level[0]


def check_batch(batch, anchor):
    key = Ed25519PublicKey.from_public_bytes(bytes.fromhex(batch["contractor_public_key"]))
    leaves = []
    for item in batch["events"]:
        record = item["record"]
        try:
            key.verify(bytes.fromhex(record["signature"]), canonical(record["event"]))
        except InvalidSignature:
            return False, f"bad signature on event {record['event']['seq']}"
        leaves.append(sha(b"\x00" + bytes.fromhex(item["salt"]) + canonical(record)))
    if merkle_root(leaves).hex() != anchor["root"]:
        return False, "rebuilt Merkle root does not match the anchor record"
    return True, f"{len(leaves)} signatures valid, Merkle root matches"


def check_timestamp(anchor_path):
    with open(anchor_path + ".ots", "rb") as f:
        proof = DetachedTimestampFile.deserialize(StreamDeserializationContext(f))
    with open(anchor_path, "rb") as f:
        digest = sha(f.read())
    if proof.file_digest != digest:
        return False, "anchor record does not match the timestamp proof"
    confirmed, pending = [], []
    for msg, attestation in proof.timestamp.all_attestations():
        if isinstance(attestation, BitcoinBlockHeaderAttestation):
            req = urllib.request.Request(f"{EXPLORER}/block-height/{attestation.height}",
                                         headers={"User-Agent": "acb-verify"})
            block_hash = urllib.request.urlopen(req, timeout=20).read().decode()
            req = urllib.request.Request(f"{EXPLORER}/block/{block_hash}", headers={"User-Agent": "acb-verify"})
            block = json.load(urllib.request.urlopen(req, timeout=20))
            if msg[::-1].hex() != block["merkle_root"]:
                return False, f"proof does not match Bitcoin block {attestation.height}"
            confirmed.append((attestation.height, block["timestamp"]))
        elif isinstance(attestation, PendingAttestation):
            pending.append(attestation.uri)
    if confirmed:
        height, ts = min(confirmed)
        return True, f"CONFIRMED in Bitcoin block {height} (block time {ts})"
    return None, f"PENDING at {len(pending)} calendars; run 'ots upgrade' once Bitcoin confirms"


def main():
    batch_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "batch-0001.json")
    anchor_path = sys.argv[2] if len(sys.argv) > 2 else os.path.join(HERE, "anchor-0001.json")
    with open(batch_path) as f, open(anchor_path) as g:
        batch, anchor = json.load(f), json.load(g)
    ok, msg = check_batch(batch, anchor)
    print(f"Batch:     {'OK' if ok else 'FAILED'}: {msg}")
    if not ok:
        sys.exit(1)
    ok, msg = check_timestamp(anchor_path)
    print(f"Timestamp: {msg}")
    sys.exit(0 if ok or ok is None else 1)


if __name__ == "__main__":
    main()
