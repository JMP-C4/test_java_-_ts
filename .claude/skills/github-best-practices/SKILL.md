---
name: github-best-practices
description: MANDATORY, top-priority standard for working in any Git/GitHub repository. Defines the branch model (main, develop, feature/*, bugfix/*, chore/*, docs/*, release/*, hotfix/*) and the rule of 3 to 5 commits per branch before merging into develop or main (more only when justified). ALWAYS apply it, even if the user never mentions Git, whenever you are about to create, edit, delete or refactor project files, implement features, fix bugs, update dependencies or docs, make commits, create branches, prepare Pull Requests, releases or hotfixes. Also use it for questions about branching, Git Flow, branch names, commit messages, merge, rebase, squash, history cleanup, versioning, tags, secrets, git hooks, PR size or several agents sharing a repo. It overrides default habits (committing on the active branch, one giant commit). Also triggers on ramas, commits, flujo de Git.
compatibility: Requires git and bash for scripts/ and the hooks; gh (GitHub CLI) is optional. Works with any tool compatible with the Agent Skills format and with AGENTS.md (OpenCode, Kimi Code, Antigravity, Kiro, Claude Code, Codex, Cursor, among others).
metadata:
  version: "1.1.0"
---

# Git and GitHub best practices

Keep history readable, every Pull Request easy to review and `main` always deployable: a branch model with a clear purpose, and a **curated** history of 3 to 5 commits per branch.

Reply in the user's language. Commit messages and branch names follow the language already used in the repository; with no history, use English.

## How to apply it

This standard governs **every change in a project with a repository**, even when the user never mentions Git ("add validation to the form" already implies a branch and commits). It overrides default habits (working on whatever branch is active, one giant commit, free-form messages).

**The repository's own enforced conventions win** (commitlint, rejecting hooks, branch protection, PR template). This standard fills what they leave open. If they conflict, follow the enforced rule, say so in one line, and do not migrate the repo unless asked. Details: `references/agent-workflow.md` §1.

**1. Before editing**
- Read the repo's conventions, then run `git status` and `git branch --show-current`.
- On `main`/`develop`, or on a branch of the wrong type: create the right branch from the updated base **before editing** (`develop`; `main` only for a hotfix). State the type and why in one line.
- Do not mix uncommitted changes that are not yours into the new work.
- Ask only when the ambiguity is real (for example `bugfix` or `hotfix`).

**2. While working**
- Group the work into logical units that end in 3-5 commits: preparation, implementation, tests, docs.
- Conventional Commits. Each commit builds and passes the tests.
- Before each commit: review `git diff --staged`, stage exact paths (no blind `git add .`), run `.githooks/verify.sh --quick`.
- One purpose per branch. No `wip`, unresolved `fixup!` or merge commits of the base: sync with rebase.
- If it grows past 5 commits or a reasonable scope, stop and decide: curate, justify, or split into another PR.

**3. When finished**
- Run `.githooks/verify.sh --full` and `scripts/check-branch.sh --target <target>`; fix what they report.
- Before the first push, show the user the branch, commit list, check output, size, linked issue and draft PR text, and ask for confirmation. Open PRs as **draft**. (`references/agent-workflow.md` §4)
- Close with a brief summary: branch, type, target, commit count, size, linked issue, next step.

## Limits

- Loading this skill is **not permission** to push, merge, tag or delete remote branches. Only an explicit user request is. Narrower instructions ("local only", "draft only") win.
- Do not commit unless asked; leave the proposed commit plan instead. (Creating a local branch is part of the flow.)
- Never commit directly to `main` or `develop`. If the user insists, warn once about the reason, then follow their decision.
- Force-push only with `--force-with-lease`, never on `main`/`develop`.
- Never use `--no-verify`, disable lint or tests, or delete tests to make something pass. Fix the cause; if a hook gives a confirmed false positive, ask before skipping it.
- Never say "tested", "passes" or "works" without the command output; if you did not run it, say so.
- Push once per batch of fixes, not after each one.
- Never commit, read aloud or repeat secrets. If one leaked, **rotate it first**. (`references/security-and-secrets.md`)
- No repository access (a chat without tools): deliver the branch name, the commit plan and the commands.

## Branch model

| Branch | Branches from | Merges into | Purpose | Example |
|---|---|---|---|---|
| `main` | — | — | Production. Every merge is a tagged version. | `main` |
| `develop` | `main` | — | Integration of the next version. Green CI. | `develop` |
| `feature/*` | `develop` | `develop` | New functionality | `feature/123-login-oauth` |
| `bugfix/*` | `develop` | `develop` | Non-urgent bug in development | `bugfix/456-crash-on-save` |
| `chore/*` | `develop` | `develop` | Maintenance, no behavior change | `chore/update-eslint` |
| `docs/*` | `develop` | `develop` | Documentation only | `docs/install-guide` |
| `release/*` | `develop` | `main`, then `develop` | Stabilize a version. No new features. | `release/1.4.0` |
| `hotfix/*` | `main` | `main`, then `develop` | Urgent production fix | `hotfix/null-session` |

- Everything arrives through a Pull Request. `feature`, `bugfix`, `chore` and `docs` **never** go directly to `main`; urgent production work is a `hotfix`.
- Choose the type by purpose: new behavior (`feature`), fix (`bugfix`/`hotfix`), maintenance (`chore`), docs only (`docs`).
- Short-lived branches; delete after merge.
- Names: `<type>/<optional-id>-<short-description>`, lowercase kebab-case, at most 60 characters. Releases: `release/X.Y.Z`.

## The 3 to 5 commit rule

Before the PR into `develop` (or `main`), the branch has **3 to 5 commits of its own** relative to its base (`develop`, or `main` for `hotfix`). Fewer than 3 usually means a lumped commit or missing tests/docs; more than 5 usually means noise (wip, typo fixes, "review fixes").

- **How:** commit small while working, then curate with `git rebase -i` (fixup/squash/reword) into logical units: refactor, implementation, tests, docs.
- **Fewer than 3:** fine for a small atomic change (a docs typo, a one-line hotfix with its test). Mention it; do not invent commits.
- **More than 5:** only with a written justification in the PR description (template in `assets/pull_request_template.md`). Otherwise reduce with rebase or split into several PRs. Valid and invalid reasons: `references/commits-3-to-5.md`.

## Commit messages

Conventional Commits: `type(optional scope): description in imperative mood`, subject up to ~72 characters, no trailing period. Types: `feat fix docs style refactor perf test build ci chore revert`; `!` before the colon marks a breaking change. Usual mapping: `feature`→`feat`, `bugfix`/`hotfix`→`fix`, `docs`→`docs`, `chore`→`chore`/`build`/`ci`/`refactor`.

## Merge strategy

Curated commits must reach `develop` intact, so no squash by default.

| Integration | GitHub method |
|---|---|
| `feature`/`bugfix`/`chore`/`docs` → `develop` | Rebase and merge |
| `release/*` or `hotfix/*` → `main` | Merge commit (`--no-ff`) + tag `vX.Y.Z` |
| `release/*` or `hotfix/*` → `develop` (back-merge) | Merge commit |

Keep branches current with `git rebase origin/develop`, not by merging `develop` into them.

## Where to look

| When | Read |
|---|---|
| Starting work, release, hotfix, branch protection | `references/branching-model.md` |
| "I have N commits", cleaning history, more than 5 commits | `references/commits-3-to-5.md` |
| Detailed procedure: repo conventions, confirm before push, hook failures, PR body, permissions, several agents | `references/agent-workflow.md` |
| Secrets, leaks, `.gitignore` | `references/security-and-secrets.md` |
| Lint, tests, build, git hooks, `--no-verify` | `references/verification-and-hooks.md` |
| PR size, splitting a PR, linking issues, labels | `references/pr-size-and-traceability.md` |
| Installing for other AI tools, checking it loaded | `references/ai-tool-integration.md` |

Ready-made files: `assets/pull_request_template.md`, `assets/hooks/` (copied to `.githooks/`, the first three without `.sh`), `assets/branch-policy.yml` and `assets/secret-scan.yml` (Actions), `assets/gitignore-security.txt`, `assets/ISSUE_TEMPLATE/`, `assets/AGENTS.md` (always-on rules) and `assets/CLAUDE.md` (imports `AGENTS.md`).

## Automatic validation

```bash
bash scripts/check-branch.sh                      # current branch
bash scripts/check-branch.sh feature/123-login --target develop
```

It checks branch name, PR target, commit count, Conventional Commits format, temporary commits (`wip`, `fixup!`, `squash!`), merge commits, how far behind the base it is, change size (warning above 400 lines) and secrets in the diff. Exit codes: `0` ok, `1` hard error (name, target, temporary commits, secrets), `2` more than 5 commits (needs justification). Without repository access, apply the same rules by hand.

## Other AI tools

This skill follows the open Agent Skills format and its essential rules live in an `AGENTS.md` that almost every tool reads (OpenCode, Kimi Code, Antigravity, Kiro, Claude Code, Codex, Cursor, Gemini CLI, Copilot, Windsurf and others). `scripts/`, `references/` and `assets/` paths are relative to the skill folder.

To install it in a project use `scripts/install-agents.sh`: run `--dry-run` first, show the user what it will do, then run it for real. By default it installs `AGENTS.md` and the skill for OpenCode, Kimi, Antigravity, Claude Code and Kiro; `--tools` adds others, `--with-repo-files` adds hooks, Actions and templates, `--global` installs only the skill in the user directory. It never commits or changes Git configuration.

Rules guide the model but do not force it. Git hooks and CI do not depend on the AI, so keep them. Paths per tool and how to check it loaded: `references/ai-tool-integration.md`. When several agents share a repository: `references/agent-workflow.md` §8.
