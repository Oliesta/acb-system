import type { Metadata } from "next";
import { ReferenceLookup } from "./reference-lookup";

export const metadata: Metadata = { title: "Check a reference | ACB System" };

export default function ReferencePage() {
  return (
    <main>
      <p>
        <a href="/">All contracts</a>
      </p>
      <h1>Check a reference</h1>
      <p>An ACB reference is printed on the order or invoice. Compare what you see here with the paper.</p>
      <ReferenceLookup />
      <p className="notice">
        This is an early prototype. Every project, supplier and amount shown here is invented.
      </p>
    </main>
  );
}
