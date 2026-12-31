# Token audit (area T of /optimize)

Read this only when the triage says the area needs work. The common steps (triage, report order, close out) are in `../SKILL.md`.

## Audit

Per-session cost is what matters most (CLAUDE.md, MEMORY.md index, skill descriptions are paid every session and every subagent); then per-use (a tool that avoids a 20k-token Read); then one-offs. Check, with your own reading beyond the script:

1. **CLAUDE.md**: for each section, "does every session need this, or only sessions touching one system?". Candidates: lists duplicating `guide/rules.md`, per-system numbers, the token-tools line. A **procedure** only some sessions run belongs in a skill with a one-line pointer left; plain reference text belongs in a guide. Keep what prevents an expensive mistake (generated files, gates, Sable, validation commands). Give a before/after token count per cut and the replacing pointer.
2. **Memory** (`~/.claude/projects/<slug>/memory/`): index lines over ~200 chars; finished plans (all chats merged) that shrink to a few lines or move to `archive/`; memories duplicating CLAUDE.md or `git log`; stale index lines (verify with `git log --grep`). Memory files are shared by concurrent sessions: re-read right before each edit, replace small spans, re-check `MEMORY.md` afterwards.
3. **Files with no tool** (`!!`): would a helper like `lang_find.py` / `tag_find.py` pay for itself, or is the fix "read the generator" (`which_gen.py`, `guide/generated-files.md`)? Consider a deny rule for files nobody should read whole.
4. **Search traps**: dirs of thousands of tiny JSONs, `.claude/worktrees/`. Does CLAUDE.md or a guide say to scope searches / use `reg_find.py`?
5. **Noisy commands** in the sessions sample with no quiet wrapper (`build_quiet.py`, `check_all.py --fast --changed --no-warn`, `git log -n`, `git diff --stat`, `-q` on `git worktree add`). Confirm a flag exists with `<cmd> -h`.
6. **Guides**: contents blocks (`gen_guide_toc.py`), splits past ~20k tokens, finished one-off plans to `guide/archive/`.
7. **Habits** in transcripts: whole-file Reads where `java_outline.py` / `py_outline.py` + a range would do, subagents for small work, reading generated output instead of the generator, full check where `--fast --changed` was enough.
8. **Model/effort**: compare the `Models:` line with `guide/model-choice.md`; only suggest what the guide already allows. `token_audit.py history` shows the effort and thinking tokens of each chat.
9. **Auto-compact window** (`token_audit.py window`): per model, peak context percentiles vs the `autoCompactWindow` in settings (per-model entries in `~/.claude/settings.json` `modelSettings`, top-level key, or the ~400k auto default). Report the numbers and the script's verdict (it replays the sessions with smaller windows and prints net USD); say the trade-off (a lower window cuts cache reads, but compacting mid-feature loses exact file contents). The saving is a best case (files read again are not counted): label it. Apply only if the user picks it, by editing that model's `autoCompactWindow` (or `/autocompact <n>`); never edit settings unasked.
10. **Skills**: count real use (`grep -oh '<command-name>/[a-z-]*' ~/.claude/projects/<slug>/*.jsonl | sort | uniq -c | sort -rn`, and the `"name":"Skill"` calls). Add a skill only for a repeated sequence whose body would exceed ~500 tokens and run in several sessions; remove or shorten one with no use in ~20 transcripts (rare audits excepted) or a description over ~80 tokens.

Never suggest weakening a gate, a validation or "generated files: never hand-edit" to save tokens.

## Report table

`| # | Finding | Tokens saved (per session / per use / one-off, say which and the source) | Effort | Proposed change | Rec. |` A new helper names its file, CLI (style of `lang_find.py`) and what it prints.

The Token part of the report also has:

1. If T was audited: one savings table with columns Recommended / All items and rows Per session, Per use (number of uses assumed), One-off, **Per week** (session x sessions/week from the `Cadence:` line + uses + one-offs; when that line says TOO EARLY, leave out every weekly number and say why). One line under it: the per-session saving as a % of always-loaded context and as cache-read tokens (context saved x turns/session) vs an average session's cache-read volume. Sum only numbers shown, mark rough ones `~`; money goes in item 4.
2. If T was audited: **tokens and dollars saved per token family.** Run `python3 tools/token_audit.py cost` once (prices come from `tools/token_prices.json`; it prints their date, the per-session and per-request averages, and the effective $ per million tokens of each family at the model mix of the sampled sessions). Then:
   - **Split every estimated saving into the three families** (the script prints the same rules): **cached input** = cache reads, **input** = fresh input plus cache writes, **output**.
     - Cut of S tokens from always-loaded context (CLAUDE.md, MEMORY.md index, skill descriptions; each subagent pays them again): input S (written to cache once) and cached input S x (requests per session - 1). Output 0.
     - Tool result or file read that gets smaller or disappears, R tokens per use: input R and cached input R x the requests that still follow it (half the session's requests on average; `token_audit.py sessions` prints the USD of the biggest calls with this already counted). Output: only the tokens of calls added or removed.
     - Requests avoided (batching, merged lookups): per request, one average request of each family from the script's "Per request (average)" line. An upper bound.
     - Auto-compact window change: cached input only, from the `window` figures.
     - One-offs (moving a finished plan, a one-time rewrite): input only, unless the text is re-read each session.
   - **Price with the script, not by hand**: one call with one `--saved` entry per column, e.g. `python3 tools/token_audit.py cost --saved rec-session:cached=2.4M,input=60k,output=0 rec-week:... all-session:... all-week:...` (`k` / `M` suffixes; rows print tokens and USD per family plus the total).
   - **Print two tables, Recommended and All items**: rows Cached input, Input, Output, **Total**; for each of 1 session and 1 week (the `Cadence:` line turns session into week, as in item 1) the columns `tokens saved | $ saved`; the Total row's dollars are the **total cost saved**. Under them: the effective rates used, the price date, and the saving as a % of an average session's cost (the script's "$X in all" per session).
   - Label it an estimate (`~` on rough token counts); say so if the script lists a model as NOT PRICED says `DRIFT` in its check against Claude Code's own cost record, or the price date is over 90 days old (refresh `tools/token_prices.json` from the current pricing page before quoting dollars).

## Apply

**T (token).** New helper: `tools/`, stdlib only, usage in the module docstring, tested on a real file, added to the token-tools line in CLAUDE.md (keep it short) and the tool list in `guide/testing.md`. CLAUDE.md/guide cuts: move the full text into the guide that should hold it *before* deleting it from CLAUDE.md, leave a one-line pointer. Memory cuts: edit or delete the file and fix its index line. Settings: only the rule the user chose.

Close out: re-run `python3 tools/token_audit.py context`; report before/after tokens and the realised total next to your estimate (recommended vs all) per session, day and week, and the realised dollars for the measured items (`token_audit.py cost --saved ...` with the measured cached input / input / output). Measured numbers (file sizes, always-loaded context) are realised; per-use numbers stay assumptions until sessions have run, so label them.
