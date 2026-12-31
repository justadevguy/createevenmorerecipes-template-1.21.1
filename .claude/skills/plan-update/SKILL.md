---
name: plan-update
description: Plan a new update for this mod - brainstorm extras, aim for 15 features, split into sequential 7-8 feature chats with model and effort per chat, and save the plan to guide/plans. Use when the user types /plan-update, or asks to plan, brainstorm or scope a new update or system (not for bug fixes or one-line edits).
---

Plan only; build nothing. Planning stays on Sonnet (Opus only for a large cross-system update). Output: a plan the user approves and a plan file in `guide/plans/` the later chats can follow (in git, so local and cloud sessions both see it).

Argument: the idea in a few words (e.g. `pneumatic logistics`). No argument: ask what the update is.

## 1. Orient (batch in one message)

- `python3 tools/ctx.py <names from the idea> --head <closest guide>`; `python3 tools/guide_find.py <term>` for neighbouring systems so nothing already built is redone.
- `python3 tools/plan_section.py` (lists the plans): is another plan running in parallel (e.g. Bits & Bobs next to Logistics II)? Note shared generator scripts, tag files, and lang blocks; parallel is only OK when they share none.
- Read `guide/rules.md` headings that apply (gates, no infinite metal, pre-Bronze, gated tags, Sable) and `guide/workflow.md` (split and subagent rules), `guide/model-choice.md` (model + effort table). For every new processing recipe choose a machine and input nobody takes yet (`guide/rules.md` "One input, one recipe per machine": Create's own recipes count, e.g. Charcoal milling is Black Dye); several outputs from one input need a filter-slot machine (`FILTER_TYPES` in `tools/check_recipe_conflicts.py`).

## 2. Brainstorm

Read the "Start here" table of `guide/systems/action-templates.md`. In the plan, name the table each feature is built with (events, `PREFABS`, shapes, triggers, ...); mark the ones that need Java and why, and prefer the table version where the player would not notice the difference. A build chat uses those tables and writes a layout function or event Java only for what the plan marked.

CLAUDE.md: the user loves extra content, so favour 15 features over 5 even at more work. For each core feature propose extras: tiers (Bronze/Steel/Titanium...), a Compressed or Supercompressed twin, a Parallel/Routed variant, a monitor or display source, an upgrade item, JEI info page, advancement, Ponder scene, decor set. Check each against the gates (which mechanism gates it?), the no-infinite-metal cap and Sable (block position vs entity checks go through `SableCompat`). Optimise for performance: no per-tick scans of big areas, cache like the neighbouring machines.

If a design choice is genuinely the user's (headline feature, single vs multiplayer, replaces vs side option), ask with AskUserQuestion, options first-marked (Recommended), up to 4 per call. Do not ask what a convention already answers.

## 3. Split

- Big (many features, several systems, more than one session): sequential chats of about 7-8 features each (15 features is 2 chats, e.g. 8 + 7; every extra chat pays startup and finishing again): foundation blocks and gates first, then content and tiers, Ponder/JEI/lang/guide polish spread over the others. Each chat is merged into `main` before the next starts (`/finish` does that). Say why if it cannot be split (shared core, same shared files). Don't cut the feature count to fit; add chats.
- Per chat name the model and effort and why in a few words: Sonnet low for recipe/lang/Ponder passes, single machines and several machines on an existing base; Sonnet medium for a new framework; Opus high for mixins into Create or cross-system work (see `guide/model-choice.md`, "Effort trial").
- Mark things to VERIFY before building (a hook point in Create: `python3 tools/create_src.py <Class> -g <regex>`), and stretch goals that can be dropped.
- Small update (one chat): skip the split, still list the extras.

## 4. Present, then save

Show a table: chat, features (numbered across the whole plan), model + effort, gate/recipe notes. Wait for the user's changes. When agreed, write `guide/plans/<name>-plan.md` in the same format as `guide/plans/archive/logistics-2-plan.md` (frontmatter `type: project` plus `chat_topic: <TwoWordTopicInPascalCase>`, the exact topic used to name this planning chat, e.g. `FluidExpansion`; date; **User decisions**; **Features and chats** with one numbered line per chat (`1. ...`, `DONE` added when merged: `tools/plan_section.py` reads this list); **Extras to fold in per chat**; **Why**). The repo is public: no personal details or local paths. Commit it (cloud: on the session branch; local: in a worktree) and `/finish` it, so later chats can see it. Finish by telling the user to run `/chat <name>` in a new chat, once `/finish` has merged the plan (a new session clones `main`).
