# Verification and local hooks

## Contents

1. [What runs and when](#what-runs-and-when)
2. [Verification rules](#verification-rules)
3. [Installing the hooks](#installing-the-hooks)
4. [What each hook does](#what-each-hook-does)
5. [verify.sh](#verifysh)
6. [Alternative with commitlint](#alternative-with-commitlint)
7. [Policy on --no-verify](#policy-on---no-verify)

## What runs and when

| Moment | What runs | Who runs it |
|---|---|---|
| Before every commit | `verify.sh --quick` (lint/typecheck) + security guards | `pre-commit` hook |
| When writing the message | Conventional Commits format | `commit-msg` hook |
| Before publishing | `verify.sh` (lint + typecheck + tests) and blocking pushes to `main`/`develop` | `pre-push` hook |
| Before opening the PR or calling the work done | `verify.sh --full` (+ build) and `check-branch.sh` | Whoever does the work (Claude included) |
| On every PR | Branch policy, secret scan and the project's CI | GitHub Actions |

Hooks are convenience and fast feedback; CI is the real barrier, because hooks can be skipped.

## Verification rules

- A commit with failing lint or tests is not made. Every commit must leave the project building and the tests green.
- Never call work done without having run `verify.sh --full`. If the project has no detectable lint, tests or build, say so explicitly: do not claim something "passed" that you did not run.
- When something fails, fix it. Do not resolve it by disabling lint rules, marking tests as `skip`, deleting tests or using `--no-verify`.
- Report the result honestly: what was run, what passed and what remained unverified.
- If the change alters behavior, include or update tests in the same PR (normally in their own commit within the 3-5).

## Installing the hooks

Hooks live versioned in the repo, in `.githooks/`, so the whole team uses the same ones.

Shortcut: `scripts/install-agents.sh --with-repo-files` copies the hooks, the Actions and the templates in one go (see `ai-tool-integration.md`). The manual steps remain valid:

```bash
# 1. On a chore/ branch (e.g. chore/add-git-hooks)
mkdir -p .githooks
for h in commit-msg pre-commit pre-push; do cp <skill>/assets/hooks/$h.sh .githooks/$h; done   # Git requires the name without an extension
cp <skill>/assets/hooks/verify.sh <skill>/assets/hooks/install-hooks.sh .githooks/

# 2. Activate them in your clone (everyone does it once after cloning)
bash .githooks/install-hooks.sh     # git config core.hooksPath .githooks

# 3. Commit the hooks like any other change
git add .githooks && git commit -m "chore(git): add commit, push and verification hooks"
```

Optional but recommended: install [gitleaks](https://github.com/gitleaks/gitleaks) for a more complete secret check than the basic one included.

So that people who clone do not forget to activate them, mention the step in the `README` or in `CONTRIBUTING.md`.

## What each hook does

**`commit-msg`**: requires `type(scope): description`, max 72 characters, no trailing period. It lets Git's own generated messages through (`Merge`, `Revert`, `fixup!`, `squash!`, `amend!`).

**`pre-commit`**:
1. Blocks direct commits on `main` and `develop`.
2. Blocks sensitive files (`.env`, `id_rsa`, `.p12`, `.jks`...). `.env.example` is allowed.
3. Blocks files over 5 MB (change it with `MAX_FILE_MB`; use Git LFS for large binaries).
4. Looks for credentials in what is about to be committed (gitleaks if installed; otherwise basic patterns).
5. Checks trailing whitespace and conflict markers.
6. Runs `verify.sh --quick`.

**`pre-push`**: blocks a direct push to `main`/`develop` and runs `verify.sh` (lint + tests).

Deliberate escapes, for exceptional cases:

| Variable | Effect |
|---|---|
| `ALLOW_PROTECTED_COMMIT=1` | Allows committing on `main`/`develop` (e.g. the first commit of a new repo) |
| `ALLOW_PROTECTED_PUSH=1` | Allows a direct push to `main`/`develop` |
| `ALLOW_LARGE_FILES=1` | Allows files over 5 MB |
| `SKIP_VERIFY=1` | Skips `verify.sh` |

## verify.sh

It detects the stack and runs whatever exists:

| Stack | Detects | lint (`--quick`) | test (standard) | build (`--full`) |
|---|---|---|---|---|
| Node | `package.json` | `lint`, `typecheck` scripts | `test` script | `build` script |
| Python | `pyproject.toml`, `pytest.ini`, `setup.cfg`, `requirements.txt` | `ruff check .` | `pytest -q` | — |
| Go | `go.mod` | `go vet ./...` | `go test ./...` | `go build ./...` |
| Rust | `Cargo.toml` | `cargo clippy -- -D warnings` | `cargo test` | `cargo build` |
| Make | `Makefile` (if no other stack) | `make lint` | `make test` | `make build` |

Node uses `pnpm`, `yarn` or `npm` according to the lockfile. If your project needs another command, define it and it replaces detection:

```bash
VERIFY_CMD="make ci" .githooks/verify.sh
```

To make it permanent, edit `verify.sh` or export `VERIFY_CMD` in your environment. If nothing is detected, the script warns and does not fail, so repos without tests are not blocked; in that case, say so when reporting the result.

## Alternative with commitlint

If the project already uses Node, it can replace the `commit-msg` hook with [commitlint](https://commitlint.js.org) plus husky:

```bash
npm install --save-dev @commitlint/cli @commitlint/config-conventional
echo "export default { extends: ['@commitlint/config-conventional'] };" > commitlint.config.js
```

The included hook needs no dependencies and validates the same format, so commitlint only adds value if you want extra rules (body length, allowed scopes, etc.). Do not use both at once.

## Policy on --no-verify

`git commit --no-verify` and `git push --no-verify` skip the hooks. They are used only with a concrete reason noted in the PR description. Claude does not use them on its own initiative: if a hook fails, fix the cause. If the reason is valid (for example, a confirmed false positive), ask the user's permission before skipping it.
