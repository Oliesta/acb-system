import { LedgerStatus } from "./ledger-status";

export default function Home() {
  return (
    <main>
      <h1>ACB System</h1>
      <p>See how public tender money is spent, line by line.</p>
      <LedgerStatus />
      <p className="notice">
        This is an early prototype. Every project, supplier and amount shown here is invented.
      </p>
    </main>
  );
}
