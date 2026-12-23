"use client";

import { useEffect, useState } from "react";

type Status = { ledger: string; events: number };

export function LedgerStatus() {
  const [message, setMessage] = useState("Checking the ledger...");

  useEffect(() => {
    const controller = new AbortController();
    fetch("/api/status", { signal: controller.signal })
      .then((response) => {
        if (!response.ok) throw new Error(`Status ${response.status}`);
        return response.json() as Promise<Status>;
      })
      .then((status) =>
        setMessage(`The ledger is available. Events recorded: ${status.events}.`),
      )
      .catch(() => {
        if (!controller.signal.aborted) {
          setMessage("The ledger cannot be reached right now. Please try again later.");
        }
      });
    return () => controller.abort();
  }, []);

  return (
    <p className="status" role="status">
      {message}
    </p>
  );
}
