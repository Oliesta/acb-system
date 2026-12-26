// Types and helpers for the public API. See docs/api/specification.md.
import { useEffect, useState } from "react";

export type ContractSummary = { code: string; title: string; awardValue: string };

export type ContractLedger = {
  code: string;
  title: string;
  publicBody: string;
  contractor: string;
  openedAt: string;
  budget: string;
  lines: { name: string; covers: string; budget: string }[];
};

export type Loaded<T> =
  | { state: "loading" }
  | { state: "ready"; data: T }
  | { state: "missing" }
  | { state: "failed" };

/** Loads from the backend. Pass null while the address is not known yet. */
export function useApi<T>(path: string | null): Loaded<T> {
  const [result, setResult] = useState<Loaded<T>>({ state: "loading" });

  useEffect(() => {
    if (path === null) return;
    const controller = new AbortController();
    setResult({ state: "loading" });
    fetch(path, { signal: controller.signal })
      .then(async (response): Promise<Loaded<T>> => {
        if (response.status === 404) return { state: "missing" };
        if (!response.ok) return { state: "failed" };
        return { state: "ready", data: (await response.json()) as T };
      })
      .catch((): Loaded<T> => ({ state: "failed" }))
      .then((next) => {
        if (!controller.signal.aborted) setResult(next);
      });
    return () => controller.abort();
  }, [path]);

  return result;
}

/** "2500000.00" becomes "R2,500,000.00". Works on the text, so nothing is rounded (STK-002). */
export function rand(amount: string): string {
  const [whole, cents] = amount.replace("-", "").split(".");
  const sign = amount.startsWith("-") ? "-" : "";
  return `${sign}R${whole.replace(/\B(?=(\d{3})+$)/g, ",")}.${cents}`;
}
