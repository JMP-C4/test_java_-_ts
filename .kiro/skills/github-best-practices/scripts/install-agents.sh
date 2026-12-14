#!/usr/bin/env bash
# install-agents.sh — installs the skill and the Git/GitHub rules in a project
# so several AI tools can use them (OpenCode, Kimi, Antigravity, Kiro,
# Claude Code, Codex, Cursor, Gemini CLI, Copilot, Windsurf, Aider...).
#
# Usage (from the project root):
#   bash <skill-path>/scripts/install-agents.sh [options]
#
# Options:
#   --tools a,b,c       tools to configure (default: agents,claude,kiro)
#   --target DIR        target project (default: current directory)
#   --with-repo-files   also copy hooks, Actions, PR/issue templates and .gitignore
#   --global            install only the skill in the user directory (~), not in the project
#   --force             overwrite whatever already exists (updates the installed skill)
#   --dry-run           show what it would do without writing anything
#   --list              show the supported tools and their paths
#   -h, --help          this help
#
# It does not commit, push or change Git configuration: it only copies files.
# It is idempotent: it can run several times without duplicating content.

set -euo pipefail

SKILL_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
NAME="github-best-practices"
TOOLS="agents,claude,kiro"
TARGET="$PWD"
GLOBAL=0; DRY=0; FORCE=0; REPO_FILES=0

usage() { sed -n '2,22p' "$0" | sed 's/^# \{0,1\}//'; }

if [[ -t 1 ]]; then G=$'\033[32m'; Y=$'\033[33m'; R=$'\033[31m'; N=$'\033[0m'; else G=""; Y=""; R=""; N=""; fi
ok()   { echo "${G}✔${N} $*"; }
note() { echo "${Y}•${N} $*"; }
die()  { echo "${R}✘${N} $*" >&2; exit 1; }

# ---------- Paths per tool ----------
project_skill_dir() {
  case "$1" in
    agents)             echo ".agents/skills" ;;   # OpenCode, Kimi Code, Antigravity, Codex, Cursor, Gemini CLI...
    claude)             echo ".claude/skills" ;;
    kiro)               echo ".kiro/skills" ;;
    opencode)           echo ".opencode/skills" ;;
    codex)              echo ".codex/skills" ;;
    cursor)             echo ".cursor/skills" ;;
    gemini)             echo ".gemini/skills" ;;
    copilot)            echo ".github/skills" ;;
    windsurf)           echo ".windsurf/skills" ;;
    antigravity-legacy) echo ".agent/skills" ;;
    aider)              echo "" ;;                 # Aider does not use skills
    *) return 1 ;;
  esac
}
global_skill_dir() {
  case "$1" in
    agents)             echo "$HOME/.agents/skills" ;;
    claude)             echo "$HOME/.claude/skills" ;;
    kiro)               echo "$HOME/.kiro/skills" ;;
    opencode)           echo "$HOME/.config/opencode/skills" ;;
    codex)              echo "$HOME/.codex/skills" ;;
    cursor)             echo "$HOME/.cursor/skills" ;;
    gemini)             echo "$HOME/.gemini/skills" ;;
    copilot)            echo "$HOME/.copilot/skills" ;;
    antigravity-legacy) echo "$HOME/.gemini/antigravity/skills" ;;
    *) echo "" ;;
  esac
}
KNOWN="agents claude kiro opencode codex cursor gemini copilot windsurf antigravity-legacy aider"

list_tools() {
  cat <<'EOF'
Tool                  Skill (project)          Always-on rules
agents (universal)    .agents/skills/          AGENTS.md  → OpenCode, Kimi Code, Antigravity, Codex, Cursor,
                                                           Windsurf, Cline, Zed, Kiro, Copilot (VS Code)
claude                .claude/skills/          CLAUDE.md (imports AGENTS.md)
kiro                  .kiro/skills/            AGENTS.md (always included)
opencode              .opencode/skills/        AGENTS.md  (already reads .agents/ and .claude/; only if you prefer it)
codex                 .codex/skills/           AGENTS.md  (in case your version does not read .agents/skills)
cursor                .cursor/skills/          AGENTS.md  (in case your version does not read .agents/skills)
gemini                .gemini/skills/          .gemini/settings.json (context.fileName includes AGENTS.md)
copilot               .github/skills/          .github/copilot-instructions.md
windsurf              .windsurf/skills/        AGENTS.md
antigravity-legacy    .agent/skills/           AGENTS.md  (older Antigravity versions)
aider                 —                        .aider.conf.yml (read: AGENTS.md)

Installed by default: agents, claude, kiro. Add only the ones you use: installing the
same skill in several folders that a tool scans can trigger duplicate-name warnings.
EOF
}

