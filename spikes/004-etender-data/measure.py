"""SPIKE-004: measure the quality of published eTender data. Throwaway code.

Usage: python3 measure.py DATA_DIR > results.json
Raw files go to DATA_DIR, which MUST be outside the repository because they
contain contact details of real people. Only totals are printed.
Sends at most 1 request per second to each source (SRC-005).
"""
import collections
import datetime
import gzip
import json
import pathlib
import re
import sys
import time
import urllib.request

REGISTRY = "https://data.open-contracting.org/en/publication/143/download?name={}.jsonl.gz"
BULK = "https://data.etenders.gov.za/Home/DownloadFile/?fileName={}.json"
PORTAL = ("https://www.etenders.gov.za/Home/PaginatedTenderOpportunities"
          "?draw=1&start={}&length=250&status=2")
API = "https://ocds-api.etenders.gov.za/api/OCDSReleases"
YEARS = ("2025", "2026")
MONTHS = ("01032025", "01122025", "01052026")
OFFSETS = (3000, 6000, 9000, 12000)


def parse_rand(text):
    """'R1 234,50' -> 1234.5. Returns 0.0 when there is no number."""
    digits = re.sub(r"[^\d,]", "", text or "").replace(",", ".")
    try:
        return float(digits)
    except ValueError:
        return 0.0


def scale(feed, reference):
    """Compare a feed amount with a reference amount."""
    if not feed or not reference:
        return "zero or unreadable"
    for factor, name in ((1, "same"), (10, "10 times"), (100, "100 times")):
        if abs(feed / reference / factor - 1) < 0.005:
            return name
    return "other"


def domain(email):
    return (email or "").strip().lower().rpartition("@")[2]


def fetch(url, path):
    if not path.exists():
        request = urllib.request.Request(url, headers={
            "User-Agent": "acb-spike", "X-Requested-With": "XMLHttpRequest"})
        path.write_bytes(urllib.request.urlopen(request, timeout=60).read())
        time.sleep(1.1)
    return path


def api_status(url):
    try:
        request = urllib.request.Request(url, headers={"User-Agent": "acb-spike"})
        return urllib.request.urlopen(request, timeout=30).status
    except urllib.error.HTTPError as error:
        return error.code
    finally:
        time.sleep(1.1)


def registry_totals(records):
    awards = [(r, a) for r in records for a in r.get("awards", [])]
    contracts = [c for r in records for c in r.get("contracts", [])]
    tenderers = [r for r in records if r["tender"].get("tenderers")]
    against_contract = collections.Counter()
    same_domain = parties = 0
    for r in records:
        by_id = {a["id"]: a for a in r.get("awards", [])}
        for c in r.get("contracts", []):
            if c["awardID"] in by_id:
                against_contract[scale(by_id[c["awardID"]]["value"]["amount"],
                                       c["value"]["amount"])] += 1
        buyer = domain(r["tender"].get("contactPerson", {}).get("email"))
        for p in r.get("parties", []):
            parties += 1
            same_domain += domain(p["contactPoint"].get("email")) == buyer
    provinces = collections.defaultdict(lambda: [0, 0])
    for r in records:
        row = provinces[r["tender"].get("province")]
        row[0] += 1
        row[1] += bool(r.get("awards"))
    return {
        "tenders": len(records),
        "tenders_with_award": sum(bool(r.get("awards")) for r in records),
        "awards": len(awards),
        "awards_with_date": sum(bool(a.get("date")) for _, a in awards),
        "awards_with_items": sum(bool(a.get("items")) for _, a in awards),
        "suppliers_with_registration_number": sum(
            bool(p.get("identifier", {}).get("id")) for r in records for p in r.get("parties", [])),
        "award_amount_over_1bn": sum(a["value"]["amount"] > 1e9 for _, a in awards),
        "award_amount_compared_with_contract": dict(against_contract),
        "contracts": len(contracts),
        "contracts_with_placeholder_end_date": sum(
            c["period"]["endDate"].startswith("0001") for c in contracts),
        "contracts_with_amendments": sum(bool(c.get("amendments")) for c in contracts),
        "tenders_with_bidder_list": len(tenderers),
        "tenders_with_buyer_contact_person": sum(
            bool(r["tender"].get("contactPerson", {}).get("name")) for r in records),
        "supplier_contacts": parties,
        "supplier_contacts_on_buyer_email_domain": same_domain,
        "province_tenders_and_awarded": {k: v for k, v in sorted(provinces.items())},
    }


