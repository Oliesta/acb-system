# ADR-013: Build the portal in React as static files
Status: Proposed
Date: 2026-12-23
Owner: @Oliesta

## Context
The portal has public pages, a reference lookup, a dispute form and a contractor form. Many visitors will use low-cost phones and pay for data. [ADR-010](ADR-010-protect-contributor-identities.md) forbids tracking visitors.

## Decision
Use React with TypeScript, built with Vite into static files that call the backend API. Node.js 24 is needed only to build, not to run the site.

## Alternatives
- Next.js: gives faster first pages and better link previews, but adds a second server to run, secure and keep free of visitor logs.
- Pages rendered by FastAPI with little JavaScript: lightest for visitors and a strong option. Rejected for now because the technical lead and likely volunteers know React.

## Consequences
- Easier: static files are cheap to host and easy to mirror if the platform is attacked or taken down.
- Harder: search engines and link previews see less of each page, and page size needs watching.

## Rules
- STK-007: The first load of a public page MUST be under 200 KB compressed, excluding images. (Proposed.)
- STK-008: Public pages MUST NOT load scripts, fonts, maps or images from third parties, because those reveal visitors to them (PRV-010).
- STK-009: Public pages MUST meet WCAG 2.2 level AA and work at 360 pixels wide.

## Review Trigger
Trial users find pages slow on a low-cost phone, or sharing previews become important for reach.

## References
- Documentation: [Disclosure rules](../../domains/disclosure/rules.md)
- Tests or validation: none yet
