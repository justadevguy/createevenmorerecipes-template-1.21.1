---
name: faster-checks-plan
description: "Faster check_generated plan, 2026-12-21: break the serial en_us.json lang chain (~120 generators) with per-generator lang fragments + one merge step (option 1), 2 chats (trace/design Sonnet medium, convert Opus high); target full check_all ~95-115 s -> ~30-40 s"
metadata:
  node_type: memory
  type: project
  chat_topic: FasterChecks
  originSessionId: 520a40e9-3801-499b-b9d4-af8d12301a51
  modified: 2026-12-21T21:49:14.468Z
---

Planned 2026-12-21 after the question "why is check_all without --fast slow, can it be faster?". Tooling work only (no gameplay features): `tools/check_generated.py`, `tools/_gen_trace.py`, `tools/generators.json`, `tools/lang_add.py`, the generators' lang helpers (`culinary_common.py`, `fluids/decor_common.py`, `fluids/fluids_decor_common.py`, `fluids2/x5_common.py`, ...). Not an update with blocks: `/chat faster-checks` still works; skip guide systems, JEI, Ponder.

## Measurements (2026-12-21, machine load average 8-12 on 12 cores, so noisy)
- Full `check_all` is slow only because of `check_generated` (reruns all 356 `gen_*.py` in a throwaway clone and diffs hashes). `--fast` skips it.
- Two runs: 95 s and 114 s wall (docstring's "~40 s" is stale). Clone 11 s, generators 77 s wall (103 s of summed work, 12 jobs), final pass 2 s. `CHECK_GENERATED_TIMING=1` prints this split. Per-generator seconds are in `build/check_generated_deps.json` (`plan`, `deps`, `seconds`).
- Critical path of the dependency graph is 59 s: a chain of ~120 generators (gen_ore_recipes -> fabrication -> hardware -> alloys -> components -> culinary -> deepfreeze -> fluids* -> frontier2 -> gemworks -> ... -> trades -> traps -> gen_ponder_lang), almost all with exactly 1 dependency. 12 cores sit idle on it. Single generators are at most ~4 s (`gen_smallparts` 3.9, `gen_hardware_recipes` 3.4), median 0.18 s.
- HYPOTHESIS, NOT YET CONFIRMED: the chain exists because ~68 generators (plus shared helpers) read-modify-write the 3.3 MB `src/main/resources/assets/createevenmorerecipes/lang/en_us.json`, so the tracer orders them. Chat 1 must confirm with traces before any refactor.

## DONE 2026-12-21, merged as v1.0.231 (one session; option 5, NOT the lang fragments)
Unordered generator runs in a write sandbox (`tools/_gen_sandbox/sitecustomize.py`), suspects rerun alone without it; whole-directory `clonefile` for the copy; `json` / `textures` / `assets` / `gated_tags` share one read of the tree. Usage: `guide/testing.md`. check_generated 207-304 s -> 16 s (load ~11) / 27-40 s (load 24-31); `--fast` 30-35 s -> 13 s. 10 of 10 planted faults caught. Found and fixed: gen_kiln_recipes, gen_fabrication_recipes and gen_fluid_recipes deleted other generators' files when run alone.
Not done on purpose: lang fragments (~10 % gain), skipping unchanged generators (a stale cache could hide drift). Possible later: regex-heavy `bus`, `jei`, `advancements` (~4-10 s each, run in parallel).

## UPDATE 2026-12-21 (evening): lang hypothesis DISPROVED, better option 5 found (user has not chosen yet)
Traced all 366 generators, machine load 17-30, so compare ratios only:
- Critical path 109.8 s; with `en_us.json` removed from the graph still 100.6 s. Option 1 alone would gain ~10 %.
- Real blockers: 28 "opaque" generators (they spawn `lang_add.py` / `tag_add.py`), each a full barrier plus a stat walk of the whole copy in the main thread; and other shared files/listings.
- No usable `build/check_generated_deps.json` (new worktree, or any generator added/removed) = fully SERIAL run: 304 s vs 207 s parallel.
- **Option 5, prototyped:** the check passes only if every generator leaves the tree unchanged, so order is not needed if identical writes never touch the disk. Shim `open(..., "w")` in `_gen_trace.py` (buffer, compare on close, temp file + `os.replace` only if different; child processes via a `sitecustomize` on PYTHONPATH) and run with no dependency graph. 207 s -> 59 s at the same 8 jobs; 2 of 2 planted hand edits caught. NOT finished: false gen-fail / "deletes" findings from generators that delete then rebuild a dir (5 use rmtree: frontier/gen_kiln_recipes, gemworks/gen_gemworks_recipes, quartz/gen_quartz_decor, quartz/gen_quartz_recipes, redstone/gen_redstone_recipes; others may unlink). gen_kiln_recipes wipes `kiln_firing/trades/*`, which other generators rebuild. Those need their own ordered phase or copy; keep the serial run as fallback on any finding.
- Fast set: 30-35 s under load. `json` re-reads all 38k JSON files after the preload read them, `textures` re-reads 21k, `assets` and `gated_tags` are subprocesses that cannot share the cache.

## Options considered (user picked 1)
1. **Per-generator lang fragments + one merge step (chosen).** Each generator writes its own small fragment, a final step builds `en_us.json`; chain disappears; also speeds normal lang edits. Output must stay byte-identical (check_generated flags drift). Est. 30-40 s full run.
2. Private lang copies + ordered replay inside `check_generated` only: est. a few s slower than 1, generators that READ existing keys are non-commutative so part of the chain stays; lower risk.
3. Small wins: clone fewer files (`guide/` etc.), cache final-pass hashes, fix the stale "~40 s" docs.
4. Skip generators whose recorded reads are unchanged (cache a clean result per generator): a few seconds after a small change, but a stale cache could hide drift.
User asked for a plan for option 1 only; options 3 and 4 are optional add-ons for a later chat (4 combines with 1).

## Chats (sequential, each merged via /finish before the next)
1. **Chat 1, Trace and design (Sonnet medium, new framework).** (a) With a throwaway clone (`check_generated.py --keep`) trace which generators read/write `en_us.json`, and whether anything else (e.g. `lang_add.py`, `gen_ponder_lang.py`, `gen_guide`, shared tag files) also forms chains; list generators that READ existing keys (those block the plan); (b) design the fragment format (e.g. `tools/lang_parts/<generator>.json`, or a `lang_part()` helper in a shared module) and the merge step with a deterministic key order that reproduces the current `en_us.json` byte for byte; decide how `lang_add.py` and `check_lang` keep working (hand-added keys vs generated ones); (c) convert the shared helpers and ONE pilot generator family (e.g. culinary) and prove `check_generated` shows 0 drift and the timing improves; write findings into this memory.
2. **Chat 2, Convert the rest (Opus high; Sonnet medium if chat 1 shows it is mechanical).** Convert the remaining generators in batches of ~20, running `check_generated.py --script <family>` after each, then the full `check_all.py`; update `guide/generated-files.md`, `guide/testing.md` (stale "~40 s", new lang workflow), `CLAUDE.md` token-saving tools line if `lang_add.py` changes; regenerate `generators.json` order if needed; record before/after timings. Optional add-ons if the user wants them: option 3 and option 4.

## VERIFY before building
- Chat 1: `python3 tools/which_gen.py src/main/resources/assets/createevenmorerecipes/lang/en_us.json` (who writes it) and `python3 tools/lang_find.py` / `lang_add.py` behaviour (never Read or hand-Edit en_us.json: 1.7 MB per CLAUDE.md, 3.3 MB on disk now); `tools/generators.json` structure (4 keys); `tools/_gen_trace.py` `opaque` handling (a generator that spawns a process is a barrier: some chain edges may come from that, not lang).
- Key order in `en_us.json` (sorted? insertion order?) decides whether the merge can be a plain sorted union.
- `check_lang` / `lang_add.py -f` and the "en_us.json merge conflict: take main's, re-add keys with `lang_add.py -f`" workflow from other plans must keep working.

## Rules that bite
A run must leave `git status` clean after generators; never hand-edit generated files; run the full `check_all.py` once before `/finish`. Machine was busy during measurement: re-time on a quiet machine before quoting numbers. Do the work in a worktree, never on main.
