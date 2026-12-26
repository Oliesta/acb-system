# Environments

Every environment runs the same code and differs only by settings and secrets (STK-019). See [ADR-015](../../architecture/decision-records/ADR-015-branches-and-environments.md).

| Environment | Branch | Purpose | Data | Status |
|-------------|--------|---------|------|--------|
| [Local](local.md) | Your own branch | Build and try a change | Invented | Ready |
| Automated checks | Every pull request | Prove a change works, then disappear | Invented | Ready |
| Staging | `develop` | Try finished work together before release | Invented (STK-021) | Not hosted yet |
| Production | `main` | What the public sees | Invented until Phase 2 | Not hosted yet |

Staging and production each get a guide here when they are set up, before anyone uses them.

## What differs

| Setting | Local | Staging | Production |
|---------|-------|---------|------------|
| Passwords | Your own `.env` | Its own | Its own |
| Example stadium (`demo` profile) | On | On | On for the prototype. Off before any real contract |
| Reachable from | Your computer only | Invited testers | Everyone |
| Anchored to Bitcoin | No | To be decided with WP06 | Yes |

## Before hosting

- Hosting needs an account holder, a server and a domain name ([ADR-014](../../architecture/decision-records/ADR-014-portable-hosting.md)).
- Production is needed for the prototype demonstration on 26 March 2027. The 31 January core demo can run on staging.
- Deployments start by hand. They SHOULD be automated once both environments have run for a month without problems.
- Before go-live, the [runbook](../runbook.md) MUST cover backup, restore, rollback and monitoring for that environment.
