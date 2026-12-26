# API Specification

Public, read-only and without accounts. Money is text in Rand with 2 decimal places, for example `"190000.00"`.

## GET /api/status

Shows whether the ledger can be read.

```json
{"ledger":"available","events":1}
```

## GET /api/contracts

Lists every contract with an open spend ledger, in order of contract code.

```json
[{"code":"STD01","title":"Example Village Stadium","awardValue":"10000000.00"}]
```

## GET /api/contracts/{code}/ledger

Shows a contract's budget, lines (SPD-001) and every spend entry (SPD-007), newest first.

```json
{
  "code": "STD01",
  "title": "Example Village Stadium",
  "publicBody": "Example Local Municipality",
  "contractor": "Example Construction (Pty) Ltd",
  "openedAt": "2027-01-04T08:00:00Z",
  "budget": "10000000.00",
  "used": "190000.00",
  "left": "9810000.00",
  "lines": [
    {
      "name": "Construction materials",
      "covers": "Steel, concrete, masonry, roofing, insulation",
      "contingency": false,
      "budget": "2500000.00",
      "used": "190000.00",
      "left": "2310000.00"
    }
  ],
  "entries": [
    {
      "reference": "ACB-2026-STD01-000001-E",
      "stage": "Paid",
      "line": "Construction materials",
      "payee": {"name": "Example Building Supplies (Pty) Ltd", "registrationNumber": "2015/000001/07"},
      "description": "Cement, 50 kg bags",
      "date": "2026-12-01",
      "total": "190000.00",
      "vat": "24782.61",
      "quantity": "2000",
      "unitPrice": "95.00",
      "contingencyUse": null,
      "paidOn": "2026-12-08",
      "proofOfPaymentHash": "<64 hexadecimal characters>",
      "reversalReason": null
    }
  ]
}
```

`used` counts entries that are Committed or Paid. Reversed entries stay in the list but do not count. `stage` is `Committed`, `Paid` or `Reversed`.

| Status | When |
|--------|------|
| 200 | The ledger exists |
| 404 | No ledger is open for this code. It does not mean that the contract does not exist (SRC-009) |

## GET /api/references/{reference}

Looks up one ACB reference (SPD-014). Capital letters and outer spaces do not matter.

```json
{
  "contract": "STD01",
  "contractTitle": "Example Village Stadium",
  "entry": {"reference": "ACB-2026-STD01-000001-E", "stage": "Paid"}
}
```

`entry` has the same fields as an entry in the ledger above.

| Status | When |
|--------|------|
| 200 | The reference was issued |
| 400 | It is not a valid ACB reference, usually because of a typing error |
| 404 | It is valid, but was never issued |
