# SPIKE-004: Is the public eTender award data usable?

Status: Complete
Date: 2026-12-22
Owner: @Oliesta
Time box: 1 day

Answers open question Q2 in the [Overview](../../docs/context/overview.md#open-questions). Code is throwaway.

## Questions

| # | Question | Rules involved |
|---|----------|----------------|
| E1 | Is there an official machine-readable source, and may we reuse it? | SRC-001, SRC-005 |
| E2 | How complete are award records: supplier, value, date, identifiers? | TND-001 to TND-003 |
| E3 | Can records be limited to one province? | WP08 |
| E4 | Which of flags F01 to F09 can this data support? | Flags rules |
| E5 | How fresh is the data, and do records change after publication? | SRC-004 |
| E6 | Is there personal information in it? | DSC-002 |
| E7 | Is there independent data on payments made to suppliers ("funds in")? | SPD-006 |

## Scope

In scope: one calendar year of records from the Open Contracting Partnership's registry copy, small samples from the official API, and the official documentation.

Out of scope: downloading tender documents, judging any named supplier or public body, and building the real collector. Only totals are committed, never records or names.

## Pass criteria

- Completeness is measured on at least 12 months of records, not judged from samples.
- Each flag F01 to F09 is marked as possible, partly possible or not possible, with the reason.
- A clear recommendation is given for WP08.

## Answer

**Yes, machine-readable award data exists, but it is not safe to use as published.** In the official open data feed, 140 of the 141 award amounts we could compare were 10 or 100 times too high, and most awards were missing. The eTender Portal's own award list is better and is the recommended source, with written confirmation from National Treasury first.

Of flags F01 to F09, only F09 can run on this data alone. F02 and F04 are partly possible. The other six need data that is not published here.

## Findings

Measured on 22 December 2026 with [measure.py](measure.py). All totals are in [results.json](results.json).

### Sources compared

| Source | What it is | Main strength | Main weakness |
|--------|------------|---------------|---------------|
| [OCDS API](https://ocds-api.etenders.gov.za/) | National Treasury's documented open data API, no key needed | Official, licensed | 3 of 5 list requests failed with HTTP 500 |
| [Monthly files](https://data.etenders.gov.za/Home/ReleasesFiles) | National Treasury's bulk downloads | Official, licensed | The 3 files checked cover only 6 to 13 days of their month |
| [Registry copy](https://data.open-contracting.org/en/publication/143) | Yearly files kept by the Open Contracting Partnership | Reliable download, includes province | Same wrong amounts, most awards missing |
| [eTender Portal](https://www.etenders.gov.za/) award list | The data behind the portal's "Awarded" page | Most awards, award dates, province | Not a documented API, contains personal information |

### E1. Official and reusable: yes, for the open data feed

- The API states a public domain licence (PDDL). The [Transparency Portal](https://data.etenders.gov.za/) states Creative Commons BY 4.0. The [publication policy](https://data.etenders.gov.za/Home/LearnMore) allows any use if the link to the source is kept. Always crediting and linking the source satisfies all three.
- The policy says the data is in public beta, may be incomplete or inaccurate, and must not be used for critical decisions or legal purposes.
- The portal's award list has no documented API or stated licence of its own. We need written confirmation before collecting from it regularly.

### E2. Award records: present but unreliable

**Amounts in the feed are wrong.**

| Feed amount compared with | Compared | 10 times too high | 100 times too high | Same |
|---------------------------|----------|-------------------|--------------------|------|
| The same award on the portal | 141 | 68 | 72 | 1 |
| The contract in the same feed | 354 | 142 | 147 | 3 (62 differ in other ways) |

The digits match once the decimal separator is dropped (`R1 234,50` becomes `12345`), so this looks like a conversion fault, not altered values. The factor is sometimes 10 and sometimes 100, so an amount cannot be corrected without a second source. The fault is also in the 2 monthly files where amounts could be compared, so it does not come from the registry.

**Many awards are missing from the feed.** Of 1,000 awarded tenders sampled from the portal, 183 were in the registry copy. In the March 2025 monthly file it was 121 of 250.

**Fields for 2025 (registry copy, 7,214 tenders, 2,043 awards):**

| Field | Result |
|-------|--------|
| Supplier name, amount | On every award |
| Award date | None in the feed. On 998 of 1,000 sampled portal records |
| Company registration or CSD number | None |
| Items, quantities, unit prices | None |
| Contract variations | None on 413 contracts |
| Contract end date | 76 of 413 are placeholders (year 0001) |
| Tenders with an award | 1,987 (28%) |

**Portal amounts need care too.** Of 2,439 sampled awards, 274 are zero and 769 are between R0 and R1,000. Some may be rates or percentages. They must be shown as published and not added up.

### E3. One province: yes

Every sampled portal record and every registry record has a province. It was absent from the monthly files checked. National departments are listed as "National".

For 2025, **Western Cape** has the most tenders with an award in the registry copy (535 of 1,355, or 39%, against 28% overall). It is the best-supported choice for Phase 1 (Q4).

### E4. Flags

| Flag | Possible? | Reason |
|------|-----------|--------|
| F01 Not advertised | No | Publication is voluntary for some bodies and records are missing, so "not found" does not mean "not advertised" |
| F02 Single bid | Partly | Bidder lists on 322 of 1,000 portal records. 77 list one bidder, but we cannot tell whether the list is complete |
| F03 New company | No | No registration number or date. Needs CIPC data |
| F04 Possible split | Partly | Works with portal dates and amounts. Needs supplier name matching and the thresholds that apply |
| F05 Large variation | No | No variations published |
| F06 Overdue | No | Few end dates, and no completion dates |
| F07 Not observed | No | Needs community observations |
| F08 Price outlier | No | No unit prices |
| F09 Data removed | Yes | Needs only our own snapshots. A failed request must not count as a removal |

### E5. Freshness

Half the sampled awards were captured on the portal within 16 days of the award. One in ten took 316 days or more. A missing award can therefore simply be late. We did not measure changes after publication, which needs repeated collection over time.

### E6. Personal information: yes

- Nearly every tender names a contact person at the public body, with email and phone number. The portal list also shows the login email of the official who captured the record.
- The "supplier" contact details are mostly the public body's own: 1,868 of 2,043 use the same email domain as the buyer. They are **not** a source of supplier contacts, so Q9 stays open.

Raw snapshots therefore cannot be published as they are.

### E7. Payments: promising

National Treasury's Procurement Payments Dashboard publishes payments to suppliers from the government accounting system, from April 2018, with a downloadable transaction list ([user guide](https://data.etenders.gov.za/Home/DownloadFile/?fileName=Procurement%20Payments%20Dashboard%20User%20Guide%20Feb%202026.pdf)). It could independently check "funds in" (SPD-006). It covers national and provincial departments only, not municipalities or state-owned entities, so it would not cover a municipal project such as the stadium example. We read the guide but did not download the list. The guide lists individuals as a supplier type, so check for personal information first.

## Recommendation for WP08

1. Ask National Treasury to confirm in writing that the portal's award list may be collected at 1 request per second, and report the amount fault to them.
2. Build the collector on the portal's award list for Western Cape. Use the open data feed only as a cross-check.
3. If permission is refused, use the registry copy and show no award amounts until the fault is fixed.
4. Remove personal information before anything is published.
5. Assess the payments transaction list as a second source.

## Limits

- The portal sample is 4 blocks of 250 records, published between March 2025 and May 2026. It is not a random sample.
- Portal amounts were not checked against signed contracts or award letters.
- Tenders were matched by the shared tender id. A tender under a different id would count as missing.
- The API was tested on one day only.

## Run it

Python 3 standard library only. Takes about 1 minute.

```
cd spikes/004-etender-data
python3 -m unittest test_measure
python3 measure.py /path/outside/the/repository > results.json
```

The script refuses to store raw data inside the repository. Portal totals change slightly between runs as new awards are added.
