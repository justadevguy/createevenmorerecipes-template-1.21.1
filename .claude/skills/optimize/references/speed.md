# Check speed audit (area S of /optimize)

Read this only when the triage says the area needs work. The common steps (triage, report order, close out) are in `../SKILL.md`.

## Audit

What decides the wait: `generated` is most of a full run and its generators already fill every core, so the full run gets shorter by about (seconds saved in generators) / (cores); a faster ordinary check mostly helps `--fast`, which every iteration uses. **Bar: ~3 s of wall time off the full run or ~2 s off `--fast`**, one candidate or several with the same fix. Below that, leave it.

1. **Find the cost, do not guess**: profile the slow ones alone, `python3 -m cProfile -s cumtime tools/check_<name>.py --no-warn 2>&1 | head -40`. A generator writes files, so profile it only on a clean `git status` and look at `git status` again afterwards (a run must leave it clean).
2. **Usual causes, best first**: the same files read, globbed or parsed again instead of through the `Ctx` caches (`ctx.load`, `ctx.json_text`, `ctx.files`, `ctx.java_files()`); a subprocess per file (`javap`, `git`) that could be one call or a cache in `build/` keyed by the jar or file; a regex compiled or a whole-tree scan repeated inside a loop; an image drawn or re-encoded again for each copy; one long script that could be two independent ones (the pool cannot split a single generator); a slow name missing from `LONGEST_FIRST`; a cost shared by all generators (imports in `genlib.py`), where 0.05 s each counts hundreds of times.
3. **Boot, client and compile** (`check_boot.py`, `check_client.py`, `build_quiet.py`) print their own seconds: compare with the table in `guide/cloud.md` when this session ran them anyway; run `check_boot.py` for its time only if the user asked for `speed`.

**Never** make a check faster by checking less: no skipped files, sampled input, raised thresholds, moving a check out of the full run, `--fast` where the full run is required, or more workers than cores. A cache needs a key that changes with everything the result depends on; if you cannot name that key, do not cache.

## Report table

`| # | Check or generator | Seconds now (wall / CPU) | Cause (from the profile) | Fix | Saved (full run / --fast, estimate) | Risk | Rec. |` Above it one line: wall time of the full run now vs the baseline. Risk `low` (same work done once), `medium` (a cache: name its key).

## Apply

**S (check speed).** One check or generator per edit; its findings must stay exactly the same. Before the edit save `python3 tools/check_<name>.py --allow-report > <scratchpad>/before.txt`, after it `diff` the same command's output (empty). Then prove it still catches its error: break one file on purpose, see the finding, undo it. For a generator: `python3 tools/check_generated.py --script <name>` passes and `git status` shows only the script.

Close out: `python3 tools/check_times.py --run` with nothing else running: wall time and the changed checks before/after. Then `--save` the new baseline (only on a passing run, and also when a slowdown is accepted: say which), refresh the table in `guide/cloud.md` if a number there moved, and add every rejected candidate with its reason to "Looked at and left (check speed)" in `guide/testing.md`.
