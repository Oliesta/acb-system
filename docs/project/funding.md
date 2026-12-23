# Funding

Status: Proposed. Owner: @Oliesta (role R11 once filled, see [Roles](roles.md)).

Funding MUST follow [IND-004](../architecture/decision-records/ADR-005-independent-transparency-platform.md): no funder may control what the platform publishes.

## Readiness

Most funders for this kind of project expect the same things. Status as of 2026-12-22:

| Requirement | Status | Work package |
|-------------|--------|--------------|
| Registered legal entity | Not started (open question Q6) | [WP01](roles.md#work-packages) |
| Open-source licence | Done ([MIT](../../LICENSE)) | |
| Public repository and documentation | Done | |
| Working prototype | Core demo planned for 31 January 2027, full prototype for 26 March 2027 ([Phase 1 delivery plan](phase-1-delivery-plan.md)) | WP04 to WP06 |
| Early results or proof points | Not started (needs prototype) | WP07, WP11 |
| Privacy and data protection approach | Designed ([ADR-003](../architecture/decision-records/ADR-003-personal-information-off-chain.md)), assessment not started | WP12 |
| Team beyond the founder | Not started | [Roles](roles.md) |

## Opportunities

| Funder | Programme | Status | Notes |
|--------|-----------|--------|-------|
| UNICEF Venture Fund: [rolling call for open-source frontier technology](https://www.unicefventurefund.org/apply-funding), blockchain included | Up to US$100,000, equity-free, with a year of mentoring | Open. The application form gives a deadline of **31 January 2027, 23:59 CET** | Not yet eligible, see below |
| UNICEF Venture Fund: [Blockchain Ventures](https://www.unicefventurefund.org/call/call-blockchain-ventures) | Up to US$100,000 in ETH, BTC or USDC, equity-free | Closed. The 2026 deadline was reported as 10 March 2026. Three companies were announced on 10 November 2026 | UNICEF says it holds annual calls. No 2027 date is published. Plan to be ready by 1 March 2027 and check the apply page every week from January |

### UNICEF Venture Fund fit

Checked on UNICEF's own pages and application form on 23 December 2026.

| Requirement | Status |
|-------------|--------|
| Registered as a **private for-profit company** in a programme country (South Africa qualifies) | **Not met.** Non-profits and individuals are not eligible. The form stops applicants that answer no |
| Existing open-source prototype | Core demo planned for 31 January 2027 |
| Promising results from initial pilots or testing | Not met. The M4 trial with at least 10 people gives first results. A real pilot would be stronger |
| Benefit to vulnerable children | To be written. Strongest angle: schools, clinics and sports facilities |
| Publicly available, measurable real-time data | Planned (portal and open downloads) |
| Open-source licence | Met (MIT) |
| Names, year of birth and nationality of the main team members, and a 2-minute pitch video | Not met. Conflicts with working under an alias, see below |

- **Strong fit:** the last blockchain call asked for tools that improve accountability with public blockchains and tamper-proof records.
- **Identity:** the application needs real names, and UNICEF publishes the companies it funds. An alias cannot be used. Take legal advice first on who applies, for example a company led by a partner who is comfortable being public ([ADR-010](../architecture/decision-records/ADR-010-protect-contributor-identities.md)).
- **Independence:** a for-profit company MUST NOT gain control over what is published (IND-004). WP01 decides how it relates to a non-profit that runs the platform.
- **Recommendation:** use the January form as a practice draft. Apply at the next blockchain call, once there is a company, a prototype and test results.

## Adding an opportunity

Add a row with the funder, the programme, the status with its deadline, and any conditions. Check the conditions against IND-004 before applying.
