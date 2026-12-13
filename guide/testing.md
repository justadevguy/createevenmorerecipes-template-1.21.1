# Testing

There are no unit tests and no linter, but a small permanent game test suite (below). Verify a change by
building (`./gradlew build`), running the safety scripts (below) and `python3 tools/check_boot.py`
(boots a headless server and runs the smoke tests, ~30 s), then launching the client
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

**Iterate cheap, finish full.** The full run is about 40 s (the `generated` check reruns 229 generators in a throwaway copy)
and prints every long-standing warning. While working use `check_all.py --fast --changed --no-warn` (about 7 s) or `--checks recipes,lang`;
run the full check once before you finish or commit. Compile with `python3 tools/build_quiet.py` (prints `OK` or only the javac errors,
full log in `build/quiet-build.log`). `tools/lang_find.py` and `tools/lang_add.py` search and edit `en_us.json` without reading it;
`tools/guide_find.py` and `tools/guide_section.py` do the same for the guides.

| Script | Catches |
| --- | --- |
| `check_assets.py` | blockstate / model / texture / loot / item-model references, bare `%` in lang, bad rotation angles |
| `check_gated_tags.py` | a recipe or Java check using `c:<form>/<metal>` where `gated/` is required |
| `check_json.py` | invalid JSON, duplicate keys (the parser silently keeps the last), BOM / non-UTF-8 |
| `check_recipes.py` | dangling own items / fluids / tags, `amount` vs `count` mixups, fluid ingredient shape, shaped pattern vs key, `chance` / `count` range, unregistered recipe types, duplicate files |
| `check_limits.py` | a recipe that goes over its class's limits and that the game rejects at load (Create's `validate()`): too many item / fluid inputs or outputs (`ReactingRecipe` allows 2 item ingredients), a `processing_time` or `heat_requirement` on a type that cannot take one. Limits come from the Java `getMax…Count` / `canSpecifyDuration` / `canRequireHeat` overrides (and `ChemRecipe.Kind` rows) and a table of Create's own types; the simple `if (...) errors.add(...)` rules of a class's own `validate()` (counts, `isEmpty`, `size() != N`) are evaluated too, and every step of a sequenced assembly is checked against its own type; rules that read other fields are not |
| `check_registry.py` | mixin config vs files, helper classes in the mixin package, mixin targets missing from the Create jar, `method = "..."` / `@Invoker` / `@Accessor` names missing from the target (`javap`), duplicate registrations, registered ids with no model / blockstate, stale assets |
| `check_mixins.py` | deep `javap -s` verification of `@Mixin`, `@Shadow`, `@Invoker`, `@Accessor`, `method = "..."` descriptors, and `@At(target = "...")` descriptors across all cached jars (Create, Ponder, Flywheel, Registrate, TaCZ, JEI, Sable, NeoForge); missing `remap = false` |
| `check_tags.py` | tag entries that do not exist, tag cycles, the hand-listed advancement tags missing a metal / gem |
| `check_lang.py` | advancement and Java-named lang keys that are missing, Create tooltip `conditionN` / `behaviourN` gaps, `%d`, orphan name keys |
| `check_gates.py` | Blazesteel only consumed by Bulk Fluxing, no Bronze / Steel / Cast Iron / Thermal input in a base-tier Frontier recipe, Thermal gate (warning), sifting nugget-only and gravel-only-sifting, no intermediates in `c:dusts/*`, metal-free non-block loot. Ids and patterns in `tools/gates.json` |
| `check_progression.py` | full-mod recipe graph reachability from base resources, cross-recipe metal/gem/alloy rank cycles, global 10x yield cap, and gate-bypass simulation (Blazesteel, Galvanizing, Blast Furnace, Thermal) |
| `check_numbers.py` | hand-copied numbers in `en_us.json` (ore/gem ladder yields, tank capacities) and `guide/systems/*.md` constant annotations against Java and `tools/ore_yields.py` |
| `check_balance.py` | raw-item BOM cost comparison across Compressed / Parallel / Routed tiers (`--table` prints full tier-ratio table) |
| `check_jei.py` | own recipe types registered in `compat/jei/` with `recipe.<id>` title keys and catalysts, `*Info.java` lang keys, `.tooltip.summary` resolution and BE machine coverage |
| `check_jei_text.py` | JEI categories showing raw lang keys: `.build("name")` on a Create category builder (title shows `create.recipe.name`) and `Component.translatable(heat.getTranslationKey())` (heat shows `recipe.heat_requirement.*`) |
| `check_advancements.py` | advancement parent cycles, criterion/icon/trigger/reward references, BE machine progression coverage |
| `check_ponder.py` | `ponder/scenes/` packages in `tools/gen_ponder_lang.py` and `KineticPonderScenes`, missing/unused `.nbt` structures, `forComponents` targets, Ponder lang keys |
| `check_loot.py` | `minecraft:mineable/*` coverage, `data/minecraft/tags/block/` entry refs, `survives_explosion`, single-drop mismatches |
| `check_unused.py` | unreferenced models, orphan block loot tables, skipped entries in `tools/generators.json` |
| `check_bus.py` | a `DeferredRegister` never attached to the mod event bus, and a `register(IEventBus)` method nothing calls (a sub-holder missing its one-line hook: its entries stay unbound and the first `.get()`, often a client renderer, crashes with "unbound value"; a server boot can miss it) |
| `check_perf.py` | unthrottled world/entity/recipe scans, collection/stream allocations, or capability/registry lookups inside `tick`/`serverTick`/`clientTick` (`// perf-ok` suppresses) |
| `check_version.py` | `gradle.properties` semver and `mod_id`, `create_version_range` `[6.0.10,6.1)` cap, `neoforge.mods.toml` placeholders and required/optional dependencies |
| `check_guide.py` | stale Contents blocks, `tools/` / `guide/` / `src/` paths that no longer exist, renamed mixin and holder classes |
| `check_occlusion.py` | blocks with a non-full-cube model whose registration lacks `.noOcclusion()` (neighbour faces get culled, sky shows through, e.g. Hot Blast Stove); follows Properties helpers / constants |
| `check_tabs.py` | JEI shows only what is in a creative tab, and NeoForge throws on an item added twice, which makes JEI drop the whole Create tab (1.0.50 shipped like that): an item or `X.tabItems()` listed twice in the Create-tab branch of `addCreative`, a direct `event.accept(` there (must be `out.accept(`), a subclass of a Create BlockItem that fixes its block (BeltConnectorItem) without a `registerBlocks` override. Items in no tab are the smoke test's job |
| `check_textures.py` | corrupt PNGs, animation frame sizes, `.mcmeta` errors, orphan textures (warning) |
| `check_generated.py` | reruns every `tools/**/gen_*.py` in a throwaway copy and fails when one rewrites a file (hand-edited or stale generator) or exits non-zero. ~35 s: the checks run side by side in forked workers sharing one preloaded cache (`--serial` turns that off); `check_generated` records each generator's file reads/writes (`tools/_gen_trace.py`) in `build/check_generated_deps.json` and runs independent generators in parallel, verifying afterwards that no generator saw a file written out of order (else it reruns serially; `--serial` rebuilds the graph; `--jobs N`). `check_mixins` keeps parsed `javap` output in `build/check_mixins_javap.json` (dropped when a jar changes). Order in `tools/generators.json` (runs in nightly / `tools/**` PR CI) |
| `check_log.py` | a dev-run log: `/ERROR]`, `InvalidInjection`, `Missing textures`, `Unable to`, parse errors, grouped and counted; no mixins applied; stale log |

