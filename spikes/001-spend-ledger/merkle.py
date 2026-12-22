"""Merkle tree batching and simulated anchoring (SPIKE-001, throwaway code).

Leaves and nodes use different prefixes so a leaf can never be passed off
as an inner node. An odd node at the end of a level is promoted, not
duplicated, which avoids the known duplicate-leaf ambiguity.
"""

import hashlib
import json
import os

LEAF = b"\x00"
NODE = b"\x01"


def sha256(data: bytes) -> bytes:
    return hashlib.sha256(data).digest()


def leaf_hash(salt: bytes, payload: bytes) -> bytes:
    return sha256(LEAF + salt + payload)


def node_hash(left: bytes, right: bytes) -> bytes:
    return sha256(NODE + left + right)


def build_levels(leaves):
    if not leaves:
        raise ValueError("cannot build a tree with no leaves")
    levels = [list(leaves)]
    while len(levels[-1]) > 1:
        level = levels[-1]
        nxt = [node_hash(level[i], level[i + 1]) for i in range(0, len(level) - 1, 2)]
        if len(level) % 2:
            nxt.append(level[-1])
        levels.append(nxt)
    return levels


def root(leaves) -> bytes:
    return build_levels(leaves)[-1][0]


def proof(levels, index):
    """Return the sibling path for a leaf as a list of (sibling_hex, side)."""
    path = []
    for level in levels[:-1]:
        sibling = index ^ 1
        if sibling < len(level):
            side = "left" if sibling < index else "right"
            path.append((level[sibling].hex(), side))
        index //= 2
    return path


def verify(leaf: bytes, path, expected_root: bytes) -> bool:
    current = leaf
    for sibling_hex, side in path:
        sibling = bytes.fromhex(sibling_hex)
        current = node_hash(sibling, current) if side == "left" else node_hash(current, sibling)
    return current == expected_root


def new_salt() -> bytes:
    return os.urandom(16)


class SimulatedChain:
    """Stands in for a public blockchain. Stores only batch roots."""

    def __init__(self, path=None):
        self.path = path
        self.anchors = []

    def write(self, anchor: dict) -> dict:
        self.anchors.append(dict(anchor))
        if self.path:
            with open(self.path, "w") as f:
                json.dump(self.anchors, f, indent=2)
        return anchor

    def get(self, batch_no: int) -> dict:
        return self.anchors[batch_no]
