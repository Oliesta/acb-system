# Releasing

How finished work moves from `develop` to `main` ([ADR-015](../architecture/decision-records/ADR-015-branches-and-environments.md)). Only a maintainer releases.

## When

At each milestone in the [Phase 1 delivery plan](../project/phase-1-delivery-plan.md), and whenever `develop` holds something worth showing. Aim for at least once a month.

## Release

1. Check that all checks on `develop` pass, and try the change on staging once it exists.
2. Choose the version: `v0.<number>.0` for a normal release until the pilot, and `v0.<number>.<fix>` for a hotfix.
3. Open a pull request from `develop` to `main`, titled `Release v0.1.0`. List what changed, any new migrations, and any change that still needs a second review.
4. Merge with **Create a merge commit**. Never squash a release, because `develop` and `main` would then look different forever.
5. Tag the merge on `main`:

   ```bash
   git switch main
   git pull
   git tag --annotate v0.1.0 --message "v0.1.0"
   git push origin v0.1.0    # CHANGE: publishes the version
   ```

6. Deploy the tag to production once it exists.

## Hotfix

For a fault in production that cannot wait for the next release.

1. Create `hotfix/<name>` from `main`, in this repository. Fix the fault and add a test.
2. Open a pull request to `main`. Merge it with a merge commit, and tag it.
3. Open a second pull request from `main` to `develop` **the same day**. Otherwise the next release brings the fault back.

Report security faults privately first, as described in the [security policy](../../SECURITY.md). A hotfix branch is public as soon as it is pushed.

## Undo a release

Deploy the previous tag again. A migration cannot be undone this way, so each one MUST still work with the previous version of the application. Removing a column takes two releases: stop using it, then remove it.
