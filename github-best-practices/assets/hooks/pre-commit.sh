#!/usr/bin/env bash
# pre-commit — quick guards before every commit:
#   1. No committing directly on main/develop
#   2. No sensitive files (.env, private keys)
#   3. No large files (> MAX_FILE_MB, default 5; use Git LFS)
#   4. No known credentials in what is about to be committed (gitleaks if installed)
#   5. Quick verification (lint) with .githooks/verify.sh --quick
#
# Deliberate escapes (use only with a reason):
#   ALLOW_PROTECTED_COMMIT=1  ALLOW_LARGE_FILES=1  SKIP_VERIFY=1  (or git commit --no-verify)

set -uo pipefail
ROOT=$(git rev-parse --show-toplevel)
cd "$ROOT"
FAIL=0
bad() { echo "✘ $*" >&2; FAIL=1; }

# 1. Protected branches (during a rebase/detached HEAD the branch name is empty and nothing is blocked)
BRANCH=$(git branch --show-current)
if [[ "$BRANCH" =~ ^(main|develop)$ && "${ALLOW_PROTECTED_COMMIT:-0}" != "1" ]]; then
  echo "✘ Do not commit directly on '$BRANCH'. Create a branch (feature/*, bugfix/*, chore/*, docs/*)." >&2
  echo "  First commit of a new repo: ALLOW_PROTECTED_COMMIT=1 git commit ..." >&2
  exit 1
fi

STAGED=$(git diff --cached --name-only --diff-filter=ACMR)
[[ -z "$STAGED" ]] && exit 0

# 2. Sensitive files
FORBIDDEN='(^|/)(\.env(\.[A-Za-z0-9_-]+)?|id_(rsa|dsa|ecdsa|ed25519)|[^/]+\.(p12|pfx|jks|keystore))$'
ALLOWED_ENV='(^|/)\.env\.(example|sample|template|dist)$'
while IFS= read -r f; do
  [[ "$f" =~ $ALLOWED_ENV ]] && continue
  [[ "$f" =~ $FORBIDDEN ]] && bad "Sensitive file in the commit: $f (add it to .gitignore and do not commit it)"
done <<<"$STAGED"

# 3. Large files
LIMIT=$(( ${MAX_FILE_MB:-5} * 1024 * 1024 ))
if [[ "${ALLOW_LARGE_FILES:-0}" != "1" ]]; then
  while IFS= read -r f; do
    size=$(git cat-file -s ":$f" 2>/dev/null || echo 0)
    [[ "$size" -gt "$LIMIT" ]] && bad "Large file (~$(( (size + 1048575) / 1048576 )) MB, limit ${MAX_FILE_MB:-5} MB): $f. Use Git LFS or do not commit it."
  done <<<"$STAGED"
fi

# 4. Credentials
if command -v gitleaks >/dev/null 2>&1; then
  if gitleaks git --help >/dev/null 2>&1; then
    gitleaks git --pre-commit --staged --redact --no-banner >&2 || bad "gitleaks found possible credentials."
  else
    gitleaks protect --staged --redact >&2 || bad "gitleaks found possible credentials."
  fi
else
  ADDED=$(git diff --cached -U0 | grep -E '^\+[^+]' || true)
  grep -qE 'AKIA[0-9A-Z]{16}|-----BEGIN ([A-Z]+ )?PRIVATE KEY-----|gh[pousr]_[A-Za-z0-9]{36,}|xox[baprs]-[A-Za-z0-9-]{10,}' <<<"$ADDED" \
    && bad "Possible credential in the changes (AWS, private key, GitHub/Slack token). Install gitleaks for a more complete check."
fi

# Trailing whitespace and conflict markers
git diff --cached --check >&2 || bad "Trailing whitespace or conflict markers found (git diff --cached --check)."

[[ $FAIL -ne 0 ]] && exit 1

# 5. Quick verification
if [[ -x "$ROOT/.githooks/verify.sh" ]]; then
  "$ROOT/.githooks/verify.sh" --quick || { echo "✘ Quick verification failed." >&2; exit 1; }
fi
exit 0
