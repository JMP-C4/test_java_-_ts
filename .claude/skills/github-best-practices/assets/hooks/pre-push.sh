#!/usr/bin/env bash
# pre-push — before publishing:
#   1. Blocks a direct push to main/develop (everything arrives through Pull Requests)
#   2. Runs lint + tests with .githooks/verify.sh
#
# Deliberate escapes: ALLOW_PROTECTED_PUSH=1  SKIP_VERIFY=1  (or git push --no-verify)

set -uo pipefail
ROOT=$(git rev-parse --show-toplevel)

while read -r local_ref local_sha remote_ref remote_sha; do
  if [[ "$remote_ref" =~ ^refs/heads/(main|develop)$ && "${ALLOW_PROTECTED_PUSH:-0}" != "1" ]]; then
    echo "✘ Direct push to '${remote_ref#refs/heads/}' blocked. Publish your branch and open a Pull Request." >&2
    exit 1
  fi
done

if [[ -x "$ROOT/.githooks/verify.sh" ]]; then
  "$ROOT/.githooks/verify.sh" || { echo "✘ Verification failed: fix it before publishing." >&2; exit 1; }
fi
exit 0
