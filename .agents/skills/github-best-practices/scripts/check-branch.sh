#!/usr/bin/env bash
# check-branch.sh — validates a branch against the Git/GitHub standard.
#
# Checks:
#   1. Branch name (main, develop, feature/*, bugfix/*, chore/*, docs/*, release/X.Y.Z, hotfix/*)
#   2. Allowed PR target (optional, with --target)
#   3. Number of the branch's own commits (standard: 3 to 5)
#   4. Conventional Commits format and temporary commits (wip, fixup!, squash!)
#   5. Merge commits inside the branch and how far behind the base it is
#   6. Size of the change (modified lines, lockfiles excluded)
#   7. Secrets: sensitive files (.env, keys) and credential patterns in the diff
#
# Usage:
#   check-branch.sh [branch] [--head <ref>] [--base <base-branch>] [--target <target-branch>]
#                   [--min 3] [--max 5] [--max-lines 400]
#
# Exit codes:
#   0  all good (warnings are possible)
#   1  hard error: invalid name/target, temporary commits left in, or secrets
#   2  more commits than the maximum: needs a justification in the PR description

set -uo pipefail

MIN=3
MAX=5
MAXLINES=400
BRANCH=""
HEAD_REF=""
BASE=""
TARGET=""

usage() { sed -n '2,24p' "$0" | sed 's/^# \{0,1\}//'; }

while [[ $# -gt 0 ]]; do
  case "$1" in
    --head)   HEAD_REF="$2"; shift 2 ;;
    --base)   BASE="$2"; shift 2 ;;
    --target) TARGET="$2"; shift 2 ;;
    --min)    MIN="$2"; shift 2 ;;
    --max)    MAX="$2"; shift 2 ;;
    --max-lines) MAXLINES="$2"; shift 2 ;;
    -h|--help) usage; exit 0 ;;
    -*) echo "Unknown option: $1" >&2; exit 1 ;;
    *)  BRANCH="$1"; shift ;;
  esac
done

if [[ -t 1 ]]; then R=$'\033[31m'; Y=$'\033[33m'; G=$'\033[32m'; N=$'\033[0m'; else R=""; Y=""; G=""; N=""; fi
ok()   { echo "${G}✔${N} $*"; }
warn() { echo "${Y}⚠${N} $*"; }
err()  { echo "${R}✘${N} $*"; ERRORS=$((ERRORS + 1)); }
ERRORS=0

git rev-parse --git-dir >/dev/null 2>&1 || { echo "You are not inside a Git repository." >&2; exit 1; }

BRANCH="${BRANCH:-$(git rev-parse --abbrev-ref HEAD)}"
if [[ -z "$HEAD_REF" ]]; then
  if git rev-parse --verify --quiet "$BRANCH" >/dev/null; then HEAD_REF="$BRANCH"; else HEAD_REF="HEAD"; fi
fi

echo "Branch: $BRANCH"