# ---------- Arguments ----------
while [[ $# -gt 0 ]]; do
  case "$1" in
    --tools)           TOOLS="${2:?missing value for --tools}"; shift 2 ;;
    --target)          TARGET="${2:?missing value for --target}"; shift 2 ;;
    --with-repo-files) REPO_FILES=1; shift ;;
    --global)          GLOBAL=1; shift ;;
    --force)           FORCE=1; shift ;;
    --dry-run)         DRY=1; shift ;;
    --list)            list_tools; exit 0 ;;
    -h|--help)         usage; exit 0 ;;
    *) die "Unknown option: $1 (use --help)" ;;
  esac
done

IFS=',' read -r -a TOOL_LIST <<<"$TOOLS"
for t in "${TOOL_LIST[@]}"; do
  [[ " $KNOWN " == *" $t "* ]] || die "Unknown tool: '$t'. Use --list to see the supported ones."
done

[[ -d "$TARGET" ]] || die "Target directory does not exist: $TARGET"
TARGET="$(cd "$TARGET" && pwd)"
[[ -f "$SKILL_DIR/SKILL.md" ]] || die "SKILL.md not found in $SKILL_DIR"

# ---------- Utilities ----------
do_run() { if [[ $DRY -eq 1 ]]; then echo "  [dry-run] $*"; else "$@"; fi; }

write_file() { # write_file <path> <content>
  if [[ $DRY -eq 1 ]]; then echo "  [dry-run] write $1"; return; fi
  mkdir -p "$(dirname "$1")"; printf '%s\n' "$2" > "$1"
}

# merge_block <file> <source-file> <start-marker> <end-marker>
# Inserts or updates a block delimited by markers, without touching the rest of the file.
merge_block() {
  local file="$1" src="$2" start="$3" end="$4"
  local rel="${file#"$TARGET"/}"
  if [[ ! -f "$file" ]]; then
    if [[ $DRY -eq 1 ]]; then echo "  [dry-run] create $rel"; return; fi
    mkdir -p "$(dirname "$file")"
    { echo "$start"; cat "$src"; echo "$end"; } > "$file"
    ok "Created $rel"
  elif grep -qF "$start" "$file"; then
    grep -qF "$end" "$file" || die "$rel has the start marker but not the end marker ($end). Fix it by hand."
    if [[ $DRY -eq 1 ]]; then echo "  [dry-run] update block in $rel"; return; fi
    local blk tmp; blk="$(mktemp)"; tmp="$(mktemp)"
    { echo "$start"; cat "$src"; echo "$end"; } > "$blk"
    awk -v s="$start" -v e="$end" -v bf="$blk" '
      index($0, s) { while ((getline line < bf) > 0) print line; skip = 1; next }
      index($0, e) { skip = 0; next }
      !skip { print }' "$file" > "$tmp"
    cat "$tmp" > "$file"; rm -f "$blk" "$tmp"
    ok "Updated the block in $rel"
  else
    if [[ $DRY -eq 1 ]]; then echo "  [dry-run] append block to the end of $rel"; return; fi
    { echo; echo "$start"; cat "$src"; echo "$end"; } >> "$file"
    ok "Added the block to $rel (existing content untouched)"
  fi
}

HTML_START='<!-- github-best-practices:start -->'; HTML_END='<!-- github-best-practices:end -->'
HASH_START='# github-best-practices:start';          HASH_END='# github-best-practices:end'

install_skill() { # install_skill <parent-directory>
  local parent="$1" dest="$1/$NAME"
  if [[ "$dest" -ef "$SKILL_DIR" ]]; then note "$dest is this very skill; skipping"; return; fi
  if [[ -e "$dest" && $FORCE -eq 0 ]]; then
    note "$dest already exists (use --force to update)"; return
  fi
  if [[ $DRY -eq 1 ]]; then echo "  [dry-run] copy the skill to $dest"; return; fi
  mkdir -p "$parent"; rm -rf "$dest"; cp -Rp "$SKILL_DIR" "$dest"
  ok "Skill installed in ${dest/#"$HOME"/~}"
}

copy_repo_file() { # copy_repo_file <source> <relative-destination> [executable]
  local src="$1" rel="$2" exe="${3:-}" dest="$TARGET/$2"
  if [[ -e "$dest" && $FORCE -eq 0 ]]; then note "$rel already exists (use --force to overwrite)"; return; fi
  if [[ $DRY -eq 1 ]]; then echo "  [dry-run] copy $rel"; return; fi
  mkdir -p "$(dirname "$dest")"; cp "$src" "$dest"
  [[ -n "$exe" ]] && chmod +x "$dest"
  ok "Copied $rel"
}

# ---------- Global mode: skills only, in the user directory ----------
if [[ $GLOBAL -eq 1 ]]; then
  echo "Global skill installation (user directory)"
  for t in "${TOOL_LIST[@]}"; do
    d="$(global_skill_dir "$t")"
    if [[ -z "$d" ]]; then note "$t: no known global path; skipping"; continue; fi
    install_skill "$d"
  done
  echo
  note "Global always-on rules depend on each tool; copy them by hand if you want them:"
  note "  OpenCode ~/.config/opencode/AGENTS.md | Kimi ~/.kimi/AGENTS.md | Kiro ~/.kiro/steering/AGENTS.md | Gemini ~/.gemini/AGENTS.md"
  exit 0
