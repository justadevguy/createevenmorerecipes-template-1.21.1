# Perf audit (area P of /optimize)

Read this only when the triage says the area needs work. The common steps (triage, report order, close out) are in `../SKILL.md`.

## Audit

Per warning, read only the flagged method (`java_outline.py <Class> -g tick`, then that range) and decide:
- **Cache**: a lookup whose answer never changes (`BuiltInRegistries.X.get(ID)`, a tag, a recipe type) moves to a `static final` / lazily-filled field, or is resolved once in `onLoad` / `lazyTick`.
- **Throttle**: a scan (`getEntities`, `betweenClosed`, `getRecipeManager`) runs every N ticks (`level.getGameTime() % N`, a cooldown field) or moves to `lazyTick`, when N ticks of delay cannot change behaviour players see (recipe start, item pickup range). Say the delay.
- **Leave** with `// perf-ok` and a reason: client-only ticks that must run every frame, code already behind an early return the regex missed, work whose result depends on the tick. A false positive goes in the report as "check blind spot" (fix the regex in `check_perf.py` instead of sprinkling `perf-ok`).

Also look once, by grep, at the hot paths `check_perf` cannot see (its docstring): renderer `renderSafe` / Flywheel `beginFrame` allocations, and `getBlockEntity` neighbour loops in tick. Recommend only with a concrete per-tick cost (calls per tick x block entities likely placed). Never change timings, recipe durations or numbers JEI/lang quote.

## Report table

`| # | Class.method:line | Work per tick | Verdict (cache / throttle / leave) | Fix | Risk | Rec. |` Risk `low` for a cache, `medium` for a throttle (needs `check_boot.py`, say what a player could notice).

## Apply

**P (perf).** One class per edit, behaviour unchanged (same ids, timings players see, saved NBT). A throttle that delays something visible is noted in the system's guide. After all P edits: `python3 tools/check_perf.py` shows the warning gone, `build_quiet.py`.

Close out: warnings before/after.
