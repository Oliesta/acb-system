"use client";

import { useEffect, useState } from "react";
import { type ContractLedger as Ledger, rand, useApi } from "../api";
import { EntryDetails } from "../entry-details";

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
  if (ledger.state !== "ready") {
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
        <dt>Ordered or paid</dt>
        <dd>{rand(data.used)}</dd>
        <dt>Still available</dt>
        <dd>{rand(data.left)}</dd>
      </dl>
      <h2 id="lines">Budget lines</h2>
      <p>Amounts include VAT.</p>
      <table aria-labelledby="lines">
        <thead>
          <tr>
            <th scope="col">What it is for</th>
            <th scope="col" className="amount">
              Still available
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
              <td className="amount">
                {rand(line.left)}
                <span>of {rand(line.budget)}</span>
              </td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <th scope="row">Total</th>
            <td className="amount">
              {rand(data.left)}
              <span>of {rand(data.budget)}</span>
            </td>
          </tr>
        </tfoot>
      </table>
      <h2>Spending</h2>
      {data.entries.length === 0 ? (
        <p>No spending has been recorded yet.</p>
      ) : (
        <>
          <p>Newest first, as recorded by the contractor. Select an entry to see its details.</p>
          <ul className="entries">
            {data.entries.map((entry) => (
              <li key={entry.reference}>
                <details>
                  <summary>
                    {entry.description}, {rand(entry.total)}
                    <span>
                      {entry.stage === "Committed" ? "Ordered" : entry.stage}, {entry.payee.name}
                    </span>
                  </summary>
                  <EntryDetails entry={entry} />
                </details>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  );
}
