import type { Metadata } from "next";
import { ContractLedger } from "./contract-ledger";

export const metadata: Metadata = { title: "Contract budget | ACB System" };

export default function ContractPage() {
  return (
    <main>
      <p>
        <a href="/">All contracts</a>
      </p>
      <ContractLedger />
      <p className="notice">
        This is an early prototype. Every project, supplier and amount shown here is invented.
      </p>
    </main>
  );
}
