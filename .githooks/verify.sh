#!/usr/bin/env bash
# verify.sh — lint, tests and build for the project, detecting the stack.
#
#   verify.sh --quick   lint / typecheck only (pre-commit)
#   verify.sh           lint + typecheck + tests (pre-push)
#   verify.sh --full    all of the above + build (before opening the PR or calling the work done)
#
# Variables:
#   VERIFY_CMD="make ci"  custom command; replaces automatic detection
#   SKIP_VERIFY=1         skips verification (use only with a reason)

set -uo pipefail
MODE=standard
for a in "$@"; do
  case "$a" in --quick) MODE=quick ;; --full) MODE=full ;; esac
done

cd "$(git rev-parse --show-toplevel 2>/dev/null || pwd)"
[[ "${SKIP_VERIFY:-0}" == "1" ]] && { echo "verify: skipped (SKIP_VERIFY=1)"; exit 0; }
if [[ -n "${VERIFY_CMD:-}" ]]; then
  echo "▶ verify: $VERIFY_CMD"; bash -c "$VERIFY_CMD"; exit $?
fi

STEPS=()
add() { STEPS+=("$1|$2"); }
has_npm_script() { grep -qE "\"$1\"[[:space:]]*:" package.json 2>/dev/null; }
has_make_target() { grep -qE "^$1:" Makefile 2>/dev/null; }

# Node
if [[ -f package.json ]]; then
  if   [[ -f pnpm-lock.yaml ]]; then PM="pnpm run"
  elif [[ -f yarn.lock ]];      then PM="yarn run"
  else PM="npm run"; fi
  has_npm_script lint      && add lint      "$PM lint"
  has_npm_script typecheck && add typecheck "$PM typecheck"
  [[ $MODE != quick ]] && has_npm_script test  && add test  "$PM test"
  [[ $MODE == full  ]] && has_npm_script build && add build "$PM build"
fi
# Python
if [[ -f pyproject.toml || -f pytest.ini || -f setup.cfg || -f requirements.txt ]]; then
  command -v ruff >/dev/null 2>&1 && add lint "ruff check ."
  [[ $MODE != quick ]] && command -v pytest >/dev/null 2>&1 && add test "pytest -q"
fi
# Go
if [[ -f go.mod ]]; then
  add lint "go vet ./..."
  [[ $MODE != quick ]] && add test "go test ./..."
  [[ $MODE == full  ]] && add build "go build ./..."
fi
# Rust
if [[ -f Cargo.toml ]]; then
  cargo clippy --version >/dev/null 2>&1 && add lint "cargo clippy -- -D warnings"
  [[ $MODE != quick ]] && add test "cargo test"
  [[ $MODE == full  ]] && add build "cargo build"
fi
# Makefile (only if no other stack was detected)
if [[ ${#STEPS[@]} -eq 0 && -f Makefile ]]; then
  has_make_target lint && add lint "make lint"
  [[ $MODE != quick ]] && has_make_target test  && add test  "make test"
  [[ $MODE == full  ]] && has_make_target build && add build "make build"
fi
# Monorepo subprojects (frontend + backend)
if [[ ${#STEPS[@]} -eq 0 ]]; then
  if [[ -f frontend/package.json ]]; then
    grep -qE "\"check\"[[:space:]]*:" frontend/package.json 2>/dev/null && add frontend-check "npm --prefix frontend run check"
    [[ $MODE == full ]] && grep -qE "\"build\"[[:space:]]*:" frontend/package.json 2>/dev/null && add frontend-build "npm --prefix frontend run build"
  fi
  if [[ -f backend/pom.xml && -x backend/mvnw ]]; then
    [[ $MODE != quick ]] && add backend-test "(cd backend && ./mvnw test ${MVN_ARGS:-})"
  fi
fi

if [[ ${#STEPS[@]} -eq 0 ]]; then
  echo "⚠ verify: no lint/tests/build detected. Set VERIFY_CMD or add scripts (lint, test, build)." >&2
  exit 0
fi

FAILED=()
for s in "${STEPS[@]}"; do
  name="${s%%|*}"; cmd="${s#*|}"
  echo "▶ $name: $cmd"
  bash -c "$cmd" || FAILED+=("$name")
done

if [[ ${#FAILED[@]} -gt 0 ]]; then
  echo "✘ verify failed in: ${FAILED[*]}" >&2
  exit 1
fi
echo "✔ verify OK ($MODE)"
