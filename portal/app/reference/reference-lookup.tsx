"use client";

import { useEffect, useState } from "react";
import { type FoundReference, useApi } from "../api";
import { EntryDetails } from "../entry-details";

export function ReferenceLookup() {
  // The page is a static file, so the reference is only known in the browser.
  const [typed, setTyped] = useState("");
  useEffect(() => {
    setTyped((new URLSearchParams(window.location.search).get("ref") ?? "").trim());
  }, []);

  return (
    <>
      <form action="/reference" method="get" key={typed}>
        <label htmlFor="ref">ACB reference</label>
        <input
          id="ref"
          name="ref"
          defaultValue={typed}
          placeholder="ACB-2026-STD01-000001-E"
          autoComplete="off"
          autoCapitalize="characters"
          spellCheck={false}
          maxLength={40}
          required
        />
        <button type="submit">Check</button>
      </form>
      {typed && <Result typed={typed} />}
    </>
  );
}

function Result({ typed }: { typed: string }) {
  const found = useApi<FoundReference>(`/api/references/${encodeURIComponent(typed)}`);

  switch (found.state) {
    case "loading":
      return <p role="status">Checking the reference...</p>;
    case "invalid":
      return (
        <p role="status">
          This looks mistyped. Please compare it with the paper, one character at a time.
        </p>
      );
    case "missing":
      return (
        <p role="status">
          This reference was never issued. If it is printed on an invoice, ask the supplier where it
          came from.
        </p>
      );
    case "failed":
      return <p role="status">The ledger cannot be reached right now. Please try again later.</p>;
    case "ready":
      return (
        <section aria-labelledby="result">
          <h2 id="result">{found.data.entry.description}</h2>
          <p>
            For <a href={`/contract?code=${found.data.contract}`}>{found.data.contractTitle}</a>
          </p>
          <EntryDetails entry={found.data.entry} />
        </section>
      );
  }
}
