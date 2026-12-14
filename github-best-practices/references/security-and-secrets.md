# Security and secrets

## Contents

1. [Base rule](#base-rule)
2. [What counts as a secret](#what-counts-as-a-secret)
3. [How to handle them properly](#how-to-handle-them-properly)
4. [Before every commit](#before-every-commit)
5. [Layers of defense](#layers-of-defense)
6. [If a secret leaked](#if-a-secret-leaked)
7. [False positives](#false-positives)
8. [Claude's conduct](#claudes-conduct)

## Base rule

A secret that enters Git must be considered compromised. Even if it is deleted in the next commit, it remains in the history, in clones and in forks. That is why prevention comes first, and rotation is the only real fix when something leaks.

## What counts as a secret

Passwords, API or access tokens (GitHub, Slack, AWS, Stripe, etc.), private keys (`.pem`, `id_rsa`, `.p12`, `.jks`), connection strings with credentials, `.env` files, service-account credentials (`credentials.json`), sensitive Terraform variables (`*.tfvars`) and any personal data that must not be public.

## How to handle them properly

- Use environment variables and a local `.env` file ignored by Git. Version only `.env.example` with the keys and empty values.
- In CI, use **GitHub Secrets** (Settings → Secrets and variables → Actions). Never write them in the workflow.
- In production, a secrets manager (your cloud's, Vault, etc.).
- Add the block from `assets/gitignore-security.txt` to `.gitignore` from the project's first commit.
- If a sensitive file was already versioned, `.gitignore` is not enough: `git rm --cached <file>` and then commit the removal.

## Before every commit

- Review `git status` (it includes untracked files) and `git diff --staged`.
- Avoid `git add .` and `git add -A` blindly. Prefer explicit paths or `git add -p`.
- Check for `console.log`/debug prints with real data, internal URLs or personal data.

## Layers of defense

No layer is enough on its own; together they cover for each other:

| Layer | Where | What it does |
|---|---|---|
| `.gitignore` | Repo | Prevents sensitive files from being added by accident |
| `pre-commit` hook | Local (`assets/hooks/`) | Blocks sensitive files, large files and known credentials (uses gitleaks if installed) |
| `check-branch.sh` | Local and CI | Reviews the branch's whole diff: sensitive files and credential patterns |
| `secret-scan.yml` | CI (`assets/`) | gitleaks on every PR and every push to `main`/`develop` |
| Secret scanning + Push protection | GitHub (Settings → Code security) | Blocks the push before the secret reaches the remote |

Local hooks can be skipped (`--no-verify`); that is why the CI and GitHub layers are the final barrier. Mark `Branch policy` and `Secret scan` as required checks in the rules for `main` and `develop`.

## If a secret leaked

Order matters. The urgent thing is to invalidate the credential, not to clean the history.

1. **Revoke or rotate the credential now**, before anything else.
2. **Assess whether it was used:** check the affected service's access logs since it was committed.
3. **If the commit is only local** (not published): fix it with `git commit --amend` or `git rebase -i` and carry on.
4. **If it was already published:** the rotation in step 1 is the fix. Cleaning history (`git filter-repo` or BFG Repo-Cleaner) is optional and secondary, because it does not remove copies in clones, forks or caches. If you do it, coordinate with the team: everyone must clone again.
5. **Notify** the team or the security owner.
6. **Prevent:** add the rule to `.gitignore` or to the gitleaks configuration so it does not happen again.

## False positives

- gitleaks: add a `gitleaks:allow` comment on the line, or define an allowlist in `.gitleaks.toml`.
- `check-branch.sh`: generic patterns (`password = "..."`) only warn, they do not error. Known token patterns and private keys are errors: if it is an example value, use a clearly fake value that does not match the real format.
- Test values: use obvious placeholders (`test-token-not-real`) and never real or "temporary" credentials.

## Claude's conduct

- Do not read the contents of `.env` or credential files unless essential, and never repeat their values in replies, commits, PRs, issues or logs.
- If you need a new environment variable, add the key to `.env.example` with an empty value and tell the user what they must configure.
- If the user pastes a secret in the chat, recommend rotating it and do not copy it into any file.
- If you detect a secret in a commit or diff, stop, report it before continuing, and propose the steps from the section above.
