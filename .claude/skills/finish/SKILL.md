---
name: finish
description: Close out finished work in this repo - sync with main, run the full checks and the jar build, update the guide, commit, then version it, push the branch, open a PR and merge it once CI passes (cloud) or merge into main and delete the worktree (local). Use when the user types /finish, and invoke it yourself as soon as a task or plan chat is built and compiles (no need to wait to be asked).
---

The work is built. Sync it, verify it, build the jar, record it, commit it, publish it. Stop at the first failing step and report it with the output; never publish on red, never weaken a check to get green.

Steps 1-4 are the same everywhere; step 5 depends on where you run:

- **Cloud** (`CLAUDE_CODE_REMOTE=true`, the normal case, `guide/cloud.md`): everything on the session branch, then step **5A**: `tools/cloud_finish.sh` gives it a version, pushes it, opens a pull request to `main`, waits for CI and merges it, without asking the user. Never push `main` directly, never run `tools/finish_merge.sh`.
- **Local:** the work is in a worktree; step **5B**: `tools/finish_merge.sh` merges it into `main`, pushes and cleans up.

Optional argument: a version number to force (commit it in `gradle.properties` with the work), or (local) `--no-merge` (commit and push the branch only) or `--no-push`.

## 1. Orient (one Bash call)

```bash
python3 tools/precommit.py
```

Local only: the last section (`main checkout`) is the main checkout's state: if it has uncommitted changes you did not make (another session), do not merge into it; commit on the branch and tell the user.

## 2. Sync

- **Cloud:** commit what you have, then `tools/cloud_finish.sh --sync` (fetches the full history, merges `origin/main`, settles conflicts about the version number, and merges `en_us.json` and the tag files by key). **Local:** `git merge main` in the worktree. Resolve conflicts yourself, here on the branch (ask the user only if you have no idea how); regenerate generated files instead of hand-merging them (`en_us.json` still in conflict means both sides changed the same key: take main's, then rerun the system's lang generators). If anything non-trivial merged, the checks in step 4 must run again.
- **Version:** cloud: never touch `mod_version`; `tools/cloud_finish.sh` gives the next free number when it publishes, and the check stamp ignores that value. For a new minor or major version (or a number passed as the argument) commit it yourself: a number above `main`'s is kept. **Local:** set it to the next patch above the larger of `main`'s and the branch's, after the merge, committed with the work (`chore: bump to X (Y took ...)` when the planned number was taken).

## Cloud: steps 2, 4 and 5A in one call

Do step 3 first, and `check_client.py` when step 4 asks for it. Then `python3 tools/token_audit.py record`, commit everything, write the PR text (5A) and run this **with `run_in_background` and `timeout: 7200000`**:

```bash
tools/finish_all.sh "<system>: <features>" <body file>
```

It syncs with `main`, builds the jar, runs the full `check_all` and the boot test, and hands over to `tools/cloud_finish.sh`. Mixins touched: put `--sable` before the title. When it stops, fix the cause it prints (exit codes: 5A; `1` = build or checks failed), commit, run it again; the single steps are below. Local: follow the steps below.

## 3. Record (before the checks)

The check pass is stamped for the exact tree, so an edit after it means a second full run: write these first.

