# Integration with other AI tools

Status of this information: OpenCode, Kimi Code CLI, Antigravity and Kiro were verified against their official documentation in December 2026. The rest (Codex, Cursor, Gemini CLI, Copilot, Windsurf, Cline, Aider) relies on third-party documentation or compatibility guides and is marked as such. These tools change paths and names often: if something does not load, check their current documentation first.

## Contents

1. [Design principle](#design-principle)
2. [Quick install](#quick-install)
3. [Matrix by tool](#matrix-by-tool)
4. [Notes by tool](#notes-by-tool)
5. [What rules do not guarantee](#what-rules-do-not-guarantee)
6. [Keeping everything in sync](#keeping-everything-in-sync)
7. [Checking that it loaded](#checking-that-it-loaded)
8. [Several agents at once](#several-agents-at-once)

## Design principle

There are three layers, and only the last one cannot be ignored:

| Layer | File | What it provides | Who reads it |
|---|---|---|---|
| Always-on rules | `AGENTS.md` | The essential rules, loaded in every session | Most tools |
| Skill | `SKILL.md` + `references/` + `scripts/` | The detail of each flow, templates and scripts, loaded when needed | Tools compatible with the open Agent Skills format |
| Enforcement | Git hooks + CI + GitHub rules | Blocks whatever breaks the standard, regardless of which AI (or person) does it | Git and GitHub |

`AGENTS.md` is the **single source** of the rules (`assets/AGENTS.md`). The other files (`CLAUDE.md`, `.github/copilot-instructions.md`, `.aider.conf.yml`) point to it or copy it, so the same text is not maintained in several places.

## Quick install

From the project root, with the skill downloaded in any folder:

```bash
# See what it would do, without writing anything
bash <skill-path>/scripts/install-agents.sh --dry-run

# Default install: AGENTS.md + skill for OpenCode, Kimi, Antigravity, Claude Code and Kiro
bash <skill-path>/scripts/install-agents.sh

# The whole package: adds hooks, Actions, PR/issue templates and .gitignore
bash <skill-path>/scripts/install-agents.sh --with-repo-files

# Specific tools
bash <skill-path>/scripts/install-agents.sh --tools agents,kiro,gemini,copilot

# Only the skill, for all your projects (user directory)
bash <skill-path>/scripts/install-agents.sh --global --tools agents,claude,kiro

# List supported tools and paths
bash <skill-path>/scripts/install-agents.sh --list
```

The script is idempotent (the `AGENTS.md` block is updated between markers without touching the rest), never commits or changes Git configuration, and does not overwrite existing files unless `--force` is given. Afterwards, review `git status` and commit on a `chore/*` branch.

## Matrix by tool

| Tool | Always-on rules | Skill (project) | Verification |
|---|---|---|---|
| OpenCode | `AGENTS.md` (falls back to `CLAUDE.md`) | `.opencode/skills/`, `.claude/skills/`, `.agents/skills/` | Official |
| Kimi Code CLI | `AGENTS.md` in the root and subfolders | `.kimi-code/skills/`, `.agents/skills/` | Official |
| Antigravity | `AGENTS.md` or `GEMINI.md`, and `.agents/rules/*.md` | `.agents/skills/` (formerly `.agent/skills/`) | Official |
| Kiro | `AGENTS.md` (always included) and `.kiro/steering/*.md` | `.kiro/skills/` | Official |
| Claude Code | `CLAUDE.md` (which imports `AGENTS.md`) | `.claude/skills/` | Anthropic (not re-verified in this session) |
| Codex | `AGENTS.md` | `.agents/skills/`, per some sources `.codex/skills/` | Third party |
| Cursor | `AGENTS.md`, `.cursor/rules/` | `.agents/skills/` or `.cursor/skills/` | Third party |
| Gemini CLI | `GEMINI.md`, or `AGENTS.md` if `context.fileName` is configured | `.agents/skills/` or `.gemini/skills/` | Third party |
| GitHub Copilot | `.github/copilot-instructions.md`, `AGENTS.md` | `.agents/skills/` or `.github/skills/` | Third party |
| Windsurf | `AGENTS.md` | `.windsurf/skills/` | Third party |
| Cline, Zed, Roo Code | `AGENTS.md` (Cline) or their own rules files | — | Third party |
| Aider | Does not read `AGENTS.md` on its own: `read: [AGENTS.md]` in `.aider.conf.yml` | Does not use skills | Third party |

## Notes by tool

### OpenCode

- Priority: if both `AGENTS.md` and `CLAUDE.md` exist, it uses only `AGENTS.md`. That is why they coexist without conflict.
- Besides `AGENTS.md`, the `instructions` field of `opencode.json` accepts files, globs and URLs. Useful for loading `CONTRIBUTING.md` or other guides: `"instructions": ["CONTRIBUTING.md"]`.
- Skills are loaded on demand through its `skill` tool. The `name` must match the folder name and be lowercase with hyphens (`github-best-practices` complies).
- It scans `.opencode/`, `.claude/` and `.agents/`. If you install the skill in several of those folders, its documentation asks for unique names across locations, so a duplicate warning may appear. I did not verify how it resolves it; `agents` alone is enough. To ignore the Claude Code paths: `OPENCODE_DISABLE_CLAUDE_CODE_SKILLS=1`.
- Access can be controlled with `permission.skill` in `opencode.json` (`allow`, `deny`, `ask`).

### Kimi Code CLI

- Rules: `AGENTS.md` in the root and in any subfolder; global in `~/.kimi/AGENTS.md`. `/init` generates or refreshes one; if you already installed ours, do not run it without reviewing the result, because it may regenerate the file.
- Skills: project in `.kimi-code/skills/` and `.agents/skills/` (the root is the nearest directory with `.git`); user in `~/.kimi-code/skills/` and `~/.agents/skills/`. Invoke with `/skill:github-best-practices`, or the model uses it when the description fits.
- Extra paths with `extra_skill_dirs` in `config.toml` or `--skills-dir`.
- An earlier generation exists (Kimi CLI) that reads `~/.kimi/skills` and `~/.claude/skills`. If you use that one, install with `--global --tools claude`.
- `/import-from-cc-codex` imports instructions and skills from Claude Code and Codex, an alternative if you already have them installed.

### Antigravity

- Rules: `AGENTS.md` or `GEMINI.md` in the working folder and its parents up to the repository root, and `.agents/rules/*.md` (the old `.agent/rules/` path still works). `AGENTS.md` is enough; adding `GEMINI.md` as well may load the content twice.
- Skills: `.agents/skills/` in the project. The global path changed between versions (`~/.gemini/antigravity/skills/` before, `~/.gemini/config/skills/` in Google's current guide). If yours uses the old one, install with `--tools antigravity-legacy` (`.agent/skills/`).
- Skills are activated by the agent according to the description; *workflows* are macros the user invokes with `/name`.

### Kiro

- `AGENTS.md` in the root or subfolders is **always** included; it has no inclusion modes. That is what we need, so a separate *steering* file is not required.
- For inclusion modes (`always`, `fileMatch`, `manual`, `auto`), use `.kiro/steering/*.md` files with *front matter* (`inclusion: auto` requires `name` and `description`). Useful, for example, to load the PR rules only when editing files under `.github/`.
- Skills: `.kiro/skills/` (project) and `~/.kiro/skills/` (global); if names collide, the project one wins. They are activated by the description (ours is specific on purpose) or with `/github-best-practices`.
- Custom agents do not load steering or skills by default: they must be declared in `resources` (for example `skill://.kiro/skills/*/SKILL.md` and `file://.kiro/steering/**/*.md`).

### Claude Code

- It reads `CLAUDE.md`, which imports `AGENTS.md` with the line `@AGENTS.md`. Skills in `.claude/skills/`.

### Codex, Cursor, Gemini CLI, Copilot, Windsurf, Cline, Aider (third-party sources)

- Codex and Cursor read `AGENTS.md`. For the skill, guides disagree between `.agents/skills/` and the tool's own folder (`.codex/skills/`, `.cursor/skills/`): try the universal one and, if it does not appear, add the tool with `--tools codex` or `--tools cursor`.
- Gemini CLI does not read `AGENTS.md` by default: `--tools gemini` creates `.gemini/settings.json` with `context.fileName` (if it already exists, it tells you the line to add).
- Copilot uses `.github/copilot-instructions.md` (the installer creates it with `--tools copilot`). If your version also reads `AGENTS.md`, the content may load twice.
- Windsurf reads `AGENTS.md`; some guides mention a limit of about 6,000 characters per rules file. Ours is around 3,000.
- Aider does not read `AGENTS.md` automatically; `--tools aider` creates `.aider.conf.yml` with `read: [AGENTS.md]`.

## What rules do not guarantee

`AGENTS.md` and skills **guide** the model, but a model may ignore them in a long session or with contradictory instructions. What is enforced without depending on the AI:

- **Git hooks** (`.githooks/`): block commits on `main`/`develop`, secrets, malformed messages and direct pushes, with any tool. They can be skipped with `--no-verify`.
- **CI and GitHub rules** (`branch-policy.yml`, `secret-scan.yml`, rulesets on `main` and `develop`): the final barrier, because it cannot be skipped from the local machine.

To reinforce this, almost all of these tools let you deny or require confirmation for certain commands in their permission settings (for example `git push`, `--no-verify` or `git push --force`). It is optional, but consistent with the rest.

## Keeping everything in sync

- Edit only `assets/AGENTS.md` in the skill. After changing it, run the installer again with `--force` in each project: it updates the block between markers and the skill copies.
- For dozens of agents there is the community CLI `npx skills add <path-or-repo> -a <agent>`, which installs skills in the folders of many tools. I did not evaluate it in depth; the bundled installer covers the tools in this guide and also handles `AGENTS.md`, `CLAUDE.md` and the hooks, which that CLI does not.
- If a team uses several tools, install only what is needed (`--tools`) to avoid duplicate copies of the skill.

## Checking that it loaded

Restart the tool's session (almost all read rules and skills at startup) and test with a direct request:

- Ask: "what Git rules do you follow in this project?". It should mention `feature/*` branches, `develop` and the 3 to 5 commit rule.
- Ask for a small change ("add a comment to the README") and check that it creates a `docs/*` or `chore/*` branch from `develop` instead of editing on `main`.
- Useful commands: Kiro `/context show` lists loaded skills and context; Kimi invokes `/skill:github-best-practices`; OpenCode shows the available skills in the description of its `skill` tool.

## Several agents at once

The rules are tool-agnostic, so agents from different tools can share one repository as long as they follow the same conventions. What changes when they work at the same time:

- Each agent gets its **own branch and its own working tree** (`git worktree add`), never a shared one.
- Each branch has **one owner**; nobody commits to or rewrites a branch they do not own.
- Authority is not shared: a permission to push given to one agent does not cover the others, and a delegated agent inherits only what its parent received.
- The enforcement layers (Git hooks, CI, GitHub rules) apply to every agent equally, which is why they matter more as the number of agents grows.

The full procedure, including handoff notes and stacked PRs, is in `agent-workflow.md` §8. Tool-specific orchestration features (subagents, background tasks, parallel sessions) differ across tools and are not covered here.
