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

Shows a contract's budget and lines (SPD-001).

```json
{
  "code": "STD01",
  "title": "Example Village Stadium",
  "publicBody": "Example Local Municipality",
  "contractor": "Example Construction (Pty) Ltd",
  "openedAt": "2027-01-04T08:00:00Z",
  "budget": "10000000.00",
  "lines": [
    {"name": "Land and site preparation", "covers": "Grading, excavation, levelling", "budget": "500000.00"}
  ]
}
```

| Status | When |
|--------|------|
| 200 | The ledger exists |
| 404 | No ledger is open for this code. It does not mean that the contract does not exist (SRC-009) |
