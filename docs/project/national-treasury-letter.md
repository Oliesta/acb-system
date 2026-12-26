# Letter to National Treasury

Status: Sent on 26 December 2026 under the project alias. Awaiting reply
Owner: @Oliesta
Answers: open question Q10 in the [Overview](../context/overview.md#open-questions)

Asks for permission to collect the eTender award list and reports the amount fault found in [SPIKE-004](../../spikes/004-etender-data/README.md).

## Follow-up

- Follow up by email on 11 January 2027, the tenth working day, if there is no reply. After that, phone 012 406 9222.
- A reply was requested by 12 February 2027. No reply does not count as permission.
- Record the outcome here, without the name or contact details of the official who replies.

## Checks before sending

- Send to `cpo@treasury.gov.za`, the address given in the [publication policy](https://data.etenders.gov.za/Home/LearnMore) for questions about the data.
- Replace everything in angle brackets. The letter links the sender to the project in government records, so decide first whether that is acceptable ([ADR-010](../architecture/decision-records/ADR-010-protect-contributor-identities.md)). It can also be sent through a legal adviser or partner organisation.
- Open the three example links again and check that the amounts are still wrong. If they have been corrected, remove that section.
- File the reply before WP08 starts in mid-February 2027. If permission is refused, use the fallback in [SPIKE-004](../../spikes/004-etender-data/README.md#recommendation-for-wp08).

## Letter

```text
To: cpo@treasury.gov.za
Subject: eTender award data: permission to collect, and an error in published amounts

Dear Office of the Chief Procurement Officer

I coordinate the ACB System, a volunteer, open-source project that aims to help the public follow how tender funds are awarded and spent. It is at an early stage and is not yet a registered organisation. It has no role in procurement decisions and never handles money.

Thank you for publishing eTender data openly. While assessing it for our prototype, we found an error you may want to know about, and we have one request.

1. ERROR IN AWARD AMOUNTS

In the OCDS data, award amounts appear to lose their decimal separator, which makes them 10 or 100 times too high. We compared 141 awards with the same awards on the eTender Portal, and 140 were affected.

Three examples, checked on 22 December 2026 in both the March 2025 monthly file and the live API:

OCID                  eTender Portal     OCDS data
ocds-9t57fa-118306    R750 000,00        7500000
ocds-9t57fa-119145    R930 392,00        9303920
ocds-9t57fa-118406    R2 613 000,89      261300089

Each can be opened at:
https://ocds-api.etenders.gov.za/api/OCDSReleases/release/ocds-9t57fa-118306
https://ocds-api.etenders.gov.za/api/OCDSReleases/release/ocds-9t57fa-119145
https://ocds-api.etenders.gov.za/api/OCDSReleases/release/ocds-9t57fa-118406

Anyone using this data could wrongly conclude that a supplier was overpaid. We will not publish these amounts while the error remains.

We also noticed that:
- the three monthly files we checked (March 2025, December 2025 and May 2026) each cover only part of the month
- some API requests return HTTP error 500, for example a page size of 50 for October 2026.

2. REQUEST TO COLLECT THE AWARD LIST

The award list on www.etenders.gov.za includes award dates, provinces and many awards that we could not find in the OCDS data. May we collect it automatically, on these terms?

- Only awarded tenders for the Western Cape, at first.
- No more than 1 request per second, at times you prefer.
- National Treasury credited as the source, with a link to the original.
- Names, email addresses and phone numbers of individuals removed before anything is published. An original copy of each record would be kept with restricted access, only to prove what was published.
- We stop if you ask us to.

If you would rather we use another route, such as a corrected OCDS feed or a regular data extract, we would gladly use that instead.

Please could you reply by 12 February 2027, and let us know:
a) whether we may collect the award list on these terms
b) which licence applies to it
c) whether the award amounts will be corrected, and roughly when.

Our method and full results are public:
https://github.com/Oliesta/acb-system/tree/main/spikes/004-etender-data

I would be glad to share more examples or join a short call.

Kind regards

<full name>
Project coordinator, ACB System
<email address>
<phone number>
```
