# Pull Request size and traceability

## Contents

1. [Size](#size)
2. [How to split a large PR](#how-to-split-a-large-pr)
3. [Traceability](#traceability)
4. [Labels](#labels)
5. [Issue templates](#issue-templates)
6. [Claude's conduct](#claudes-conduct)

## Size

A PR has **a single purpose** and changes **up to ~400 lines** (added + deleted), not counting lockfiles or generated code. Beyond that, review quality drops: the reviewer gets tired, approves superficially and mistakes slip through.

Measure it like this:

```bash
git diff --shortstat origin/develop...HEAD -- . ':(exclude)package-lock.json' ':(exclude)yarn.lock' ':(exclude)pnpm-lock.yaml'
```

`check-branch.sh` already computes it and warns (without blocking) when the limit is exceeded; adjust it with `--max-lines`.

**Acceptable exceptions**, always with the "Size justification" section in the PR:

- Mass renames or file moves.
- Generated code or mechanical migrations.
- Automatic reformatting applied to the whole project (ideally in its own PR, without mixing logic).
- Removal of dead code.

"It was hard to split" is not a justification by itself; it can almost always be done.

## How to split a large PR

The large branch becomes several chained PRs; each respects the 3 to 5 commit range. Strategies (see also `commits-3-to-5.md`):

- **Preparation first:** the refactor that makes the change easier goes in a separate PR, with no behavior change.
- **By layers:** database schema → backend → interface, each layer in its own PR (behind a *feature flag* if the intermediate result must not be visible).
- **By vertical slice:** a minimal slice that works end to end, then the following ones.
- **Mechanical apart:** renames, formatting and dependency updates separated from logic.
- **Tests and docs:** split only if they are very large; in general they travel with the code they cover.

Mechanics with Git:

```bash
# Starting from feature/210-export-reports with too much content:
git switch -c feature/210-export-reports-db origin/develop
git cherry-pick <data-layer-commits>      # PR 1
git switch -c feature/210-export-reports-api feature/210-export-reports-db
git cherry-pick <api-commits>             # PR 2, stacked on PR 1
```

While PR 1 is not merged, PR 2 targets its branch; after PR 1 is merged, rebase PR 2 onto `develop` and change its target.

## Traceability

Every change must be traceable to the reason it exists.

- **PR:** on `feature/*`, `bugfix/*` and `hotfix/*` the title or description links an issue (`Closes #123`) or a ticket (`PROJ-45`). The `branch-policy.yml` Action requires it; on `chore/*`, `docs/*` and `release/*` it is optional.
- **Branch:** include the number when there is one: `feature/123-login-oauth`.
- **Commits:** the link goes in the PR; in commits it is optional. If you add it, use a footer (`Refs #123`) on the commit that completes the work, not on all of them.

GitHub keywords that link (and close) issues: `close`, `closes`, `closed`, `fix`, `fixes`, `fixed`, `resolve`, `resolves`, `resolved`. `Refs #123` links without closing.

**Beware of auto-closing:** GitHub only closes the issue when the PR is merged into the repository's **default branch**. If the default branch is `main`, a PR into `develop` with `Closes #123` will not close the issue. Options:

1. Set `develop` as the default branch (simplest for this flow).
2. Use `Refs #123` in PRs into `develop` and list `Closes #123 Closes #124 ...` in the release PR into `main`.
3. Close the issues by hand or with an automation on merge.

## Labels

Align labels with the branch types to filter and to generate release notes:

```bash
gh label create feature         --color 0E8A16 --description "New functionality"        --force
gh label create bug             --color D73A4A --description "Something is broken"      --force
gh label create hotfix          --color B60205 --description "Urgent in production"     --force
gh label create chore           --color C5DEF5 --description "Maintenance"              --force
gh label create docs            --color 0075CA --description "Documentation"            --force
gh label create release         --color 5319E7 --description "Release preparation"      --force
gh label create breaking-change --color E99695 --description "Incompatible change"      --force
```

## Issue templates

`assets/ISSUE_TEMPLATE/bug.yml` and `feature.yml` are copied to `.github/ISSUE_TEMPLATE/`. The bug form asks whether it affects production, which decides whether it is handled as a `hotfix` (from `main`) or a `bugfix` (from `develop`). The PR template (`assets/pull_request_template.md`) already includes the `Closes #` field.

## Claude's conduct

- When preparing a PR description, fill in the issue field. **If you do not know the number, ask; never invent one.**
- Before opening or proposing a PR, measure the size with `check-branch.sh`. If it exceeds ~400 lines, propose how to split it before going on.
- Keep one purpose per branch: if an unrelated fix appears midway, note it and propose a separate branch instead of mixing it in.
