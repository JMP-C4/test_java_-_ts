#!/usr/bin/env bash
# commit-msg — require Conventional Commits: type(optional scope): description
# Lets Git's own generated messages through (Merge, Revert, fixup!, squash!, amend!).
# fixup!/squash! are fine while you work; CI rejects them in the PR, so absorb
# them with `git rebase -i --autosquash` before opening it.

MSG_FILE="$1"
SUBJECT=$(grep -vE '^[[:space:]]*#' "$MSG_FILE" | sed -n '1p')

if [[ "$SUBJECT" =~ ^(Merge\ |Revert\ \"|fixup!\ |squash!\ |amend!\ ) ]]; then
  exit 0
fi

CC='^(feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert)(\([a-z0-9._/-]+\))?!?: .{1,72}$'

if ! [[ "$SUBJECT" =~ $CC ]]; then
  cat >&2 <<MSG
✘ Commit message rejected: "$SUBJECT"

  Format:  type(optional scope): description in imperative mood (max 72 characters)
  Types:   feat fix docs style refactor perf test build ci chore revert
  Example: feat(auth): add oauth2 login
           fix(editor)!: change the save format
MSG
  exit 1
fi

if [[ "$SUBJECT" == *. ]]; then
  echo "✘ The commit subject must not end with a period: \"$SUBJECT\"" >&2
  exit 1
fi
exit 0
