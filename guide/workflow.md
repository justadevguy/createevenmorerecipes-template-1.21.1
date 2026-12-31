# Workflow: planning, models, subagents, worktrees (full text)

Moved verbatim from CLAUDE.md, which keeps a short version of each rule. Read it when planning a big update or before spawning a subagent. The skills `/plan-update`, `/chat <plan>`, `/ask` and `/finish` (`.claude/skills/`) carry the procedure. `/playtest` makes the in-game checklist for what a headless run cannot see.

**Cloud sessions are the normal case** (`guide/cloud.md`): where this file says worktree, use the session branch; where it says "merge into `main`", `/finish` opens a PR and merges it. The worktree and `tools/finish_merge.sh` rules are for local sessions.

## Splitting big updates across sessions
When planning an update that looks pretty big (many features, several systems, or more than one session of work), recommend splitting it across multiple Claude chats/sessions, if it can be split: say where the cuts go (e.g. foundation blocks and gates, then content and tiers, then Ponder/JEI/lang/guide polish), and that each piece is committed and merged into `main` before the next starts. If it can't be split sensibly (shared core system, same shared files, recipes that only make sense together), say so and why instead.

**Default: sequential.** Run the pieces one chat after another, each merged into `main` before the next starts. Use parallel worktrees only when the user asks and the pieces share no systems, generator scripts or tag files (see Worktrees below).

**Size guide:** one system or theme per chat, about 7-8 features each. Measured on 22 build chats (2026-12-21): startup and finishing were about two thirds of a chat's cost, and re-reading cached context is cheap, so more, shorter chats cost more. The upper limit is context: chats were usually compacted at about 260k tokens, and 6-feature chats ended at 206-232k when a chat started at about 108k. Since 2026-12-24 a chat starts at about 36k, so 8 features should end at about 240k (an estimate: compare `token_audit.py history` after about 10 chats, and go back to 5-6 if chats get compacted). A chat with a new framework or Create mixins may stay smaller. Plans agreed before that date keep their split. A 15-feature update is proposed as 2 chats, for example 8 + 7, with the foundation blocks and gates in the first chat and Ponder/JEI/lang/guide polish spread over the others. Don't cut the feature count to fit; spread it over more chats.

**Model + effort per chat:** when proposing the plan, say for each chat which model and effort level to implement it with, and why in a few words (e.g. Sonnet low for recipe, lang and Ponder passes, single machines and several machines on an existing base; Sonnet medium for a new framework; Opus high for mixins against Create internals or cross-system work; measured in `guide/model-choice.md`, "Effort trial"). Planning itself stays on Sonnet.

## Models, subagents and worktrees
- **Planning:** Sonnet. Opus only for large cross-system updates, mixin design against Create internals, and final review of large merges.
- **Main agent by default** for bug fixes, single machines, tier variants, recipe/lang passes, Ponder and other small/medium work: each subagent re-pays CLAUDE.md, guide sections, sibling files, the brief and the review.
- **Large updates only: 2-4 subagents** (Agent tool with `model`), never one per block:
  - one `haiku` agent for bulk asset JSON (blockstates, models, loot, tags, lang) copied from named siblings with exact ids, and recipe JSON whose every value the brief lists; it runs `check_assets.py` (+ `./gradlew compileJava` if it touched Java). Never generated files, balance or mixins.
  - one or two `sonnet` agents for independent Java chunks (BEs, renderers, Flywheel visuals, JEI, Ponder) or generator scripts, briefed with the guide file, line ranges and the cross-system rules that apply.
  - The main agent keeps mixins, cross-system work and balance, and reviews results (build, `check_all.py`, client-log grep).
  - **The batching block is optional**: add it ("Batching block for subagent briefs" below, orientation names filled in) to build briefs for Sonnet 5.5 subagents; leave it out for Sonnet 5.6.
- **Worktrees:** one per larger multi-file feature branch (tell the user); create it with `git worktree add -q ../<name> -b <name>` (`-q` matters: the progress line is one `\r`-separated blob, `| tail` does not shorten it, and it cost ~1-2k tokens each time); small tasks on the current branch. A subagent gets its own worktree only when running in parallel with another editing agent; then each registers in its own holder/client class with one-line hooks in shared files and writes its lang keys as one contiguous block. Delete worktrees once merged.
- While subagents run, one status line when one finishes is enough.
- **When a task is finished** (build and checks pass): commit it, merge it into `main` (if it was on a branch or worktree), and delete the worktree and branch that are no longer needed. Only remove worktrees and branches you created; leave other tools' worktrees alone. The merge goes through `tools/finish_merge.sh <branch> "<message>"` (lock, sync check, `--no-ff` merge, push, cleanup): the main checkout is shared by all concurrent chats and must never sit in a half-finished merge (conflicts, re-checks and version bumps are done in the worktree; exit code 5 means `main` moved, so `git merge main` in the worktree and retry).

## Batching block for subagent briefs
Measured 2026-12-21 on one Sonnet build task (the Millwright brief, 5 runs): with this block a subagent made **27 requests** (twice: 14.8% multi-call, 3.3-3.5M tokens, $1.37-1.51); without it, or with four mild tips instead, **46-55 requests** (3.6-6.1% multi-call, 6.0-7.5M tokens, $1.69-1.79). The CLAUDE.md "Batch calls" line and the hook alone do not change it, and soft wording does nothing: keep the block forceful. Cost falls less than tokens (11-23%) because cache writes and output stay flat. Those runs were on Sonnet 5.5. Sonnet 5.6 (low effort) takes 19-23 requests on the same brief without the block (4 headless runs, 2.4-2.9M tokens, $1.17-1.31), which already meets the block's own target. Re-sent context is only about $0.23 of such a run, so the block could save a few cents at best (an estimate: it has not been measured on 5.6). **Use it for Sonnet 5.5, skip it for 5.6.** To use it, paste it after the task part of the brief:

