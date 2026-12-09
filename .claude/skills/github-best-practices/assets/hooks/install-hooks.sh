#!/usr/bin/env bash
# install-hooks.sh — activates the hooks versioned in .githooks/ for this clone.
# Everyone on the team runs it once after cloning:  bash .githooks/install-hooks.sh
set -euo pipefail
ROOT=$(git rev-parse --show-toplevel)
cd "$ROOT"
[[ -d .githooks ]] || { echo "No .githooks/ directory in $ROOT" >&2; exit 1; }
chmod +x .githooks/* 2>/dev/null || true
git config core.hooksPath .githooks
echo "✔ Hooks activated (core.hooksPath = .githooks)"
echo "  commit-msg: Conventional Commits | pre-commit: branches, secrets, large files, lint"
echo "  pre-push:   no push to main/develop, lint + tests"
command -v gitleaks >/dev/null 2>&1 || echo "⚠ gitleaks is not installed: a basic secret check is used instead (installing it is recommended)."
