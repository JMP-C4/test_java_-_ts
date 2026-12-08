# Branch model: full flows

## Contents

1. [Overview](#overview)
2. [feature, bugfix, chore, docs](#feature-bugfix-chore-docs)
3. [release](#release)
4. [hotfix](#hotfix)
5. [Syncing a branch with its base](#syncing-a-branch-with-its-base)
6. [Versioning and tags](#versioning-and-tags)
7. [Branch protection on GitHub](#branch-protection-on-github)
8. [Common mistakes](#common-mistakes)

## Overview

```
main      ●─────────────────●───────────────●──────────  (every ● carries a vX.Y.Z tag)
           \               / \             /
hotfix      \             /   ●──●────────●
             \           /
release       \    ●──●─●
               \  /
develop   ●─●───●●───●──●─────●────●───●────────────
           \   /  \  /      /
feature     ●─●    ●●      ●─●
```

`develop` accumulates the work for the next version. When it is ready, `release/X.Y.Z` is cut, stabilized and taken to `main`. Urgent production fixes branch from `main` as `hotfix/*` and are also returned to `develop`.

## feature, bugfix, chore, docs

All four follow the same flow; only the purpose changes (see the table in `SKILL.md`). All branch from `develop` and return to `develop`.

```bash
# 1. Create the branch from an up-to-date develop
git fetch origin
git switch -c feature/123-login-oauth origin/develop

# 2. Work in small, frequent commits (they will be curated later)
git add -p
git commit -m "feat(auth): add oauth client"

# 3. Keep the branch current (rebase, not merge)
git fetch origin
git rebase origin/develop

# 4. Before the PR: curate the history down to 3-5 commits
git log --oneline origin/develop..HEAD
git rebase -i origin/develop

# 5. Publish (force-with-lease if it was already published and history was rewritten)
git push -u origin feature/123-login-oauth
git push --force-with-lease          # only after rewriting history

# 6. Open a PR into develop, merge method: Rebase and merge
# 7. After the merge, delete the branch (remote and local)
git switch develop && git pull
git branch -d feature/123-login-oauth
```

Differences to keep in mind:

- **bugfix**: fixes something broken in `develop` that is not in production. If the bug already affects production and is urgent, it is a `hotfix`. Include a test that reproduces the bug.
- **chore**: must not change visible behavior. If it does, it is a `feature` or `bugfix`.
- **docs**: documentation only (README, guides, API comments). If a code change requires a docs update, the docs go in the same branch as the code, not in a separate `docs/*`.

## release

Cut it when `develop` holds the content of the version. Only these enter the branch: version bump, changelog, stabilization bugfixes and release docs. **No new features.** Pending features wait for the next version in `develop`.

```bash
# 1. Cut from develop
git fetch origin
git switch -c release/1.4.0 origin/develop

# 2. The release's own commits (these are the ones that count for the 3-5)
git commit -am "chore(release): bump version to 1.4.0"
git commit -am "docs: update CHANGELOG for 1.4.0"
git commit -am "fix(ui): fix truncated text in banner"

git push -u origin release/1.4.0

# 3. PR release/1.4.0 → main, method: Merge commit (--no-ff). Requires green CI.

# 4. After the merge, tag main
git switch main && git pull
git tag -a v1.4.0 -m "Release 1.4.0"
git push origin v1.4.0

# 5. Back-merge: PR release/1.4.0 → develop (merge commit)
#    so develop receives the fixes made during stabilization.
#    Delete the release branch afterwards.
```

The branch's own commits are counted against `develop` because the `release` branch inherits all the work already integrated; what matters for review is what was added after the cut.

## hotfix

Urgent production fix. It branches from `main`, not `develop`, so it does not drag unreleased work along.

```bash
# 1. Create from main
git fetch origin
git switch -c hotfix/null-session origin/main

# 2. Fix + regression test (usually 1-3 commits; see the note below)
git commit -m "fix(session): handle null session when renewing token"
git commit -m "test(session): add regression test"
git commit -m "chore(release): bump version to 1.4.1"

git push -u origin hotfix/null-session

# 3. PR hotfix → main, method: Merge commit (--no-ff)

# 4. Patch tag on main
git switch main && git pull
git tag -a v1.4.1 -m "Hotfix 1.4.1: null session"
git push origin v1.4.1

# 5. Back-merge: PR hotfix/null-session → develop (merge commit).
#    If a release/* is open, the hotfix must go to that branch TOO.
```

Having 1 to 3 commits in a hotfix is normal: urgency calls for minimal changes. Being below the range is fine, but the regression test is never skipped. Commits below the range need no justification.

## Syncing a branch with its base

Prefer rebase over merge to keep history linear:

```bash
git fetch origin
git rebase origin/develop      # hotfix: origin/main
# on conflicts: resolve, git add <files>, git rebase --continue
# if it gets messy: git rebase --abort
```

If the branch was already published and other people use it, warn them before rewriting it and publish with `git push --force-with-lease`. On personal branches there is no problem.

## Versioning and tags

SemVer `MAJOR.MINOR.PATCH`:

- `MAJOR`: incompatible changes (a commit with `!` or `BREAKING CHANGE:`).
- `MINOR`: new backward-compatible functionality (`feat`).
- `PATCH`: fixes (`fix`, hotfix).

Every merge into `main` carries an annotated tag `vX.Y.Z` (`git tag -a`), published with `git push origin vX.Y.Z`. Annotated tags, not lightweight ones: they store author, date and message.

## Branch protection on GitHub

Configure in **Settings → Rules → Rulesets** (or Branch protection rules) for `main` and `develop`:

| Rule | `main` | `develop` |
|---|---|---|
| Require a Pull Request before merging | Yes | Yes |
| Required approvals | 2 (or 1 on small teams) | 1 |
| Dismiss approvals when new commits are pushed | Yes | Yes |
| Require status checks (CI + `Branch policy`) | Yes | Yes |
| Require the branch to be up to date before merging | Yes | Yes |
| Require conversation resolution | Yes | Yes |
| Block force-push and deletion | Yes | Yes |
| Apply to administrators | Yes | Yes |
| Require linear history | **No** (uses merge commits) | **Yes** (uses rebase) |
| Allowed merge methods | Merge commit only | Rebase and merge only |

Per-branch "allowed merge methods" are defined in a Ruleset (the *Require a pull request → Allowed merge methods* rule). Also, in **Settings → General → Pull Requests** enable *Automatically delete head branches* so branches are removed after the merge.

A `CODEOWNERS` file is also recommended so PRs automatically request review from the right people.

## Common mistakes

- Committing directly to `develop` or `main` "just this once".
- Making a hotfix from `develop`: it drags unreleased work into production.
- Forgetting the back-merge into `develop` after a hotfix or release: the bug reappears in the next version.
- Forgetting the tag on `main`, or creating lightweight tags without a message.
- Merging `develop` into the feature instead of rebasing: it fills history with merge commits.
- Squash-merging into `develop`: it erases the curation of 3-5 commits.
- Letting branches live for weeks: conflicts grow and review becomes unmanageable. Split the work.
- Using `git push --force` without `--lease`: it can overwrite other people's work.