# ---------- 1. Branch name ----------
KEBAB='[a-z0-9][a-z0-9._-]*'
TYPE=""
case "$BRANCH" in
  main|develop)
    ok "Protected branch ($BRANCH): no direct commits, changes only arrive through Pull Requests."
    exit 0 ;;
  release/*)
    TYPE="release"
    [[ "$BRANCH" =~ ^release/v?[0-9]+\.[0-9]+\.[0-9]+(-[a-z0-9.]+)?$ ]] \
      && ok "Valid name (release with SemVer)" \
      || err "Invalid name: use release/X.Y.Z (e.g. release/1.4.0)" ;;
  feature/*|bugfix/*|chore/*|docs/*|hotfix/*)
    TYPE="${BRANCH%%/*}"
    if [[ "$BRANCH" =~ ^(feature|bugfix|chore|docs|hotfix)/$KEBAB$ ]] && [[ ${#BRANCH} -le 60 ]]; then
      ok "Valid name ($TYPE/*)"
    else
      err "Invalid name: use $TYPE/<optional-id>-<kebab-case-description> (lowercase, no spaces, max 60 characters)"
    fi ;;
  *)
    err "Prefix not allowed. Use: feature/ bugfix/ chore/ docs/ release/ hotfix/"
    echo; echo "Result: $ERRORS error(s)."; exit 1 ;;
esac

# ---------- 2. PR target ----------
if [[ -n "$TARGET" ]]; then
  case "$TYPE" in
    feature|bugfix|chore|docs)
      [[ "$TARGET" == "develop" ]] && ok "Valid target: develop" \
        || err "$TYPE/* only merges into develop (current target: $TARGET)" ;;
    release|hotfix)
      [[ "$TARGET" == "main" || "$TARGET" == "develop" ]] && ok "Valid target: $TARGET" \
        || err "$TYPE/* merges into main (and then develop). Current target: $TARGET" ;;
  esac
fi

# ---------- 3. Base for counting commits ----------
# hotfix branches from main; everything else from develop (release included: its own
# commits are the ones added AFTER cutting the branch from develop).
if [[ -z "$BASE" ]]; then
  [[ "$TYPE" == "hotfix" ]] && BASE="main" || BASE="develop"
fi
BASE_REF=""
for cand in "origin/$BASE" "$BASE"; do
  if git rev-parse --verify --quiet "$cand" >/dev/null; then BASE_REF="$cand"; break; fi
done
if [[ -z "$BASE_REF" ]]; then
  warn "Base branch '$BASE' not found (neither local nor origin). Skipping the commit count."
  echo; [[ $ERRORS -gt 0 ]] && { echo "Result: $ERRORS error(s)."; exit 1; }; exit 0
fi

COUNT=$(git rev-list --count --no-merges "$BASE_REF..$HEAD_REF")
BEHIND=$(git rev-list --count "$HEAD_REF..$BASE_REF")
MERGES=$(git rev-list --count --merges "$BASE_REF..$HEAD_REF")

echo "Comparison base: $BASE_REF  |  own commits: $COUNT"
NEEDS_JUSTIFICATION=0
if   [[ "$COUNT" -eq 0 ]]; then
  warn "The branch has no commits of its own relative to $BASE_REF."
elif [[ "$COUNT" -lt "$MIN" ]]; then
  warn "$COUNT commit(s), below the standard ($MIN-$MAX). Acceptable for a small, atomic change; otherwise check that tests and docs are included."
elif [[ "$COUNT" -le "$MAX" ]]; then
  ok "Commit count within the standard ($MIN-$MAX)"
else
  NEEDS_JUSTIFICATION=1
  warn "$COUNT commits (standard max: $MAX). Reduce them with an interactive rebase or justify them in the PR."
fi

# ---------- 4. Commit quality ----------
CC='^(feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert)(\([a-z0-9._/-]+\))?!?: .{1,72}$'
while IFS=$'\t' read -r sha subject; do
  [[ -z "$sha" ]] && continue
  if [[ "$subject" =~ ^([Ww][Ii][Pp]|fixup!|squash!) ]]; then
    err "$sha temporary commit not cleaned up: \"$subject\""
  elif ! [[ "$subject" =~ $CC ]]; then
    warn "$sha does not follow Conventional Commits: \"$subject\""
  fi
done < <(git log --no-merges --format='%h%x09%s' "$BASE_REF..$HEAD_REF")

# ---------- 5. Clean history ----------
[[ "$MERGES" -gt 0 ]] && warn "The branch contains $MERGES merge commit(s). Sync with 'git rebase $BASE_REF' instead of merging the base."
[[ "$BEHIND" -gt 0 ]] && warn "The branch is $BEHIND commit(s) behind $BASE_REF. Run 'git fetch && git rebase $BASE_REF'."

# ---------- 6. Size of the change ----------
# Lockfiles are excluded: they are generated noise, not code under review.
EXCL=(':(exclude)package-lock.json' ':(exclude)yarn.lock' ':(exclude)pnpm-lock.yaml'
      ':(exclude)poetry.lock' ':(exclude)Cargo.lock' ':(exclude)go.sum'
      ':(exclude)composer.lock' ':(exclude)Gemfile.lock')
LINES=$(git diff --numstat "$BASE_REF...$HEAD_REF" -- . "${EXCL[@]}" \
        | awk '$1 ~ /^[0-9]+$/ {s += $1 + $2} END {print s + 0}')
if [[ "$LINES" -gt "$MAXLINES" ]]; then
  warn "The change touches $LINES lines (recommended: up to $MAXLINES). Split it into single-purpose PRs (references/pr-size-and-traceability.md)."
else
  ok "Change size is reasonable ($LINES lines)"
fi

# ---------- 7. Secrets ----------
FORBIDDEN='(^|/)(\.env(\.[A-Za-z0-9_-]+)?|id_(rsa|dsa|ecdsa|ed25519)|[^/]+\.(p12|pfx|jks|keystore))$'
ALLOWED_ENV='(^|/)\.env\.(example|sample|template|dist)$'
SECRETS_BEFORE=$ERRORS
while IFS= read -r f; do
  [[ -z "$f" || "$f" =~ $ALLOWED_ENV ]] && continue
  if [[ "$f" =~ $FORBIDDEN ]]; then
    err "Sensitive file in the change: $f (never commit it; if already published, rotate the credential)"
  elif [[ "$f" =~ \.(pem|key)$ ]]; then
    warn "Check that $f is not a private key"
  fi
done < <(git diff --name-only --diff-filter=AMR "$BASE_REF...$HEAD_REF")

ADDED=$(git diff -U0 "$BASE_REF...$HEAD_REF" -- . "${EXCL[@]}" | grep -E '^\+[^+]' || true)
scan() { # scan <err|warn> <flags> <message> <regex>
  if grep -q"$2" -- "$4" <<<"$ADDED" 2>/dev/null; then
    [[ "$1" == "err" ]] && err "$3" || warn "$3"
  fi
}
scan err  E  "Possible AWS access key in the diff"   'AKIA[0-9A-Z]{16}'
scan err  E  "Private key in the diff"                 '-----BEGIN ([A-Z]+ )?PRIVATE KEY-----'
scan err  E  "GitHub token in the diff"               'gh[pousr]_[A-Za-z0-9]{36,}'
scan err  E  "Slack token in the diff"                'xox[baprs]-[A-Za-z0-9-]{10,}'
scan warn iE "Possible secret assigned in code (review it)" "(password|passwd|secret|token|api[_-]?key)[[:space:]]*[:=][[:space:]]*[\"'][^\"'[:space:]]{8,}[\"']"
[[ $ERRORS -eq $SECRETS_BEFORE ]] && ok "No sensitive files or known credentials in the diff"

echo
if [[ $ERRORS -gt 0 ]]; then echo "Result: $ERRORS error(s)."; exit 1; fi
if [[ $NEEDS_JUSTIFICATION -eq 1 ]]; then echo "Result: commit justification required in the PR."; exit 2; fi
echo "Result: OK"
exit 0