def portal_totals(records):
    awards = [a for r in records for a in r["awards"]]
    amounts = [parse_rand(a["tenderAmount"]) for a in awards]
    day = lambda text: datetime.date.fromisoformat(text[:10])
    lags = sorted((day(a["createDate"]) - day(a["awardDate"])).days for a in awards
                  if a.get("createDate") and (a.get("awardDate") or "") > "2001")
    return {
        "awarded_tenders_sampled": len(records),
        "with_province": sum(bool(r["province"]) for r in records),
        "with_award_date": sum((r["awardDate"] or "") > "2001" for r in records),
        "with_bidder_list": sum(bool(r["bidders"]) for r in records),
        "with_one_bidder_listed": sum(len(r["bidders"]) == 1 for r in records),
        "with_contact_person": sum(bool(r["contactPerson"]) for r in records),
        "awards": len(awards),
        "awards_zero_amount": sum(x == 0 for x in amounts),
        "awards_amount_above_0_below_1000": sum(0 < x < 1000 for x in amounts),
        "days_from_award_to_capture_median_and_90th_percentile":
            [lags[len(lags) // 2], lags[int(len(lags) * 0.9)]],
    }


def compare(portal, feed):
    """Match awarded tenders on the portal to a feed by tender id."""
    ratios = collections.Counter()
    found = [i for i in portal if i in feed]
    for i in found:
        ours, theirs = feed[i].get("awards") or [], portal[i]["awards"]
        if len(ours) == len(theirs) == 1:
            ratios[scale(ours[0]["value"]["amount"], parse_rand(theirs[0]["tenderAmount"]))] += 1
    return {"portal_awarded_tenders": len(portal), "found_in_feed": len(found),
            "found_with_award": sum(bool(feed[i].get("awards")) for i in found),
            "feed_amount_compared_with_portal": dict(ratios)}


def main(folder):
    folder.mkdir(parents=True, exist_ok=True)
    registry = {}
    for year in YEARS:
        path = fetch(REGISTRY.format(year), folder / f"registry-{year}.jsonl.gz")
        with gzip.open(path, "rt") as lines:
            registry[year] = [json.loads(line) for line in lines]
    portal = {}
    for offset in OFFSETS:
        page = json.loads(fetch(PORTAL.format(offset), folder / f"portal-{offset}.json").read_text())
        portal.update({str(r["id"]): r for r in page["data"]})
    everything = {r["tender"]["id"]: r for rows in registry.values() for r in rows}
    result = {"measured_on": datetime.date.today().isoformat(),
              "registry_2025": registry_totals(registry["2025"]),
              "portal_sample": portal_totals(list(portal.values())),
              "portal_against_registry": compare(portal, everything), "official_files": {}}
    for month in MONTHS:
        data = json.loads(fetch(BULK.format(month), folder / f"bulk-{month}.json")
                          .read_text(encoding="utf-8-sig"))
        feed = {str(r["tender"]["id"]): r for r in data["Releases"]}
        days = {r["date"][:10] for r in data["Releases"]}
        wanted = f"{month[4:]}-{month[2:4]}"
        same_month = {i: r for i, r in portal.items() if r["date_Published"][:7] == wanted}
        result["official_files"][wanted] = {
            "tenders": len(feed), "days_covered": len(days), "first_day": min(days),
            "with_province": sum(bool(r["tender"].get("province")) for r in feed.values()),
            "compared": compare(same_month, feed)}
    result["api_http_status"] = {
        f"{start} to {end}, page size {size}": api_status(
            f"{API}?PageNumber=1&PageSize={size}&dateFrom={start}&dateTo={end}")
        for start, end, size in (("2026-10-01", "2026-10-31", 1), ("2026-10-01", "2026-10-31", 50),
                                 ("2026-12-01", "2026-12-21", 50), ("2025-03-01", "2025-03-31", 10),
                                 ("2025-03-01", "2025-03-31", 1000))}
    json.dump(result, sys.stdout, indent=2)
    print()


if __name__ == "__main__":
    target = pathlib.Path(sys.argv[1]).resolve()
    repository = pathlib.Path(__file__).resolve().parents[2]
    if repository == target or repository in target.parents:
        sys.exit("DATA_DIR must be outside the repository: raw files contain personal information.")
    main(target)
