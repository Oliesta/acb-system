"use client";

import { type ContractSummary, rand, useApi } from "./api";

export function ContractList() {
  const contracts = useApi<ContractSummary[]>("/api/contracts");

  if (contracts.state === "loading") return <p role="status">Checking the ledger...</p>;
  if (contracts.state !== "ready") {
    return <p role="status">The ledger cannot be reached right now. Please try again later.</p>;
  }
  return (
    <>
      <p role="status">The ledger is available.</p>
      <h2>Contracts</h2>
      {contracts.data.length === 0 ? (
        <p>No contract has an open spend ledger yet.</p>
      ) : (
        <ul className="contracts">
          {contracts.data.map((contract) => (
            <li key={contract.code}>
              <a href={`/contract?code=${contract.code}`}>{contract.title}</a>
              <span>
                {contract.code}, awarded for {rand(contract.awardValue)}
              </span>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
