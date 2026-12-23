import type { NextConfig } from "next";

// Static files only: no Node.js server runs in public (ADR-013).
const config: NextConfig = {
  output: "export",
  poweredByHeader: false,
};

export default config;
