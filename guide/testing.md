# Testing

There are no unit tests, no permanent game tests and no linter. Verify a change by
building (`./gradlew build`), running the safety scripts (below), then launching the client
and checking the log with `python3 tools/check_log.py` (or by hand: grep for `/ERROR]`,
`InvalidInjection`, `Missing textures`, `Unable to`; the `minecraft:placeable` tag error
comes from TaCZ and is expected). Mixin changes also need a run with
`-Pwith_sable=true` (see `guide/systems/sable.md`; `check_log.py --sable` warns when Sable
was not loaded).

## Safety scripts (`tools/`)

Standard library only, run from the repo root. `python3 tools/check_all.py` runs them all
and prints one summary (exit 1 on any error); `--fast` skips the slow generator rerun (CI
runs `--fast` after the Gradle build), `--with-log` adds the log check, `--checks a,b`
picks some, `--only <substr>` and `--changed` narrow the report to a name or to files in
`git status`, `--no-warn` hides warnings, `--list` lists them. Every check also runs alone
(`python3 tools/check_<name>.py`, same options). Each module docstring lists its rules.

| Script | Catches |
| --- | --- |
| `check_assets.py` | blockstate / model / texture / loot / item-model references, bare `%` in lang, bad rotation angles |
| `check_gated_tags.py` | a recipe or Java check using `c:<form>/<metal>` where `gated/` is required |
| `check_json.py` | invalid JSON, duplicate keys (the parser silently keeps the last), BOM / non-UTF-8 |
| `check_recipes.py` | dangling own items / fluids / tags, `amount` vs `count` mixups, fluid ingredient shape, shaped pattern vs key, `chance` / `count` range, unregistered recipe types, duplicate files |
| `check_limits.py` | a recipe that goes over its class's limits and that the game rejects at load (Create's `validate()`): too many item / fluid inputs or outputs (`ReactingRecipe` allows 2 item ingredients), a `processing_time` or `heat_requirement` on a type that cannot take one. Limits come from the Java `getMax…Count` / `canSpecifyDuration` / `canRequireHeat` overrides (and `ChemRecipe.Kind` rows) and a table of Create's own types; the simple `if (...) errors.add(...)` rules of a class's own `validate()` (counts, `isEmpty`, `size() != N`) are evaluated too, and every step of a sequenced assembly is checked against its own type; rules that read other fields are not |
| `check_registry.py` | mixin config vs files, helper classes in the mixin package, mixin targets missing from the Create jar, `method = "..."` / `@Invoker` / `@Accessor` names missing from the target (`javap`), duplicate registrations, registered ids with no model / blockstate, stale assets |
| `check_tags.py` | tag entries that do not exist, tag cycles, the hand-listed advancement tags missing a metal / gem |
| `check_lang.py` | advancement and Java-named lang keys that are missing, Create tooltip `conditionN` / `behaviourN` gaps, `%d`, orphan name keys |
| `check_gates.py` | Blazesteel only consumed by Bulk Fluxing, no Bronze / Steel / Cast Iron / Thermal input in a base-tier Frontier recipe, Thermal gate (warning), sifting nugget-only and gravel-only-sifting, no intermediates in `c:dusts/*`, metal-free non-block loot. Ids and patterns in `tools/gates.json` |
| `check_guide.py` | stale Contents blocks, `tools/` / `guide/` / `src/` paths that no longer exist, renamed mixin and holder classes |
| `check_textures.py` | corrupt PNGs, animation frame sizes, `.mcmeta` errors, orphan textures (warning) |
| `check_generated.py` | reruns every `tools/**/gen_*.py` in a throwaway copy and fails when one rewrites a file (hand-edited or stale generator) or exits non-zero. ~70 s; order in `tools/generators.json` |
| `check_log.py` | a dev-run log: `/ERROR]`, `InvalidInjection`, `Missing textures`, `Unable to`, parse errors, grouped and counted; no mixins applied; stale log |

Deliberate exceptions go in `tools/check_allow.json` (`{"<finding id>": ["glob"]}`, matched
against the finding's file or key); `check_all.py` warns about entries that match nothing.
Prefer fixing the file. Shared code (cached JSON / lang / Java loading, tag helpers) is
`tools/_check_common.py`: a new check is a module with `NAME`, `PREFIXES` and `run(ctx)`,
plus a line in `CHECKS` in `check_all.py`.

## Temporary game tests

For logic that needs a real server world, write a temporary game test and delete it
before committing:

- A class annotated `@GameTestHolder(MODID)` + `@PrefixGameTestTemplate(false)`
  (NeoForge registers it automatically).
- An empty structure `.nbt` under `data/createevenmorerecipes/structure/` as its template.
- Run `./gradlew runGameTestServer` (no EULA needed).

Rules:

- Give each `@GameTest` its own `batch` when it builds outside its template.
- Never build over or power the structure block at relative (0,0,0).
- Use `FakePlayerFactory` (TaCZ breaks `makeMockServerPlayerInLevel`).
- Power kinetics with `create:creative_motor` and poll for results instead of
  asserting after a fixed tick count.
- The game-test server ticks much faster than real time, so anything on a wall clock
  (TaCZ's draw and fire cooldowns) needs a long `timeoutTicks`.

Per-system tips are in each guide under `guide/systems/`.
