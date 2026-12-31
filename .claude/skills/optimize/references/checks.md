# Checks audit (area C of /optimize)

Read this only when the triage says the area needs work. The common steps (triage, report order, close out) are in `../SKILL.md`.

## Audit

A new check must clear all three bars, or it is not recommended:
1. **Evidence**: a bug that really shipped or got caught late (a `fix` commit, a "NOT verified" note, a memory leftover), or a CLAUDE.md / `guide/rules.md` rule a mistake could break silently. "It might be nice" is not evidence.
2. **Static**: decidable by reading files (JSON, lang, Java source, `javap`), not only by running the game. Client-only visuals are the smoke test's or a screenshot's job.
3. **Cheap and quiet**: under ~1 s on the cached `Ctx` (`ctx.java_files()`, `ctx.recipes()`, `ctx.lang()`), zero false positives on the current tree (real hits are fine: they are fixes).

Look in one batched message:
- **Escaped bugs**: `git log -i --grep='^fix' --format='%h %ad %s' --date=short -n 60`; drop fixes that already added a check, `fix(tools)`, pure balance/lang edits. For each remaining fix name the mistake as a *pattern*; two fixes of one class is strong evidence.
- **Rules with no enforcement**: read the bullets of `guide/rules.md` and name the check enforcing each (`python3 tools/check_all.py --list`, `guide/testing.md` "Safety scripts"). Known soft spots: the Sable rule outside `SableCompat`, "mixin must also load with Sable", hand-copied numbers outside `en_us.json` and `guide/systems/`.
- **Gotchas the docs name**: `grep -n -i 'gotcha\|crash\|only show\|silently\|never' guide/adding_blocks.md guide/architecture.md guide/testing.md | head -40`; each greppable "only shows in the client log" line is a candidate.
- **Leftovers**: `guide/plans/finished-updates.md`, `grep -rn 'NOT verified' guide`.
- **Log noise**: if `run/logs/latest.log` exists, `python3 tools/check_log.py 2>&1 | tail -30` (never start a client run just for this).
- **Existing checks' blind spots**: each docstring ends with "Not seen: ..."; a blind spot that a fix then hit is the best evidence. Prefer **extending** a check over a new file.

**Validate every candidate before recommending it**: write a throwaway scan in the scratchpad (not `tools/`) over the real tree and report hit count with 2-3 examples; run it on the pre-fix file (`git show <fix-sha>^:<path>`) to prove it fires on the bug it was born from; `grep -n -i '<pattern>' tools/check_*.py` to confirm nothing covers it; estimate runtime. Drop anything with no evidence, not static, unfixable false positives, or already covered.

## Report table

`| # | Proposed check | New file or extend | Bug class + evidence | Scans | Hits now | FP risk | Runtime | Rec. |` Say which of the three bars each clears; if none are recommended, write "No new checks needed" plus what you examined (fix commits reviewed, rules mapped to their check, closest rejects) and one line on what checks cannot see on purpose (client visuals).

## Apply

**C (new check).** Copy the closest sibling (`check_filter_items.py` for a Java regex scan, `check_tabs.py` for registration shape, `check_gates.py` for recipe/loot JSON): docstring with usage, `Errors:` list and `Not seen:` line; `NAME`, `PREFIXES`, `run(ctx)`; `sys.exit(cli(NAME, run))`; stdlib only; reads through `Ctx` caches; findings via `ctx.error(id, msg)` / `ctx.warn(...)` (warning while false positives are possible). Wire it: a line in `CHECKS` in `tools/check_all.py` (`LONGEST_FIRST` only if slow), a row in the `guide/testing.md` table, and a word in the CLAUDE.md "Validation & assets" line only for a cross-system rule. Deliberate exceptions go in `tools/check_allow.json`, never as a loosened pattern. Fix real hits first (in the generator if generated: `which_gen.py <path>`). Prove it fires on the pre-fix file.

Close out: per new check, what it flagged on the pre-fix file and how many findings the tree had.
