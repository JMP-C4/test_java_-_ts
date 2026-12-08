## Summary

<!-- What changes and why, in 2-4 lines -->

## Related issue or ticket

<!-- Required in feature/*, bugfix/* and hotfix/*. Examples: "Closes #123", "Refs PROJ-45" -->
Closes #

## Type of change

<!-- Check one; it must match the branch prefix -->
- [ ] `feature/*`: new functionality
- [ ] `bugfix/*`: bug fix
- [ ] `chore/*`: maintenance
- [ ] `docs/*`: documentation
- [ ] `release/*`: release preparation
- [ ] `hotfix/*`: urgent production fix

## How to test

<!-- Concrete things the reviewer can check by hand (what to open, click or call, and what to expect). Do not list routine lint/test runs; CI shows those. Real screenshots or output only. -->

## Checklist

**Branches and commits**
- [ ] The branch comes from the right base (`develop`, or `main` for a hotfix) and targets the right branch
- [ ] It has 3 to 5 commits of its own, or the justification is filled in below
- [ ] Commits follow Conventional Commits and there are no `wip`, `fixup!` or `squash!` commits
- [ ] The branch is up to date with its base (rebased, no merge commits of the base)

**Quality and security**
- [ ] Lint, tests and build pass locally (`.githooks/verify.sh --full`) and CI is green
- [ ] Includes tests for what changes
- [ ] I reviewed the diff: no secrets, credentials, `.env`, debug files or large files
- [ ] Documentation and CHANGELOG are updated where relevant

**Size and scope**
- [ ] The PR has a single purpose and changes about 400 lines or fewer (if not, I explain why below)
- [ ] It is open as a draft until checks pass and the description is final

<!-- Only for release/* and hotfix/* -->
- [ ] Tag `vX.Y.Z` planned after the merge
- [ ] Back-merge into `develop` (and into the open `release/*`, if any) planned

## Commit justification

<!-- FILL IN ONLY IF THE BRANCH HAS MORE THAN 5 COMMITS. With 5 or fewer, delete this section. -->

**Reason:**
**Why it cannot be reduced:**
**How to read them:**

## Size justification

<!-- FILL IN ONLY IF THE PR EXCEEDS ~400 LINES (lockfiles excluded). Otherwise, delete this section. -->
