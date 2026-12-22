"""Offline tests for SPIKE-002. Run with the packages in requirements.txt."""

import copy
import json
import os
import shutil
import tempfile
import unittest

import measure_costs
import verify

HERE = os.path.dirname(os.path.abspath(__file__))
with open(os.path.join(HERE, "batch-0001.json")) as _f:
    BATCH = json.load(_f)
with open(os.path.join(HERE, "anchor-0001.json")) as _f:
    ANCHOR = json.load(_f)


class RlpEncoding(unittest.TestCase):
    """Known vectors from the Ethereum RLP specification."""

    def test_vectors(self):
        self.assertEqual(measure_costs.rlp(b"dog").hex(), "83646f67")
        self.assertEqual(measure_costs.rlp([b"cat", b"dog"]).hex(), "c88363617483646f67")
        self.assertEqual(measure_costs.rlp(b"").hex(), "80")
        self.assertEqual(measure_costs.rlp([]).hex(), "c0")
        self.assertEqual(measure_costs.rlp(0).hex(), "80")
        self.assertEqual(measure_costs.rlp(1024).hex(), "820400")

    def test_selector(self):
        self.assertEqual(measure_costs.selector("transfer(address,uint256)"), "a9059cbb")


class BatchVerification(unittest.TestCase):
    def test_LED_003_published_batch_verifies(self):
        ok, _ = verify.check_batch(BATCH, ANCHOR)
        self.assertTrue(ok)

    def test_LED_001_edited_event_fails(self):
        batch = copy.deepcopy(BATCH)
        batch["events"][2]["record"]["event"]["data"]["amount"] = "65217.39"
        self.assertFalse(verify.check_batch(batch, ANCHOR)[0])

    def test_LED_001_removed_event_fails(self):
        batch = copy.deepcopy(BATCH)
        del batch["events"][1]
        self.assertFalse(verify.check_batch(batch, ANCHOR)[0])

    def test_LED_001_reordered_events_fail(self):
        batch = copy.deepcopy(BATCH)
        batch["events"][1], batch["events"][2] = batch["events"][2], batch["events"][1]
        self.assertFalse(verify.check_batch(batch, ANCHOR)[0])

    def test_LED_004_lost_salt_makes_event_unverifiable(self):
        batch = copy.deepcopy(BATCH)
        batch["events"][0]["salt"] = "00" * 16
        self.assertFalse(verify.check_batch(batch, ANCHOR)[0])

    def test_altered_anchor_record_fails_timestamp(self):
        tmp = tempfile.mkdtemp()
        try:
            path = os.path.join(tmp, "anchor-0001.json")
            record = dict(ANCHOR, root="00" * 32)
            with open(path, "w") as f:
                json.dump(record, f)
            shutil.copy(os.path.join(HERE, "anchor-0001.json.ots"), path + ".ots")
            ok, msg = verify.check_timestamp(path)
            self.assertFalse(ok, msg)
        finally:
            shutil.rmtree(tmp)


if __name__ == "__main__":
    unittest.main()