```markdown
## MANDATORY: batch your tool calls. This is the most important rule of this task.

**This task is being measured on how many model requests you make.** Every tool call you make is a separate model request, and every request re-sends your ENTIRE context (well over 100k tokens a few steps in). The cost of this task is driven almost entirely by the NUMBER OF REQUESTS, not by how much you write or think. A run that makes 60 requests costs roughly twice as much as one that makes 30, for the same code. **Unbatched calls are the single biggest waste you can commit here. Treat every message that contains only one tool call as a failure that needs a reason.**

**Before EVERY message, you MUST run this checklist in your head:**
1. What will I need after this step? List the next 2-3 steps.
2. Which of those calls do NOT depend on the result of this one? -> They go in THIS message. All of them.
3. Am I about to send exactly one call? Then I must be able to name the specific output it produces that the next call needs. If I cannot, I am wasting a request: add the other calls.

**Only split calls across messages when a later call literally cannot be written without an earlier call's output** (you must Read before you Edit; you must see a compile error before fixing it). "It feels tidier one at a time" is NOT a reason. "I'll check this first just in case" is NOT a reason. Guess ahead: if a Read turns out unnecessary, it costs far less than an extra request.

**Required patterns (follow every one, every time):**
- **Orientation: ONE message, many calls.** Start with one `python3 tools/ctx.py <all names> --head <guide> --section guide=Title,Title --class X` AND, in that same message, every Read and `create_src.py` lookup you already know you need (<NAME THE CREATE CLASSES, SIBLING BLOCKS, RECIPE TYPES AND JEI CATEGORIES FOR THIS TASK>, the registration file outline). Aim for 4-8 calls in your first message.
- **Lookups take many names.** `ctx.py`, `reg_find.py`, `lang_find.py`, `java_outline.py`, `create_src.py`, `guide_section.py` all accept several names/titles. One call with five names. NEVER five calls.
- **NEVER grep then read.** `python3 tools/grep_ctx.py REGEX PATH -C N` gives the match and its context in one call.
- **Write ALL the files of a feature in ONE message.** Every new class, blockstate, block model, item model, loot table, recipe and guide file of a feature goes out in a single message with many Write calls (10-15 Writes in one message is normal and expected). Better still, write ALL features' data files in one or two messages. Writing files one per message is the worst thing you can do here.
- **ALL Edits in ONE message.** Registration (`CreateEvenMoreRecipes.java`), client setup, JEI plugin, mixin json, tags: read them all in one message, then send every Edit together in the next.
- **Chain every related shell step in ONE Bash call** with `&&`/`;`: all `lang_add.py` keys in one call, followed by `tag_add.py`, `gen_guide_toc.py` and `check_all.py --fast --changed --no-warn`. Git: `git add -A && git commit -m ... && git log --oneline -1`, never three calls.
- **Checks in ONE call.** While iterating: `python3 tools/build_quiet.py && python3 tools/check_all.py --fast --changed --no-warn`. At the end: `python3 tools/precommit.py --check --boot ; python3 tools/check_boot.py --sable` in ONE call.
- **On failure: fix EVERYTHING at once.** Read all the errors, send all the fixes in one message, rebuild once. Never fix one error, rebuild, fix the next.
- Do not poll or wait in separate calls; run long commands in the foreground with a generous timeout.

**Target: at least half of your messages contain two or more tool calls, and the whole task in about 25 requests or fewer.** Plan two or three steps ahead every single time. Before you send each message, look at it again: if it has one call, ask whether anything else could go with it. Almost always, something can.
```

## Full text of the shortened CLAUDE.md rules
Moved 2026-12-24; where this differs from an older section above (small tasks on the current branch), this one holds.

- **Naming chats:** on the first prompt of an update chat (new features or systems; never other chats) rename it (cloud: `mcp__claude-code-remote__set_session_title`; local: `mcp__claude-vscode__renameSession`, `isAskedFor: true`; load it with ToolSearch first) to `<TwoWordTopic><Plan|Execute>`, PascalCase, no spaces: `MoreTreesPlan` (planning, `/ask`), `MoreTreesExecute` (building). Name the topic, not the chat number; planning and building use the same topic (the plan file's `chat_topic`).
- **Models:** planning on Sonnet; building on Sonnet low (medium for a new framework: higher effort did not help, `guide/model-choice.md`); Opus high only for large cross-system updates, mixins against Create internals and final review of large merges. Main agent by default (each subagent re-pays CLAUDE.md, the brief and the review); large updates only: 2-4 subagents (`haiku` bulk JSON copied from named siblings, `sonnet` independent Java chunks or generators), never one per block or for generated files, balance or mixins. Briefing rules: `guide/workflow.md`.
- **Local sessions, worktrees:** do ALL work in a worktree, never directly on `main` or the current branch: every task that changes files, however small (bug fixes and one-line edits too), gets its own (tell the user): `git worktree add -q ../<name> -b <name>` (without `-q` the progress lines cost ~1-2k tokens). Read-only questions and planning that write nothing need none.
- **Local sessions, when a task is finished** (build and checks pass): run `/finish` yourself, do not wait to be asked (full checks, guide, version, commit, merge into `main`, **push `main`**, delete the worktree and branch). Only remove worktrees and branches you created; leave other tools' worktrees alone.
