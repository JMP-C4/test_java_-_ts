<!-- github-best-practices:start -->
# Git and GitHub Workflow (mandatory)

These rules apply to **every change** made in this repository (AI agents and people), even when the task never mentions Git. If a `github-best-practices` skill is available, load it: it holds the detailed flows, templates and scripts.

## Branches

- `main`: production. `develop`: integration. Never commit directly to either.
- `feature/*`, `bugfix/*`, `chore/*`, `docs/*`: branch from `develop` and merge back into `develop`.
- `release/X.Y.Z`: branches from `develop`, goes to `main` with tag `vX.Y.Z`, then returns to `develop`.
- `hotfix/*`: branches from `main`, goes to `main` with a patch tag, then returns to `develop`.
- Lowercase kebab-case names: `feature/123-login-oauth`.

## Before editing

1. Read the repository's own conventions first (commitlint, hooks, PR template, CONTRIBUTING). What the repo enforces wins over these rules; say so in one line if they conflict.
2. Check `git status` and the current branch.
3. If you are on `main`/`develop`, or on a branch whose type does not match the change, create the right branch from the updated base before touching any file.

## Commits

- **3 to 5 commits** per branch before the PR. More than 5 only with a written justification in the PR; otherwise clean up with `git rebase -i` or split into several PRs.
- Conventional Commits: `type(scope): description in imperative mood` (`feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `build`, `ci`, `perf`, `style`, `revert`).
- One commit per logical unit (refactor, implementation, tests, docs). Every commit builds and passes the tests.
- No `wip`, `fixup!` or `squash!` commits in the PR. Sync with `git rebase`, not by merging the base.

## Security

- Never commit secrets: `.env`, tokens, passwords, private keys or credentials. Use environment variables and a `.env.example` with empty values.
- Review `git diff --staged` before every commit. Stage exact paths; do not run `git add .` blindly.
- If a credential reached a commit or was published: report it, rotate it immediately, and only then clean the history. Deleting the commit is not enough.
- Do not commit large binaries (over 5 MB), build output or installed dependencies.

## Verification

- Run `.githooks/verify.sh --quick` before every commit and `.githooks/verify.sh --full` before calling the work done (lint, tests and build). Never declare something finished if it fails, and never say it passes without the command output.
- Install the hooks once per clone: `bash .githooks/install-hooks.sh`. Do not use `--no-verify` unless the user explicitly asks.

## Pull Requests

- One PR = one purpose, up to ~400 lines (lockfiles excluded). If it is larger, split it.
- Always link an issue or ticket (`Closes #123`) in feature, bugfix and hotfix PRs. Open PRs as drafts.
- Use `.github/pull_request_template.md` and fill in the justifications when there are more than 5 commits or more than ~400 lines.

## When finished

- Validate with `bash .github/scripts/check-branch.sh --target <target>` and fix what it reports.
- Summarize: branch, type, PR target, commit count, size, linked issue and next step.

## Limits

- Loading these rules or the skill is not permission to push, merge, tag or delete remote branches; only an explicit user request is.
- Before the first push, show the branch, commits, check output and draft PR text, and ask for confirmation.
- Push once per batch of fixes, not after each one.
- Do not commit unless asked; in that case, propose the commit plan.
- Merge into `develop`: Rebase and merge. Merge into `main`: merge commit with a tag.

## Several agents on one repository

- One branch and one working tree (`git worktree`) per agent. Never commit to another agent's branch or rewrite one you do not own.
- Authority does not spread: one agent's permission to push does not extend to the others.
<!-- github-best-practices:end -->