fi

# ---------- Project mode ----------
echo "Project: $TARGET"
echo "Tools: ${TOOL_LIST[*]}"
git -C "$TARGET" rev-parse --git-dir >/dev/null 2>&1 || note "$TARGET is not a Git repository (installing anyway)."
echo

# 1. Universal rules (AGENTS.md): almost every tool reads them
merge_block "$TARGET/AGENTS.md" "$SKILL_DIR/assets/AGENTS.md" "$HTML_START" "$HTML_END"

# 2. Skill + each tool's own files
for t in "${TOOL_LIST[@]}"; do
  sd="$(project_skill_dir "$t")"
  [[ -n "$sd" ]] && install_skill "$TARGET/$sd"

  case "$t" in
    claude)
      merge_block "$TARGET/CLAUDE.md" "$SKILL_DIR/assets/CLAUDE.md" "$HTML_START" "$HTML_END" ;;
    copilot)
      merge_block "$TARGET/.github/copilot-instructions.md" "$SKILL_DIR/assets/AGENTS.md" "$HTML_START" "$HTML_END" ;;
    gemini)
      gs="$TARGET/.gemini/settings.json"
      if [[ ! -f "$gs" ]]; then
        write_file "$gs" '{
  "context": {
    "fileName": ["AGENTS.md", "GEMINI.md"]
  }
}'
        [[ $DRY -eq 1 ]] || ok "Created .gemini/settings.json (Gemini CLI will read AGENTS.md)"
      elif grep -q 'AGENTS.md' "$gs"; then
        note ".gemini/settings.json already mentions AGENTS.md"
      else
        note ".gemini/settings.json already exists: add by hand \"context\": { \"fileName\": [\"AGENTS.md\", \"GEMINI.md\"] }"
      fi ;;
    aider)
      ac="$TARGET/.aider.conf.yml"
      if [[ ! -f "$ac" ]]; then
        write_file "$ac" 'read: [AGENTS.md]'
        [[ $DRY -eq 1 ]] || ok "Created .aider.conf.yml (Aider will read AGENTS.md)"
      elif grep -q 'AGENTS.md' "$ac"; then
        note ".aider.conf.yml already mentions AGENTS.md"
      else
        note ".aider.conf.yml already exists: add by hand  read: [AGENTS.md]"
      fi ;;
  esac
done

# 3. Repository files: hooks, CI, templates, .gitignore
if [[ $REPO_FILES -eq 1 ]]; then
  echo
  echo "Repository files (hooks, Actions, templates)"
  # The three hooks are stored as NAME.sh in the skill (packages only accept files
  # with an extension) and installed without one, which is how Git looks them up.
  for f in commit-msg pre-commit pre-push; do
    copy_repo_file "$SKILL_DIR/assets/hooks/$f.sh" ".githooks/$f" x
  done
  for f in verify.sh install-hooks.sh; do
    copy_repo_file "$SKILL_DIR/assets/hooks/$f" ".githooks/$f" x
  done
  copy_repo_file "$SKILL_DIR/scripts/check-branch.sh"           ".github/scripts/check-branch.sh" x
  copy_repo_file "$SKILL_DIR/assets/branch-policy.yml"          ".github/workflows/branch-policy.yml"
  copy_repo_file "$SKILL_DIR/assets/secret-scan.yml"            ".github/workflows/secret-scan.yml"
  copy_repo_file "$SKILL_DIR/assets/pull_request_template.md"   ".github/pull_request_template.md"
  copy_repo_file "$SKILL_DIR/assets/ISSUE_TEMPLATE/bug.yml"     ".github/ISSUE_TEMPLATE/bug.yml"
  copy_repo_file "$SKILL_DIR/assets/ISSUE_TEMPLATE/feature.yml" ".github/ISSUE_TEMPLATE/feature.yml"
  merge_block "$TARGET/.gitignore" "$SKILL_DIR/assets/gitignore-security.txt" "$HASH_START" "$HASH_END"
fi

# ---------- Next steps ----------
echo
echo "Done. This script did not commit or change Git configuration."
echo "Next steps:"
n=1
echo "  $n. Review the changes (git status) and commit them on a chore/* branch, not on main or develop."; n=$((n+1))
if [[ $REPO_FILES -eq 1 ]]; then
  echo "  $n. Activate the hooks in your clone:  bash .githooks/install-hooks.sh"; n=$((n+1))
  echo "  $n. In GitHub, mark 'Branch policy' and 'Secret scan' as required checks on main and develop."; n=$((n+1))
else
  echo "  $n. For hooks, Actions and templates, run again with --with-repo-files."; n=$((n+1))
fi
echo "  $n. Restart your AI tool's session so it reloads skills and rules."
