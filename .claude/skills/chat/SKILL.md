---
name: chat
description: Start the next chat of a saved update plan in this repo - read the plan in guide/plans, orient, set up the branch and begin building. Use when the user types /chat (optionally with a plan name and chat number) or asks to continue or start the next chat of a plan.
---

Argument: `<plan> [N]` (e.g. `logistics-2 5`). No plan: `python3 tools/plan_section.py` lists them; take the one in `guide/plans/` with a chat not marked DONE; if several, ask. No N: the first chat not marked DONE.

## 1. Orient (batch in one message)

- First get the latest `main` (other sessions merge too): cloud `tools/cloud_finish.sh --sync`; local `git pull --no-rebase fork main` on a clean main checkout.
- `python3 tools/plan_section.py <plan> [N]` (never `cat` or Read the whole plan or as-built file; add `--built M ...` for the as-built notes of the chats this one builds on) : the chat's features, the user decisions, the VERIFY items, the model + effort suggested. Rename this chat `<chat_topic>Execute` (tool: CLAUDE.md "Naming chats"; skip if it is not available) using the plan file's `chat_topic` frontmatter field (never derive it from the plan file name); if the field is missing, ask the user and add it.
- `git log --oneline -n 8; git status --short | head; git worktree list; grep -n '^mod_version' gradle.properties`. All earlier chats of the plan must be merged into `main`; if not, stop and say which one is missing (cloud: its PR may still be open because `/finish` stopped, e.g. on failed CI: look with `gh api 'repos/{owner}/{repo}/pulls?state=open' --jq '.[]|[.number,.title,.html_url]|@tsv'`). If you are already in the chat's worktree or branch, do not create another.
- Never `cat` a whole guide or Java file (a guide is 4k+ tokens): `guide_section.py` for guide sections, `java_outline.py` then `java_src.py <Class> -s REGEX` for Java. Write new Java files with `java_new.py` (no path, package or imports to type). **Reading budget: about 100 KB of output (40k tokens) before the first edit** (chats used about 200 KB, two thirds of it Java). Read one sibling class in full as the pattern and only the methods you call from the others; go over it when a wrong guess would cost more, never guess a signature to stay under it.
- `python3 tools/ctx.py <block / system names of this chat> --head <guide>` and `guide_section.py` for the sections it needs; the system's guide `guide/systems/<name>.md` holds what earlier chats built (reuse their base classes, generators and patterns; do not redo them).
- Model: if the plan suggests a different model or effort than this session runs, say so in one line and let the user switch (you cannot); do not stall on it.

## 2. Set up

- **Cloud** (`CLAUDE_CODE_REMOTE=true`): stay on the session branch, no worktree. Commit and push after each finished feature: an unpushed VM is lost.
- **Local:** the chat gets a worktree (tell the user): `git worktree add -q ../<plan>-chat<N> -b <plan>-chat<N>` (the `-q` matters), then work there with absolute paths.
- Verify every VERIFY item from the plan before building on it (`create_src.py` for Create internals, `javap -c -p` for mixin descriptors); if one is false, tell the user and adjust the plan note.

## 3. Build

Follow CLAUDE.md and the system guide. Do the chat's features plus the extras listed for it (JEI info, advancement, lang, guide, Ponder where the plan says so). Main agent by default; a large chat may use 2-4 subagents per `guide/workflow.md` (haiku for bulk JSON copied from named siblings, sonnet for independent Java chunks; never generated files, balance or mixins), briefed with the guide file and section names, not pasted text. Never hand-edit generated files (`which_gen.py <path>` first); `lang_add.py` for lang keys; `build_quiet.py` to compile; `check_all.py --fast --changed --no-warn` while iterating. Mixins: also run with Sable (`-Pwith_sable=true`). **Batch the build:** independent new files and edits go out as several Write/Edit calls in one message (never one per turn); find-and-read is `python3 tools/grep_ctx.py REGEX PATH` (not `grep -n` then `sed -n`); after a test run use `check_boot.py --grep REGEX`. Never bump `mod_version`: `/finish` gives the number.

## 4. Finish automatically

When the chat's features are built and compile, invoke `/finish` yourself (Skill tool, skill `finish`); do not wait for the user to type it. It runs the full checks and stops on any failure, so a red check means no PR and no merge. Your final message is `/finish`'s report plus what was not verified (visuals unseen, Ponder skipped) and the next chat of the plan, with the model + effort the plan file suggests for it (read from the plan file's entry for that chat; say "plan finished" if there is none).

If there is a next chat, **end** the final message with the prompt that starts it, alone in a fenced code block so the user can copy and paste it (nothing after the block):

```
/chat <plan> <N>
```

Fill in the real plan name and chat number. No block when the plan is finished.
