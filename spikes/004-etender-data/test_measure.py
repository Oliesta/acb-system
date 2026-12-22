"""Tests for the SPIKE-004 comparison logic. All data is invented."""
import unittest

from measure import compare, parse_rand, scale


class MeasureTests(unittest.TestCase):
    def test_parse_rand_uses_decimal_comma(self):
        self.assertEqual(parse_rand("R1 234 567,50"), 1234567.5)
        self.assertEqual(parse_rand("R1\u00a0234,00"), 1234.0)

    def test_parse_rand_without_number_is_zero(self):
        self.assertEqual(parse_rand("Currently Not Available"), 0.0)
        self.assertEqual(parse_rand(None), 0.0)

    def test_scale_detects_lost_decimal_separator(self):
        self.assertEqual(scale(123456, 1234.56), "100 times")
        self.assertEqual(scale(12345, 1234.5), "10 times")
        self.assertEqual(scale(1234.5, 1234.5), "same")
        self.assertEqual(scale(5000, 1234.5), "other")
        self.assertEqual(scale(0, 1234.5), "zero or unreadable")

    def test_compare_counts_missing_and_wrong_amounts(self):
        portal = {i: {"awards": [{"tenderAmount": "R1 000,50"}]} for i in ("1", "2", "3")}
        feed = {"1": {"awards": [{"value": {"amount": 10005}}]}, "2": {"awards": []}}
        self.assertEqual(compare(portal, feed), {
            "portal_awarded_tenders": 3, "found_in_feed": 2, "found_with_award": 1,
            "feed_amount_compared_with_portal": {"10 times": 1}})


if __name__ == "__main__":
    unittest.main()
