# Agent workflow: detailed procedure

`SKILL.md` holds the short version. This file holds the detail: what to inspect, what to do in each situation, and how to behave when several agents share a repository.

## Contents

1. [Read the repository's own conventions first](#1-read-the-repositorys-own-conventions-first)
2. [Before touching files](#2-before-touching-files)
3. [While working](#3-while-working)
4. [Before publishing: confirm](#4-before-publishing-confirm)
5. [Evidence rule](#5-evidence-rule)
6. [Permissions](#6-permissions)
7. [Writing the PR body](#7-writing-the-pr-body)
8. [Several agents on one repository](#8-several-agents-on-one-repository)

## 1. Read the repository's own conventions first

Before staging, committing or naming a branch, look at what the repository already enforces:

```bash
git status --short
git branch --show-current
git remote -v
git log --format='%h %s' -n 30
```

Then look for:

- **Commit rules:** `commitlint.config.*`, `.husky/`, `lefthook.yml`, `.pre-commit-config.yaml`, workspace files (`pnpm-workspace.yaml`, `package.json` workspaces).
- **PR rules:** `.github/pull_request_template.md`, `CODEOWNERS`, issue templates.
- **Written guidance:** `CONTRIBUTING.md`, `AGENTS.md`, `CLAUDE.md`, `.github/instructions/*`.
- **Branch rules:** the default branch, and protection rules if `gh` is available.

**Precedence, from strongest to weakest:**

1. Configuration the repository **enforces** (a hook or linter that rejects the commit, branch protection, required checks).
2. Written guidance in the repository.
3. This standard, which fills whatever the first two leave open.

When something enforced contradicts this standard, follow the enforced rule for that point and say so in one line. Do not try to migrate the repository to this standard unless the user asks. Typical cases:

| Situation | What to do |
|---|---|
| commitlint requires scopes, or forbids `chore` | Use the scopes and the allowed types |
| The repo is trunk-based and has no `develop` | Say so, work from the default branch, and offer to adopt the model on a `chore/*` branch; do not create `develop` silently |
| The repo already has a PR template | Use it; add this standard's checklist items that are missing |
| The history uses another language for messages | Follow the history |
| Monorepo with package scopes | Use one scope per package; still aim for 3-5 commits per branch |

## 2. Before touching files

- If you are on `main`/`develop`, or on a branch whose type does not match the change, create the right branch from the updated base **before editing**. Say which type you chose and why, in one line.
- If there are uncommitted changes that are not yours, do not mix them with the new work. Report them and propose how to separate them.
- Ask only when the ambiguity is real, for example whether a fix is a `bugfix` or a `hotfix` depending on whether production is already affected.
- If the project has no `.githooks/` and no equivalent, offer to install the hooks once.

## 3. While working

**Commit plan.** Group paths into logical units (preparation, implementation, tests, docs) and commit them one at a time. In a monorepo, group by package or workspace and by behavior, not by every small file.

**Staging.** Use exact paths or `git add -p`. Do not run broad staging commands until every changed path is understood. Stop and ask before committing:

- secrets, credentials, `.env` files, keys, certificates or copied production data;
- logs, dumps, screenshots, archives, scratch files or generated reports;
- planning documents, handoff notes or temporary markdown created only to work on the task;
- unrelated files, editor metadata, or lockfile churn without a dependency change;
- changes the user had already staged on purpose.

**When a hook fails.** Read the output, fix the underlying cause (not the symptom), restage only the affected files, and retry the same commit. Do not bypass the hook.

- If a formatter hook modified files, inspect `git diff` and `git diff --cached`, confirm it touched nothing unrelated, restage only the intended files, and retry.
- Amend only when the fix belongs to the last commit and the branch is not shared. Otherwise make a focused `fixup!` commit and absorb it with `git rebase -i --autosquash` before the PR, so the history stays at 3-5 commits.
- Avoid vague messages such as "fix lint".

**Push once.** Do not push after every small fix: each push can retrigger CI, review bots and reviewer notifications. Gather the full state of the blockers, agree on a plan, finish the fixes locally, commit, prepare any replies or body updates, then push once.

## 4. Before publishing: confirm

Before the first push of a branch, show the user:

- the branch name and its base;
- the commit list (`git log --oneline origin/<base>..HEAD`) and the commit count;
- the verification you ran, with its output (see the evidence rule);
- the size of the change and the linked issue;
- the draft PR title and body.

Then ask for confirmation. If the tool has a structured-question facility, use it; otherwise ask in plain text. Offer two choices, with the first one as the recommended default:

1. Push and open a draft PR.
2. Change the commit plan or the PR text.

Skip the confirmation only when the user already approved this exact plan, or explicitly told you to proceed without asking.

After confirmation:

```bash
git fetch origin
git rebase origin/<base>
git push -u origin HEAD
gh pr create --draft --base <base> --head "$(git branch --show-current)" --title "<title>" --body-file <file>
```

- Open PRs as **draft** by default; mark them ready only when checks pass and the description is final.
- If `gh` is unavailable, push anyway and print the PR title, body and the URL that `git push` emits, so the user can open it by hand.
- If a PR already exists for the branch, update it instead of creating a duplicate.

## 5. Evidence rule

Never write "tested", "verified", "passes" or "works" without the output of the command that shows it. Quote the relevant lines of the output. If you did not run something, say that you did not run it. If the project has nothing to run, say so.

## 6. Permissions

- Loading this skill, or reading `AGENTS.md`, grants **no permission** to push, merge, tag or delete remote branches. Only an explicit request from the user does.
- Narrower instructions win: "local only", "draft only", "do not touch other PRs".
- Merging, or enabling auto-merge, needs explicit authorization that names the PRs involved. A PR being ready does not authorize merging it.
- Production operations (deploys, migrations) need their own explicit authorization.
- A delegated agent inherits only the authority its parent actually received and passed on. When a decision falls outside that, it asks its parent before interrupting the user.

## 7. Writing the PR body

Keep it short and reviewer-facing:

- Start with the issue link (`Closes #123` or `Refs #123`).
- **What changed**: a brief summary of the code, UI or API changes and their blast radius.
- **Why**: only when the reason cannot be recovered from the code. Do not restate what changed.
- **Verification**: concrete things a reviewer can check by hand ("opened the order page and confirmed the new badge appears"). Do not list routine hygiene commands such as the lint or test runs; CI shows those.
- Include real screenshots, recordings or command output only if you captured them from this branch. Never invent preview output.
- Remove every template hint and HTML comment before publishing.

## 8. Several agents on one repository

When more than one agent (or an agent and a person) works in the same repository at the same time:

- **One branch and one working tree per agent.** Never share a working tree. Create a separate one per task:

  ```bash
  git fetch origin
  git worktree add -b feature/123-login-oauth ../myrepo-login origin/develop
  ```

  Remove it when done: `git worktree remove ../myrepo-login`, and `git worktree prune` for stale entries.
- **One owner per branch.** Do not commit to another agent's branch, and do not rewrite a branch you do not own.
- **Split by area.** Avoid two agents editing the same files in parallel. If it cannot be avoided, integrate through PRs, in dependency order.
- **Stacked work.** Base the second PR on the first PR's branch, and after the first one merges, rebase the second onto the base branch and change its target.
- **Handoff.** Leave a short untracked note: what is done, what is pending, the branch, the commands to resume. Keep it out of commits unless it is a deliverable.
- **Integration is the owner's job.** Conflicts between agents' branches are resolved by whoever integrates, after reading the intent of each change, never by picking `--ours` or `--theirs` blindly.
- **Authority does not spread.** One agent's permission to push does not extend to the others.