Pre-commit hook: copy `tools/hooks/pre-commit` to `.git/hooks/pre-commit` (`chmod +x`) to run `python3 tools/check_all.py --fast --changed --no-warn` automatically before commits. Nightly and `tools/**` PR runs in `.github/workflows/nightly.yml` execute `check_generated.py` and `check_boot.py` (with and without Sable).

Deliberate exceptions go in `tools/check_allow.json` (`{"<finding id>": ["glob"]}`, matched
against the finding's file or key); `check_all.py` warns about entries that match nothing.
Prefer fixing the file. Shared code (cached JSON / lang / Java loading, tag helpers) is
`tools/_check_common.py`: a new check is a module with `NAME`, `PREFIXES` and `run(ctx)`,
plus a line in `CHECKS` in `check_all.py`.

## Permanent smoke tests (`check_boot.py`)

`python3 tools/check_boot.py` (also `check_all.py --with-boot`) runs `./gradlew runGameTestServer`: it loads every mod
and mixin, registers everything, runs `gametest/SmokeGameTests.java` and exits, then greps the log with `check_log`.
No EULA needed. `--boot-only` boots `runServer` instead (needs `run/eula.txt` with `eula=true`, which the script never
writes), `--sable` adds `-Pwith_sable=true`, `--offline` passes `--offline` to Gradle. Static scripts cannot see
what the code does at runtime; these tests can. Each test collects every problem, logs them all and fails once:

| Test | Catches |
| --- | --- |
| `everyBlockStateAnswersQueries` | any state (up to 4096 per block) of any block throwing from shape / collision / render shape / light / destroy speed / clone item |
| `everyBlockPlacesTicksAndBreaks` | a block entity missing or invalid for its block after placing, an NBT key lost by save/load, a ticker that throws in its first 20 ticks, drops that throw, breaking that throws. A block that only has a block entity in some states (`TrackBlock`, `HAS_BE`) is judged by `newBlockEntity` on the default state |
| `everyBlockHasLootTable` | a block (not `BuiltInLootTables.EMPTY`) whose loot table file is missing |
| `everyBlockEntityTypeHasBlocks` | a registered block entity type that no block uses |
| `everyItemBuildsStackAndTooltip` | an item whose stack, name, tooltip or NBT round trip throws |
| `everyItemIsInACreativeTab` | an own item in no creative tab (so not in JEI), or listed twice (`CreateEvenMoreRecipes.TAB_DUPLICATES`); hide on purpose via `SmokeGameTests.HIDDEN_FROM_TABS` |
| `everyRecipeIsUsable` | a recipe of ours with an ingredient that matches no item (an empty tag), or a crafting recipe with an empty result (special `CustomRecipe`s are skipped) |

Not covered: machine behaviour (inputs to outputs), client code, visuals, and states other than the default one for
block entities. The template is the empty `data/createevenmorerecipes/structure/smoke.nbt`

### Client-side manual checklist

Static scripts and `check_boot.py` run headless and cannot execute client renderers, Flywheel visuals, or model baking:

- Launch `./gradlew runClient`, place/spin any changed machine, and inspect it with Flywheel enabled and disabled (`/flywheel backend off` vs instancing) so both `BlockEntityRenderer` and `SimpleBlockEntityVisualizer` paths execute.
- Check block item rendering in hand, inventory, and JEI, plus connected textures (`CreateClient.MODEL_SWAPPER`) and Ponder scenes.
- After closing the client, run `python3 tools/check_log.py` (and `check_log.py --sable` after `-Pwith_sable=true`) to verify zero `Missing textures`, `Unable to resolve`, or `InvalidInjection` errors.
(`tools/gen_gametest_structure.py`). To add a test: a `@GameTest(template = "smoke", batch = "<own>")` in
`SmokeGameTests`, collecting problems with `Problems`; the rules below apply. The game tests ship in the jar but only
run under a game test server.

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
