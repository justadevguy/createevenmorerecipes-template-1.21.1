---
name: optimize
description: One-shot repo optimizer. Triages token usage, tick-time performance, missing safety checks, duplicated code and how long the checks take, skips any area that is already fine (with a one-line reason), audits the rest in depth, and reports one ranked plan. Use when the user types /optimize or asks to optimize or tidy the repo.
---

The user typed `/optimize`. This one skill replaced the separate `/token`, `/checks` and `/efficiency` audits: **triage all five areas cheaply, skip the ones that need nothing, audit the rest, report once, apply only what the user picks.** Measure before judging; never guess from file names. Write nothing before the user picks (CLAUDE.md edits change behaviour, so never trim it unasked).

Arguments (all optional):
- `token`, `perf`, `checks`, `efficiency` or `speed`: run only that area (still triaged, so it can still skip).
- `force`: skip the triage gate and audit every selected area in depth.
- anything else is a path regex or system name (`ponder`, `redstone/`) passed to the efficiency scan.

Area IDs used in the report: **T** (token), **P** (perf), **C** (checks), **E** (efficiency), **S** (check speed: how long `check_all.py` takes; **P** is the mod's own tick time). Items are numbered `T1`, `P1`, `C2`, `E3`, ...

**Default answer per area is "nothing to do".** An audit that invents work is a regression: a new check costs run time on every `check_all.py`, a perf "fix" on a cold path only adds risk, a wrong abstraction costs more than copy-paste, and a trimmed CLAUDE.md that loses a rule costs a bug. Only recommend what clears that area's bar (below).

## 1. Triage (ONE Bash call, all five areas)

```bash
cd <repo root>; [ "$(git rev-parse --is-shallow-repository)" = true ] && git fetch -q --unshallow origin   # cloud clones are shallow: the baselines below need the history
echo '== TOKEN'; python3 tools/token_audit.py context 2>&1 | head -60; python3 tools/token_audit.py files -n 8 2>&1 | grep -E '!!|NO TOOL' | head -12; python3 tools/token_audit.py guides -n 6 2>&1 | head -20; python3 tools/token_audit.py sessions --sessions 5 -n 6 --full 2>&1 | grep -E 'Cadence|Models|Effort|Failed calls|batch_guard: |Output tokens|by kind|[Ww]hole-file|3\+ times|USD' | head -20
python3 tools/token_audit.py window 2>&1 | grep -E '^  claude|window now|verdict' | head -12; python3 tools/token_audit.py batching 2>&1 | grep -E 'Verdict|no sessions|could have been merged'
echo '== PERF'; python3 tools/check_perf.py 2>&1 | sed 's#src/main/java/com/more_recipes/even_more_recipes/#~/#' | tail -15
echo '== CHECKS'; C=$(git log -1 --no-merges --format=%h -i -E --grep='^feat\(tools\): check_|^[a-z]+\(optimize\)'); echo "last check commit: $C ($(git log --oneline $C..HEAD | wc -l) commits ago)"; echo "fixes since:"; git log $C..HEAD -i --grep='^fix' --format='%h %s' | grep -v -i 'fix(tools)' | head -12; echo "rule edits since:"; git log $C..HEAD --format='%h %s' -- guide/rules.md | head -8; echo "NOT verified notes: $(grep -rn 'NOT verified' guide --include='*.md' --exclude-dir=archive | wc -l)"; ls tools/check_*.py | wc -l
echo '== EFFICIENCY'; python3 tools/dup_find.py -n 8 --min-files 2 2>&1 | sed 's#src/main/java/com/more_recipes/even_more_recipes/#~/#' | head -45; E=$(git log -1 --no-merges --format=%h -i -E --grep='efficiency|dedup|^refactor\(optimize\)'); echo "last dedup commit: $E"; git diff --shortstat $E..HEAD -- src/main/java | tail -1
echo '== SPEED'; python3 tools/check_times.py -n 5 || python3 tools/check_times.py -n 5 --run   # reads the last full run; about 45 s when there is none
```

**Speed numbers**: `check_times.py` names what to run first when the build is missing (a fresh cloud VM); do that, never time a run without it (a run with failing generators takes minutes). On `verdict: not comparable`, or `slower` from a stored run (something may have run beside it), run it once more with `--run` and use that. Nothing else may run beside a measurement.

The baselines are commit-message searches, not "last commit touching `tools/check_*.py`": feature chats edit check files all the time, and a path baseline resets on every one of them. `token_audit.py` section names and flags may drift: if a grep above prints nothing, run that part unfiltered once before concluding "no signal". Confirm flags with `<tool> -h`, never guess.

**Cloud sessions** have no older transcripts and no memory folder: `sessions`, `window`, `batching`, `cost` and the skill-use count see only the chats of this container. Judge Token by the always-loaded context (the MEASURED first request too: what is not recorded there is mostly tool definitions, which the user shrinks by turning off unused connectors), the `!!` files and the guides, give savings in tokens only (no per-week or dollar tables), and say so; the transcript parts need a local run.

### Verdict per area

**Token needs work** if ANY of these shows (otherwise skip):
- always-loaded context (CLAUDE.md + MEMORY.md + skill descriptions) grew past ~4k tokens, or a CLAUDE.md line over 600 chars is a list a guide already holds (`guide_find.py <term>`);
- a `!!` / `NO TOOL` big file, a guide with no contents block, or a guide past ~20k tokens that is not split;
- an index line over ~200 chars, a finished plan still big in memory, or a memory line the git log contradicts (says "not built" while the merge exists);
- the `window` verdict for a model you use says "consider" (window reached by under 5% or over 25% of sessions, with over 3% of reads above the suggestion);
- the `batching` verdict is anything but "too early" / "no sessions" and the batching-baseline memory has no conclusion recorded yet (report the numbers, then record them there);
- the sessions sample shows a whole-file Read of a file over 6k tokens, the same file Read 3+ times in one session, a Bash command with big output and no quiet wrapper, or a Batchable mix repeated across 3+ sessions.

**Perf needs work** if `check_perf.py` prints at least one warning (each is unthrottled work in a `tick` / `serverTick` / `randomTick` method with no `// perf-ok`). Zero warnings: skip, say so.

**Checks need work** if ANY of these shows:
- 2+ non-tooling `fix` commits since the last check commit that look like one *pattern* (same mistake class), or one that shipped a gate/rule break;
- an edit to `guide/rules.md` or a new gate/rule line in CLAUDE.md since the last check commit with no check named for it;
- a new `NOT verified` note a script could decide.

If there are zero fix commits and zero rule edits since the last check commit, skip: say how many commits ago the last check landed.

**Efficiency needs work** if the top clusters contain at least one that clears the bar: **3+ copies, or 2 copies of 30+ lines**, differing only in names/ids/numbers/textures, with one obvious home and **over ~40 net lines saved**, and not in a "leave alone" category (`references/efficiency.md`). Skip if every top cluster is a mixin, Ponder scene, renderer/Flywheel visual, generated file, separate-`BlockEntityType` pair, or already diverged in numbers/gates; also skip if `git diff --shortstat` since the last dedup shows under ~300 changed Java lines (little new code to duplicate) and the top clusters are all ones the guide `architecture.md` "Shared bases and kits" already judged (its folded bullets, and its "Looked at and left" line for rejects: never re-propose a reject unless its reason no longer holds).

**Speed needs work** if ANY of these shows (otherwise skip, quoting the wall time and the baseline):
- `verdict: slower`, unless every line of it is a new check or generator that costs what it should;
- a check other than `generated` over ~8 s of CPU, or one generator over ~8 s;
- `timing:` lines (`--run` only) with plain reruns over ~3 s, or `copies` + `comparison` over ~10 s.

`no baseline` for this machine is not a reason to audit: offer `--save` in the report. Skip whatever the "Looked at and left (check speed)" line of `guide/testing.md` already judged.

### Print the triage as this table before going deeper

| Area | Verdict | Evidence (numbers from the run above) |
| --- | --- | --- |
| Token | audit / skip | one line |
| Perf | audit / skip | one line |
| Checks | audit / skip | one line |
| Efficiency | audit / skip | one line |
| Speed | audit / skip | one line |

A skipped area gets its row and **nothing else**: no deep scan, no recommendations. One sentence of reason with a number ("always-loaded context 3.4k, no `!!` files, no repeated session habits: nothing worth cutting"). If all five skip, the run ends here with that table and "Nothing to optimize."; offer `/optimize force` in one line.

## 2. Deep passes (only audited areas; batch independent reads in one message)

Do the audited areas in order **E, P, C, T** in your head, but issue their reads together. Main agent only: each subagent re-pays CLAUDE.md and the brief, and these passes are mostly measurement.

Read only the files of the audited areas, in one message, from `.claude/skills/optimize/references/`: `token.md` (T), `perf.md` (P), `checks.md` (C), `efficiency.md` (E), `speed.md` (S). Each holds the audit steps, the columns of its report table, and how to apply and close out its items.

## 3. Report (one message)

1. The triage table (every row, skipped ones included).
2. For each **audited** area only, a ranked table, biggest value first, with IDs. Name files by package, not every copy. Mark **Rec.** yes/no (a "no" row is validated but left alone, with the reason). Include things you checked that were already fine in one line. The columns, and the Token savings tables, are in the area's reference file.
3. **Cross-area conflicts** in one line each, if any (e.g. an E extraction edits a guide section that a T cut also trims; a new C check adds a word to the CLAUDE.md validation line that a T cut removes).
4. End with the question in its own paragraph: "Apply which? (IDs, e.g. `T1 P1 C1 E2`; default = every Rec. yes)". Then stop.

## 4. Apply (only what the user picks)

**First, before any edit, whatever was picked:** cloud: stay on the session branch; local: a worktree (`git worktree add -q ../optimize-<topic> -b optimize-<topic>`, tell the user; CLAUDE.md: every file-changing task, memory-only edits excepted).

**Order: E, then P, then C, then S, then T.** Refactors change what perf and the new checks see; new checks add time, so speed comes after them; token numbers must be measured last because E and C edit guides and CLAUDE.md.

Each area's **Apply** section says how to make its edits.

**Then, once, in one Bash call**: `python3 tools/gen_guide_toc.py; python3 tools/check_all.py --no-warn 2>&1 | tail -40; python3 tools/check_boot.py 2>&1 | tail -15` (add `python3 tools/check_all.py --checks guide` after guide edits; `check_boot.py --sable` only if a mixin changed). `git status` must show no stray generated-file changes.

**Close out.**
- Each applied area's own close-out line (last line of its reference file).
- Commit per area with the `(optimize)` scope where there is no better one, so the triage baselines find the run: `refactor(optimize): ...`, `perf(optimize): ...`, `feat(tools): check_<name> - <what it catches>`, `perf(tools): ...` for S (not `(optimize)`, which would reset the Checks baseline), `chore(token): ...`). Then run `/finish` yourself (CLAUDE.md: do not wait to be asked). If the user picked nothing, change nothing and do not run `/finish`.
