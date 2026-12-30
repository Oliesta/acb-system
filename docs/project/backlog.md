# Feature Backlog

What works today, and what is still to come. The rest of the documentation describes the finished system, so check here to see whether a feature exists yet.

Owner: @Oliesta.

| State | Meaning |
|-------|---------|
| **Built** | On `develop`, with passing tests. May still need a second review |
| **In review** | Written, in an open pull request, not on `develop` yet |
| **Planned** | Not started |

The rules say exactly what each feature must do. Dates are in the [Phase 1 delivery plan](phase-1-delivery-plan.md#milestones).

## Phase 1: prototype

### Spend ledger and references

| Feature | Rules | State |
|---------|-------|-------|
| Open a contract with its budget lines | SPD-001 to SPD-003, SPD-023, SPD-024 | Built |
| Event history that shows tampering, and a separate check of it | LED-009 to LED-012 | Built |
| Record orders, payments and reversals | SPD-005, SPD-007, SPD-010, SPD-012 | In review, [#5](https://github.com/Oliesta/acb-system/pull/5) |
| Issue an ACB reference for each entry | SPD-009 | In review, [#5](https://github.com/Oliesta/acb-system/pull/5) |
| Look up an ACB reference | SPD-014, DSC-009 | In review, [#5](https://github.com/Oliesta/acb-system/pull/5) |
| Mark entries that were recorded late | SPD-011 | Planned, [#7](https://github.com/Oliesta/acb-system/issues/7) |
| Move budget between lines | SPD-004 | Planned, [#8](https://github.com/Oliesta/acb-system/issues/8) |
| Funds in, and the unaccounted balance | SPD-006, SPD-016 | Planned, [#9](https://github.com/Oliesta/acb-system/issues/9) |
| Signed entries and contractor keys | SPD-013, SPD-021 | Planned. Needs a decision record first |
| Upload invoices and proof of payment | SPD-010 | Planned |
| Payroll totals and payslip references | SPD-017, SPD-018, SPD-022 | Planned |
| Payees confirm or dispute an entry | SPD-015, SPD-019 | Planned |
| Find all entries that name a company | SPD-020 | Planned |

### Portal

| Feature | Rules | State |
|---------|-------|-------|
| List of contracts, and a page with each contract's budget | SPD-001 | Built |
| Spending and what is left on each line | SPD-007, SPD-012 | In review, [#5](https://github.com/Oliesta/acb-system/pull/5) |
| Form where the contractor records entries | SPD-007, SPD-013 | Planned. Needs signed entries first |
| Flags F10 to F13, with their explanations | [Flags rules](../domains/flags/rules.md), DSC-005, DSC-007 | Planned |
| Public data as downloads | DSC-003 | Planned |

### Anchoring and public data

| Feature | Rules | State |
|---------|-------|-------|
| Anchor the history to Bitcoin, and publish the proofs | LED-001 to LED-008, DSC-006 | Planned |
| Western Cape award data, shown read-only | SRC-001 to SRC-004 | Planned |

## Later phases

| Feature | Rules | Phase |
|---------|-------|-------|
| Community site observations | [Evidence rules](../domains/evidence/rules.md) | 2 |
| Flags based on observations | [Flags rules](../domains/flags/rules.md) | 2 |
| Flags over public data, starting with F09, F02 and F04 | [Flags rules](../domains/flags/rules.md) | 3 |
| Bank feeds, PAIA request tracking and mobile apps | To be written | 4 |

## Keeping this up to date

- A pull request that changes what the system can do MUST update the state here.
- A new idea starts as an issue. It is added here once the coordinator (R01) agrees to it. A change to the Phase 1 scope is recorded in the [delivery plan](phase-1-delivery-plan.md#scope) first.
- Never write who is working on a feature.