- **Guide:** the system's guide in `guide/systems/` (new classes, numbers, recipes, what is NOT done, e.g. "no Ponder"); `guide/generated-files.md` for a new generator (what it is for, run order; `which_gen.py` knows the files by itself); then `python3 tools/gen_guide_toc.py`. Lang/JEI text that quotes a number must match the code (rule "Hand-copied numbers").
- **Hand-listed tags:** a new metal, alloy or gem needs the advancement item tags updated (`ore_dusts`, `crystals`, ...); a new gated form/metal pair needs its `gated/` tag file.
- **Plan** (`guide/plans/`, committed with the work, never in Claude's memory folder, which cloud sessions do not have): find the chat's line with `python3 tools/plan_section.py <plan> <N>`, Read only that range and mark it `DONE <date>` (no version: it has none yet; the merge commit names it) **on the numbered line itself** (that is what `plan_section.py` reads), plus the facts the guide does not hold (verified hooks, deviations, free parts). When the last chat of a plan is done: add the update to `guide/plans/finished-updates.md` and `git mv` the plan to `guide/plans/archive/`. The repo is public: no personal details or local paths.

## 4. Verify and build (one Bash call, never two requests)

```bash
python3 tools/token_audit.py record; python3 tools/build_quiet.py build; python3 tools/precommit.py --check --boot; ls -l build/libs/createevenmorerecipes-*.jar
```

- `token_audit.py record` saves this machine's chat numbers (no text) to `tools/token_history.jsonl`: commit it with the work. Don't run it again after the check (it changes the stamped tree); the next `/finish` updates the line.
- `build_quiet.py build` runs `./gradlew build` (the hook denies it raw), which compiles and writes `build/libs/createevenmorerecipes-<mod_version>.jar` (what CI runs). The jar listed by `ls` must carry the version in `gradle.properties` (cloud: still the old number, that is fine); if it is missing or stale, the build failed: stop and report. Build first: in a fresh worktree `check_mixins` finds no Minecraft classes until `build/moddev` exists.
- Mixins touched: also `python3 tools/check_boot.py --sable 2>&1 | tail -15` (rule in `guide/systems/sable.md`).
- Generators touched: `check_generated` is in `check_all`; a generator run must leave `git status` clean.
- Assets, models, renderers, client code or client mixins touched: also `python3 tools/check_client.py --world changed` (cloud; after the call above, not beside it; only Java changed: `--world '<ids regex>'`; a new renderer or visual: add `--flywheel-off`). Look at the findings that name your blocks **and at the pictures** in `build/shots/` (Read them), and fix what looks wrong. They show blocks standing still in their default state: still say "not seen in game" for running machines, multiblocks, GUIs, JEI and Ponder.
- Fix real errors in the code or the generator (never hand-edit generated files, never loosen a gate). Then rerun the whole step.

## 5. Commit and publish

1. Stage by name (never `git add -A` blindly; no `run/`, `build/`, screenshots, `.claude/settings.local.json`). Local: `gradle.properties` is staged with the bump.
2. Commit: `feat(<system>): chat N - <features, comma separated>; JEI, advancement, guide` (small work: `fix(<system>): ...`, `docs(...)`, `chore(...)`). End with the Co-Authored-By line from the system reminder.

### 5A. Cloud: push, open the PR and merge it

The stamp of step 4 is for exact code, so commit everything (guide and plan too) and make sure the full check ran on that code. Write the PR text to a file in the scratchpad (what changed, checks with results, what was NOT verified, then the attribution lines from the system reminder), and run this **with `run_in_background` and `timeout: 7200000`** (CI takes 2-5 minutes, sessions that finish together wait in a line, about 5-8 minutes for each one ahead, and the script merges a moved `main` and reruns the full check by itself; you are called back when it ends):

```bash
tools/cloud_finish.sh "<system>: <features>" <body file>
```

It refuses dirty or unchecked code, commits the next free version number, pushes the branch, creates the PR (title + version) or updates the one that is open, waits for its turn, then until every CI check has passed, and merges it into `main`. Exit codes: `0` merged; `4` uncommitted changes or on `main`; `5` `main` kept moving for 90 minutes: run it again; `13` its turn did not come in 90 minutes: run it again later; `6` merging `main` hit a real conflict: resolve it on the branch, commit, full check, again; `8` no full `check_all` pass for this exact code, or the build or check failed after merging `main` (the output says which; fix the cause): run `python3 tools/precommit.py --check`, fix, again; `9` conflict markers; `10` the version could not be raised; `7` push or PR failed: report it, never force-push; `11` GitHub refused the merge: fix the cause it prints (a conflict: `--sync` and resolve it) and run the script again; `12` CI failed or did not finish: the PR stays open; read the failed job's log (`gh api repos/{owner}/{repo}/actions/jobs/<id>/logs`), fix the cause, full check, commit, run the script again. Never merge past a red check.

Do not ask the user before merging. Say in the report that the PR was merged, with the version and the `PLAYTEST:` line the script printed.

### 5B. Local

Read `.claude/skills/finish/local.md` and follow it: `tools/finish_merge.sh` merges into `main`, pushes and cleans up.

## 6. Report (under 12 lines)

Version, jar file name, commit hash and the PR link (local: merge hash and push result), checks and build run and results, what was NOT verified (visuals, Sable run, Ponder), plan and guide files touched, and the next chat of the plan if there is one (`/chat`) with the model + effort the plan file suggests for it.
