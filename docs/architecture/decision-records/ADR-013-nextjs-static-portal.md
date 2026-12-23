# ADR-013: Build the portal in Next.js as static files
Status: Accepted
Date: 2026-12-23
Owner: @Oliesta

## Context
The portal has public pages, a reference lookup, a dispute form and a contractor form. Many visitors will use low-cost phones and pay for data. [ADR-010](ADR-010-protect-contributor-identities.md) forbids tracking visitors.

## Decision
Use Next.js with TypeScript, exported as static files that call the backend API. Node.js 24 is needed only to build, not to run the site.

- Contract pages are built from published data and rebuilt when contracts change, so shared links show a proper preview, for example on WhatsApp.
- Live figures, lookups and disputes are fetched from the backend.
- All rules and checks stay in the backend. Server actions and Next.js API routes are not used.

## Alternatives
- Next.js with its own server: always fresh pages, but adds a second public server to run, secure and keep free of visitor logs.
- React with Vite: simpler, but shared links show no contract details.
- Pages rendered by FastAPI with little JavaScript: lightest for visitors and a strong option. Rejected for now because the technical lead and likely volunteers know React and Next.js.

## Consequences
- Easier: static files are cheap to host and easy to mirror if the platform is attacked or taken down.
- Harder: pages must be rebuilt when contracts are added, and page size needs watching.

## Rules
- STK-007: The first load of a public page MUST be under 200 KB compressed, excluding images. (Proposed.)
- STK-008: Public pages MUST NOT load scripts, fonts, maps or images from third parties, because those reveal visitors to them (PRV-010).
- STK-009: Public pages MUST meet WCAG 2.2 level AA and work at 360 pixels wide.

## Review Trigger
Trial users find pages slow on a low-cost phone, or a rebuild takes longer than 10 minutes.

## References
- Documentation: [Disclosure rules](../../domains/disclosure/rules.md)
- Tests: `portal/scripts/check-export.mjs` (STK-007, STK-008). STK-009 has no automated test yet
