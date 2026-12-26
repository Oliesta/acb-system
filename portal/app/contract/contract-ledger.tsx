"use client";

import { useEffect, useState } from "react";
import { type ContractLedger as Ledger, rand, useApi } from "../api";

export function ContractLedger() {
  // The page is a static file, so the code is only known in the browser.
  const [path, setPath] = useState<string | null>(null);
  useEffect(() => {
    const code = new URLSearchParams(window.location.search).get("code") ?? "";
    setPath(`/api/contracts/${encodeURIComponent(code || "none")}/ledger`);
  }, []);
  const ledger = useApi<Ledger>(path);

  if (ledger.state === "loading") return <p role="status">Loading the contract...</p>;
  if (ledger.state === "missing") {
    return (
      <p role="status">
        We have no spend ledger for this contract code. The contract may still exist elsewhere.
      </p>
    );
  }
  if (ledger.state === "failed") {
    return <p role="status">The ledger cannot be reached right now. Please try again later.</p>;
  }

  const { data } = ledger;
  return (
    <>
      <h1>{data.title}</h1>
      <dl>
        <dt>Contract code</dt>
        <dd>{data.code}</dd>
        <dt>Awarded by</dt>
        <dd>{data.publicBody}</dd>
        <dt>Contractor</dt>
        <dd>{data.contractor}</dd>
        <dt>Total budget</dt>
        <dd>{rand(data.budget)}</dd>
      </dl>
      <h2 id="lines">Budget lines</h2>
      <p>Amounts include VAT. No spending has been recorded yet.</p>
      <table aria-labelledby="lines">
        <thead>
          <tr>
            <th scope="col">What it is for</th>
            <th scope="col" className="amount">
              Budget
            </th>
          </tr>
        </thead>
        <tbody>
          {data.lines.map((line) => (
            <tr key={line.name}>
              <th scope="row">
                {line.name}
                <span>{line.covers}</span>
              </th>
              <td className="amount">{rand(line.budget)}</td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <th scope="row">Total</th>
            <td className="amount">{rand(data.budget)}</td>
          </tr>
        </tfoot>
      </table>
    </>
  );
}
