import type { NextConfig } from "next";

const config: NextConfig =
  process.env.NODE_ENV === "development"
    ? {
        // Stops the development server from adding an AGENTS.md file to the repository.
        agentRules: false,
        experimental: { agentUpgrade: false },
        allowedDevOrigins: ["127.0.0.1"],
        // Sends API calls to a backend on this computer, as nginx does elsewhere.
        rewrites: async () => [
          { source: "/api/:path*", destination: "http://127.0.0.1:8080/api/:path*" },
        ],
      }
    : {
        // Static files only: no Node.js server runs in public (ADR-013).
        output: "export",
      };

export default config;
