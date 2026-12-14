# The 3 to 5 commit rule

## Contents

1. [What is counted](#what-is-counted)
2. [What makes a good commit](#what-makes-a-good-commit)
3. [Example histories of 3, 4 and 5 commits](#example-histories-of-3-4-and-5-commits)
4. [How to curate history with rebase](#how-to-curate-history-with-rebase)
5. [When more than 5 commits are allowed](#when-more-than-5-commits-are-allowed)
6. [When it is NOT valid](#when-it-is-not-valid)
7. [When to split into several PRs](#when-to-split-into-several-prs)

## What is counted

The **branch's own commits** relative to its base, not counting merge commits:

```bash
git rev-list --count --no-merges origin/develop..HEAD   # feature, bugfix, chore, docs, release
git rev-list --count --no-merges origin/main..HEAD      # hotfix
```

## What makes a good commit

A commit tells one complete idea. Quick test:

- It builds and passes the tests on its own (it can be reverted without breaking anything).
- Its subject can be explained in one line without using "and" ("add validation **and** change the logo" are two commits).
- It has no noise: no commented-out code, no debug files, no unrelated formatting changes.

Message: `type(scope): description in imperative mood`. The body, if any, explains **why** (the diff already says what).

## Example histories of 3, 4 and 5 commits

**3 commits: small change** (`bugfix/456-crash-on-save`)

```
fix(editor): avoid null when saving an empty document
test(editor): cover saving an empty document
docs(editor): document behavior with an empty document
```

**4 commits: standard feature** (`feature/123-login-oauth`)

```
refactor(auth): extract identity provider interface
feat(auth): add oauth2 login
test(auth): cover login and callback flow
docs(auth): document oauth configuration
```

**5 commits: multi-layer feature** (`feature/210-export-reports`)

```
feat(db): add table and migration for exported reports
feat(api): expose POST /reports/export endpoint
feat(ui): add export button and dialog
test(reports): cover export in api and ui
docs(reports): document export formats
```

For `chore/*` and `docs/*` the history tends to be shorter and mechanical:

```
chore(deps): update eslint to 9.x
chore(lint): adjust rules for the new version
chore(ci): update node version in the workflow
```

## How to curate history with rebase

While developing, make small commits without worrying about the count. Before the PR:

```bash
# 0. Temporary local backup (not published)
git branch tmp-backup

# 1. See what is there
git log --oneline origin/develop..HEAD

# 2. Interactive rebase onto the base
git rebase -i origin/develop
```

In the editor, reorder and mark each commit:

```
pick   a1b2c3 feat(auth): add oauth2 login
fixup  d4e5f6 wip
fixup  789abc fix typo
pick   def012 test(auth): cover login flow
reword 345678 docs: auth      # to rewrite the message
```

- `pick`: keep as is.
- `fixup`: absorb into the previous commit, discarding its message (ideal for wip and typos).
- `squash`: absorb, keeping and combining the messages.
- `reword`: keep the content but edit the message.
- `drop`: remove the commit.

Shortcut for corrections: while working, `git commit --fixup <sha>` and at the end `git rebase -i --autosquash origin/develop` places them automatically.

To **split** a large commit: mark it `edit`, then `git reset HEAD^`, and make commits in parts with `git add -p`.

Once curated: `git push --force-with-lease`. If something went wrong, return with `git reset --hard tmp-backup`. When everything is fine, delete the backup (`git branch -D tmp-backup`).

**During PR review:** if the reviewer asks for changes, you can push `fixup!` commits so they see what changed since their last read, and run `--autosquash` once approved, right before the merge.

## When more than 5 commits are allowed

When every extra commit provides a reversible, understandable step, and merging them would make the change harder to review or revert. Acceptable justifications:

| Situation | Why it is valid |
|---|---|
| Large refactor or migration in steps | Each step leaves the system working; a single one can be reverted |
| Change across several layers (DB migration, backend, frontend, infra) | Each layer is a logical unit with its own test |
| Major dependency upgrade with adaptations | Separates the bump from the fixes it forces |
| Release with several stabilization bugfixes | Each fix is independent and traceable |
| Backport or cherry-pick of several fixes | Each commit keeps its origin |
| Security change that needs separate steps for audit | Traceability required |

## When it is NOT valid

These cases do not justify going over 5; they are fixed with rebase:

- Commits like `wip`, `fix`, `stuff`, `test`, `asdf`.
- Typo or formatting corrections to the PR itself.
- "Address review comments" or "code review changes".
- Debug commits (`console.log`, prints) and their later removal.
- "Merge develop into feature": replace it with a rebase.
- A commit and its revert inside the same branch.

"I was too lazy to clean up" does not count as a justification either.

### Justification template (goes in the PR description)

```
## Commit justification (N commits)

**Reason:** <category from the table above>
**Why it cannot be reduced:** <what would be lost by squashing: reversibility, review, traceability>
**How to read them:** <suggested order, 1 line per group of commits>
```

Example:

```
## Commit justification (8 commits)

**Reason:** stepwise migration (multi-layer change)
**Why it cannot be reduced:** each commit leaves the app working; if the data step fails in production, only that commit is reverted.
**How to read them:** 1-2 DB schema (additive), 3-4 dual write in the backend, 5-6 read from the new table, 7-8 cleanup of the old table.
```

## When to split into several PRs

If you need to justify more than 5 commits **and** the PR also exceeds ~400 changed lines or touches unrelated areas, it is probably two or three PRs. Splitting is usually better than justifying:

- First the preparatory refactor (PR 1), then the feature (PR 2).
- Backend first, interface afterwards, behind a *feature flag* if needed.
- Dependency updates apart from the functional change.

Each resulting PR again respects the 3 to 5 commit range.
