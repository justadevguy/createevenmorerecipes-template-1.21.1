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
(`python3 tools/check_<name>.py`, same options). Each module docstring lists its rules. The checks run side by side in
forked workers sharing one read of the tree (`--serial` turns that off): in a check use `ctx.load`, `ctx.json_text`, `ctx.files` and
`ctx.has_file` instead of reading or globbing resources again. `check_mixins` keeps parsed `javap` output in `build/check_mixins_javap.json`.

**Iterate cheap, finish full.** The full run is about 30 s on an idle machine, a minute on a busy one (the `generated` check reruns every generator in a throwaway copy)
and prints every long-standing warning. **Warning ratchet:** the accepted ones are listed in `tools/check_warnings.json`; any other warning is
printed as `NEW WARNING` and fails the run as `warnings`, also with `--no-warn` and in CI (`--fast`), but not with `--changed` or `--only`. Fix it,
allow it in `tools/check_allow.json` when it is deliberate, or (a real but harmless one) run the full `check_all.py --accept-warnings`, which
rewrites the list; never accept one you have not read. On a machine without the Gradle cache or `run/tacz` the checks that need them fail at once
and name the command to run first (`build_quiet.py compileJava`, `check_boot.py`): a skipped check is not a pass. A full run (no `--fast`, `--changed`, `--checks`, `--only`) ends with a `CHECK_ALL: PASS/FAIL` line and, on a pass, writes a stamp (`tools/tree_stamp.py`) that `tools/cloud_finish.sh` and `tools/finish_merge.sh` require for the exact code they merge, `mod_version` aside (exit 8 without it). While working use `check_all.py --fast --changed --no-warn` (about 10 s) or `--checks recipes,lang`;
run the full check once before you finish or commit. Fill in the imports of new and changed Java files with `python3 tools/java_new.py --imports --changed` (`--selftest` measures its accuracy). Compile with `python3 tools/build_quiet.py` (prints `OK` or only the javac errors,
full log in `build/quiet-build.log`). `tools/lang_find.py` and `tools/lang_add.py` search and edit `en_us.json` without reading it;
`tools/guide_find.py` and `tools/guide_section.py` (several section titles per call) do the same for the guides. `tools/plan_section.py <plan> [N] [--built M ...]` prints a saved update plan from memory with only chat N in full (and only the named as-built notes). `tools/ctx.py <names>` runs `guide_find`, `reg_find`, `which_gen`, `lang_find` and `java_outline` in one call (plus `--head GUIDE`, `--section GUIDE=Title,Title`, `--class X`): the first call of a task. `tools/java_outline.py <Class> [-g REGEX]` lists a Java
file's types and methods with line ranges (Read just that range; the 1,000-line files cost ~19k tokens whole), `tools/py_outline.py <script> [-g REGEX] [-n]`
does the same for a generator script (defs, classes, data tables such as `MACHINES = dict[21]`, and its `# ---- section` banners; `gen_industry4.py` is 17k
tokens whole and ~0.8k as an outline; a script name under `tools/` is enough), `tools/which_gen.py <path or name>`
says which script writes a file (from the record every full check keeps in `build/generated_files.json`, plus the guide/generated-files.md notes; `--refresh` makes the record in a new clone) and `tools/create_src.py <CreateClass> [-g REGEX | -s REGEX | -l A-B]` reads Create's own source from the Gradle sources jar (outline, matching lines, or a numbered line range; output is capped; never unzip or cat the jar) and `tools/reg_find.py <name>`
lists every use of a registry name (register line and constant users, assets, recipes and tags, lang keys, scripts, guides).
`tools/tag_find.py <tag> [regex | --missing id...]` and `tools/tag_add.py <tag> id... [--rm]` search and edit big tag files (`mineable/pickaxe` is 27k tokens whole; a generator may own the block, see `which_gen.py`); `fabrication/yields.json` (23k tokens) is generated, so read `tools/fabrication/gen_fabrication_recipes.py`, not the output. Both files have a Read deny rule.
**Batching helpers** (CLAUDE.md "Batch calls"): `tools/grep_ctx.py REGEX PATH [PATH ...] [-C N] [-m N] [-i] [--glob G]` prints every match with its surrounding lines in one call (replaces `grep -n` followed by `sed -n A,Bp`; files and directories, skips big generated files); `tools/precommit.py [--check] [--fast] [--boot] [--sable]` prints branch, worktrees, `git status`, `git diff --stat`, `mod_version` and the main checkout's state, and with `--check` / `--boot` runs `check_all.py --no-warn` and `check_boot.py` in the same call (the pre-commit / pre-finish snapshot in one request); `check_boot.py --grep REGEX [-m N] [-C N]` and `check_log.py --grep REGEX` print the matching lines of `run/logs/latest.log` after the run (a temporary game test's own lines, `FAILED`, a block name) so no separate `grep`/`sed` on the log is needed. Independent Reads, Edits and Writes (several new files, several generator tables) belong in one message, not one per turn. The effect is measured with `token_audit.py batching --since ISO_UTC` (it counts sessions that used each helper).

`/optimize token` (token area of the `/optimize` skill) audits for token waste: `python3 tools/token_audit.py [context|files|guides|sessions|batching|window|cost|record|history]` (`batching`: sessions since the "Batch calls" reminder, multi-call share and requests per session against the recorded 92% / 7% / 53 baseline, a verdict, tools most often called alone, `ctx.py` use, sessions that open with serial lookups, and "batchable candidates": consecutive requests whose calls did not need each other's results, by session and turn; `window`: peak context per session and model against the `autoCompactWindow` in settings, a replay of the sessions with each smaller window (compactions, net USD, best case) and a verdict, read-only; `cost`: the last 30 transcripts priced per token family (cached input, input, output) per model from `tools/token_prices.json` (update it when prices change), per-session and per-request averages, what the cache writes were (chat start, growth, rebuilds after a model switch or an expired cache), effective $/MTok, and `--saved LABEL:cached=2.4M,input=60k,output=8k ...` to turn estimated saved tokens into dollars) measures always-loaded context (`context` also prints the measured size of a session's first request and what explains it: the repo's files are only a small part, tool definitions most of the rest), big files with no helper tool, guide sizes, the costliest calls in past transcripts (ranked in USD: one cache write by the next request plus a cache read by each later one), files read whole, or 3+ times with `--full` (by `Read`, or by `cat` / `sed -n` in Bash), failed calls by reason and output tokens by kind and call. A session in its output is one chat: `load_chats()` splits transcripts at `/clear` and counts a request found in several files once (a cloud container's main transcript also holds copies of all its chats); new transcript modes must use it instead of reading the files. Subagents have their own files (`<session>/subagents/agent-*.jsonl`); `load_agents()` gives them to their chat, and `sessions`, `cost` and `history` price them apart. `record` (run by `/finish`) saves one line per chat to `tools/token_history.jsonl`, because cloud machines are wiped with their transcripts: numbers and the effort level only, never prompts, paths, commands or model names (the repo is public). `history` prints them, marks chats about the audit tool and also prices every chat at one rate card (`same rate`), so chats on different models compare; `batching` and the context trend count them too. Two lines for one chat after a merge are fine (the one with more requests wins; `.gitattributes` merges the file by union). `sessions`, `batching`, `window` and `cost` leave out chats that worked on the audit tool (saved rows carry a `self` flag for it) unless `--with-self`, and `--sessions K` means K chats after that; tool results are sized at 2.4 bytes per token (measured, `RESULT_BYTES`), other text at 4; `cost` ends with a check of its USD against Claude Code's own cost record (`cost-state` lines; `DRIFT` = refresh the prices or look at the counting); requests with only a `WrapUp` call don't count for batching.
`tools/dup_find.py [-n N] [--min-files 2] [--exact] [PATH_REGEX]` finds copy-pasted Java (clone clusters, ranked by lines saved); the `/optimize efficiency` area judges them (extract, soft-code or leave alone) and reports before changing anything.

`/optimize checks` (checks area of the `/optimize` skill) reviews fix commits, unenforced rules and the checks' own "Not seen" notes, and recommends new `check_*.py` files (each validated against the pre-fix file) or says none are needed.

`/optimize speed` (speed area of the `/optimize` skill) looks for slow checks and ways to make them faster without checking less. It reads `python3 tools/check_times.py [--run] [-n N] [--save]`: every full `check_all.py` run saves its wall and CPU seconds per check in `build/check_times.json`, and this prints the slowest checks and generators and a verdict against `tools/check_times_baseline.json` (one baseline per system and core count; `--save` replaces it, commit the file). `--run` does a fresh full run (about 45 s) and needs a compile first.
Looked at and left (check speed, 2026-12-22): `check_progression` (`compute_reachable` re-tests recipes that already fired; dropping them and caching `is_base` halved its CPU with the same output, but saves only about 0.5 s of wall time), `check_jei` (the unused `has_cat` regex, about 0.25 s), `check_bus` (its time is three regex passes over all the Java; the variants tried gained nothing).

`/optimize` (skill in `.claude/skills/optimize/`) is the one audit skill (it replaced the separate `/token`, `/checks` and `/efficiency`); it runs the token, perf, checks, efficiency and speed areas as one pass: a cheap triage first, an area with nothing to gain is skipped with a one-line reason, the rest are audited and reported as one plan (`T`/`P`/`C`/`E`/`S` ids) before anything is changed; `/optimize force` skips the triage.

| Script | Catches |
| --- | --- |
| `check_assets.py` | blockstate / model / texture / loot / item-model references, bare `%` in lang, bad rotation angles, a `FluidTier` without the partial models `TieredFluidPartials` loads (pipe `connection/`, `drain/`, `rim/`, `rim_connector/`, casing, pump cog, valve pointer) |
| `check_gated_tags.py` | a recipe or Java check using `c:<form>/<metal>` where `gated/` is required |
| `check_json.py` | invalid JSON, duplicate keys (the parser silently keeps the last), BOM / non-UTF-8 |
| `check_recipes.py` | dangling own items / fluids / tags, `amount` vs `count` mixups, fluid ingredient shape, shaped pattern vs key, `chance` / `count` range, unregistered recipe types, duplicate files |
| `check_templates.py` | new code that writes by hand what a template does (block entity types, front-facing blocks, limits-only recipe classes, plain machines and items, JEI info pages, copies of `genlib` functions); older code is counted in `templates_baseline.json` and left alone. Does the template really not fit? Allow the file in `check_allow.json` |
| `check_limits.py` | a recipe that goes over its class's limits and that the game rejects at load (Create's `validate()`): too many item / fluid inputs or outputs (`ReactingRecipe` allows 2 item ingredients), a `processing_time` or `heat_requirement` on a type that cannot take one. Limits come from the Java `getMax…Count` / `canSpecifyDuration` / `canRequireHeat` overrides (and `ChemRecipe.Kind` rows) and a table of Create's own types; the simple `if (...) errors.add(...)` rules of a class's own `validate()` (counts, `isEmpty`, `size() != N`) are evaluated too, and every step of a sequenced assembly is checked against its own type; rules that read other fields are not |
| `check_registry.py` | mixin config vs files, helper classes in the mixin package, mixin targets missing from the Create jar, `method = "..."` / `@Invoker` / `@Accessor` names missing from the target (`javap`), duplicate registrations (one id on the same `ITEMS` / `BLOCKS` field, in one file or two), registered ids with no model / blockstate |
| `check_mixins.py` | deep `javap -s` verification of `@Mixin`, `@Shadow`, `@Invoker`, `@Accessor`, `method = "..."` descriptors, and `@At(target = "...")` descriptors across all cached jars (Create, Ponder, Flywheel, Registrate, TaCZ, JEI, Sable, NeoForge); missing `remap = false` |
| `check_tags.py` | tag entries that do not exist, tag cycles, the advancement tags missing a metal / gem (`--fix` adds them) |
| `check_lang.py` | advancement and Java-named lang keys that are missing, Create tooltip `conditionN` / `behaviourN` gaps, `%d`, orphan name keys, a `Component.translatable("key", ...)` that passes more or fewer values than the text has `%s` (the game then shows the raw `%s`) |
| `check_gates.py` | Blazesteel only consumed by Bulk Fluxing, Cryosteel Blend only by the Cryo Forge, cold mechanism ladder (gate-cold-ladder, Deep Freeze), no Bronze / Steel / Cast Iron / Thermal input in a base-tier Frontier recipe, Thermal, Fire, Combustion and cold gates (errors; a deliberate exception goes in `check_allow.json`), sifting nugget-only and gravel-only-sifting, no intermediates in `c:dusts/*`, metal-free non-block loot. Ids and patterns in `tools/gates.json` |
| `check_progression.py` | full-mod recipe graph reachability from base resources, cross-recipe metal/gem/alloy rank cycles, global 10x yield cap, and gate-bypass simulation (Blazesteel, Galvanizing, Blast Furnace, Thermal) |
| `check_numbers.py` | hand-copied numbers in `en_us.json` (ore/gem ladder yields, tank capacities) and `guide/systems/*.md` constant annotations against Java and `tools/ore_yields.py` |
| `check_balance.py` | raw-item BOM cost comparison across Compressed / Parallel / Routed tiers (`--table` prints full tier-ratio table) |
| `check_jei.py` | own recipe types registered in `compat/jei/` with `recipe.<id>` title keys and catalysts, `*Info.java` lang keys, `.tooltip.summary` resolution and BE machine coverage |
| `check_jei_text.py` | JEI categories showing raw lang keys: `.build("name")` on a Create category builder (title shows `create.recipe.name`) and `Component.translatable(heat.getTranslationKey())` (heat shows `recipe.heat_requirement.*`) |
| `check_advancements.py` | advancement parent cycles, criterion/icon/trigger/reward references, BE machine progression coverage |
| `check_ponder.py` | `ponder/scenes/` packages in `tools/gen_ponder_lang.py` and `KineticPonderScenes`, missing/unused `.nbt` structures, `forComponents` targets, Ponder lang keys |
| `check_loot.py` | `data/minecraft/tags/block/` entry refs, `survives_explosion`, single-drop mismatches |
| `check_unused.py` | unreferenced models, orphan block loot tables, skipped entries in `tools/generators.json` |
| `check_bus.py` | a `DeferredRegister` never attached to the mod event bus, and a `register(IEventBus)` method nothing calls (a sub-holder missing its one-line hook: its entries stay unbound and the first `.get()`, often a client renderer, crashes with "unbound value"; a server boot can miss it); `bus-hook-uncalled`: a static hook method (`init`, `commonSetup`, `registerCapabilities`, `tabItems`, `addCategories`, `registerRecipes`, `registerCatalysts`, ...) that nothing calls, e.g. a one-line hook a merge dropped from `FluidExpansionJEI` (4a25b8858); nested classes count (`Block.BE.registerCapabilities(`) |
| `check_perf.py` | unthrottled world/entity/recipe scans, collection/stream allocations, or capability/registry lookups inside `tick`/`serverTick`/`clientTick` (`// perf-ok` suppresses) |
| `check_version.py` | `gradle.properties` semver and `mod_id`, `create_version_range` `[6.0.10,6.1)` cap, `neoforge.mods.toml` placeholders and required/optional dependencies; no merge conflict markers in any tracked or new file |
| `check_guide.py` | stale Contents blocks, `tools/` / `guide/` / `src/` paths that no longer exist, renamed mixin and holder classes |
| `check_occlusion.py` | blocks with a non-full-cube model whose registration lacks `.noOcclusion()` (neighbour faces get culled, sky shows through, e.g. Hot Blast Stove); follows Properties helpers / constants |
| `check_cutout.py` | blocks in the wrong render layer: a face whose own UV area shows clear texels while neither the model, a parent nor Java gives a render type (solid black in the world), and stained or tinted glass that is not `translucent` (solid looking glass). Reads the parents and textures of Create and Minecraft from `tools/external_models.json` (`--refresh` rewrites it after a build) |
| `check_tabs.py` | JEI shows only what is in a creative tab, and NeoForge throws on an item added twice, which makes JEI drop the whole Create tab (1.0.50 shipped like that): an item or `X.tabItems()` listed twice in the Create-tab branch of `addCreative`, a direct `event.accept(` there (must be `out.accept(`), a subclass of a Create BlockItem that fixes its block (BeltConnectorItem) without a `registerBlocks` override. Items in no tab are the smoke test's job |
| `check_assembly_routes.py` | Create picks a sequenced assembly at its FIRST step, so two own `create:sequenced_assembly` recipes for the same base item that open with the same step (same type, same held item) leave one unreachable (the Parallel Mechanism steel route was shadowed by the gold-wire one). Fix by reordering the generator's sequence |
| `check_filter_items.py` | A machine with a `FilteringBehaviour` must not compare the filter slot's stack as an item (`ItemStack.isSameItem(x, filter)`, `.is(filter)`): a List / Attribute / Package Filter is a matcher, not a result (the Assembly Station said "No Sequenced Assembly makes List Filter"). Use `filtering.test(stack)` or `FilterItemStack.of(filter).test(level, stack)`; a use of `FilterItemStack` / `instanceof FilterItem` within 30 lines clears a hit |
| `check_supercompressed.py` | every Bronze/Steel/Cast Iron-graded Compressed machine has a `supercompressed_*` sibling or is named (with its reason) in the script's `PENDING` / `NO_CHANGE` lists; a listed machine that already has a sibling is stale; a Supercompressed recipe must be the Compressed machine + four sheet blocks of the line's metal (Bronze -> Titanium, Steel -> Blazesteel, Cast Iron -> Fortified Steel) + the Compressed recipe's mechanism |
| `check_actors.py` | contraption actors (blocks with a repo `MovementBehaviour` and a facing; Create's own behaviours and attached-actor classes are exempt): a facing actor that works on the block in front of its face needs a `registerNotSupportiveCheck` (else a piston drags that block in); `getStateForPlacement` must not point the face into the clicked block; a behaviour using FACING with `context.position` must apply `context.rotation` (`util/ActorFacing.world`); the block needs a `rotate` override; `getEntitiesOfClass(SuperGlueEntity...)` must inflate by 16; warns about `context.data` state and unresolved registrations. Deliberate exceptions with reasons: `tools/check_allow.json` (`_actors_reasons`) |
| `check_food.py` | the Culinary update: Java crop / spice / perennial tables equal `tools/culinary/culinary_table.py`, plant blocks extend `CropBlock` / `SweetBerryBushBlock`, every plant has its four blockstate ages, models, textures, loot, item models, lang and `minecraft:crops` entry, seeds / foods / spices sit in their tags, nutrition <= 20 and saturation <= 1.2, no recipe makes a seed or crop produce, no recipe turns food back into an ingredient and no cycle among culinary items (ranks: seed 0, produce 1, spice 2, prepared food 3); chat 5: the Compressed twin files and Thermal Mechanism recipes, the Food Factory recipes (machine id, results are culinary foods, count <= 16), dining decor boxes / assets / recipes / lang, the Pantry menu registration; chat 6 `food-final`: advancement parents / lang / item models, every dish and ingredient has a recipe, every machine has an info page, advancement and Ponder tag entry |
| `check_food2.py` | Culinary II: `FarmCrops` / `FarmBushes` / `FarmSpices` / generated `FarmPieces` equal `tools/culinary2/culinary2_table.py`, every Culinary II plant has its ages, models, textures, loot, tags and lang, spices / staples are made by a recipe, farm decor and the Large Spice Rack have their assets, recipe and `mineable/axe` entry (the shared food rules stay `check_food.py`'s) |
| `check_recipe_conflicts.py` | recipes that fight over one input: same type, same single item / tag input, different results (`recipe-conflict`; same results = `recipe-conflict-dup` warning). Compares our recipes AND Create's (read from its jar in the Gradle cache). Filter-slot machines (`FILTER_TYPES`: Saw, Trip Hammer, Lathe, Glassworks, Fabrication, Loom, Butcher's Block, Bits & Bobs) only clash on an equal first result. Fix by moving one recipe to another machine (Wood Ash: Millstone -> Crushing Wheel, because Create's `create:milling/charcoal` is Black Dye) |
| `check_textures.py` | corrupt PNGs, animation frame sizes, `.mcmeta` errors, orphan textures (warning) |
| `check_generated.py` | reruns every `tools/**/gen_*.py` in a throwaway copy and fails when one, run on its own, rewrites, creates or deletes a file (hand-edited, stale generator, or it clears a directory another generator also writes) or exits non-zero. All run at the same time in any order: `tools/_gen_sandbox/sitecustomize.py` keeps writes that change nothing off the disk and hides clear-and-rebuild from the others. Whatever that pass suspects is rerun alone without the sandbox, and only that rerun reports errors. `--script <substr>` limits it, `--jobs N`, `--keep`; `CHECK_GENERATED_TIMING=1` prints the split and why a generator was rerun. A generator that clears a directory must skip the files others write there (runs in nightly / `tools/**` PR CI) |
| `check_log.py` | a dev-run log: `/ERROR]`, `InvalidInjection`, `Missing textures`, `Unable to`, parse errors, a loot modifier that does not decode, grouped and counted; no mixins applied; stale log. After the smoke tests also a common mixin that was never applied |

Pre-commit hook: copy `tools/hooks/pre-commit` to `.git/hooks/pre-commit` (`chmod +x`) to run `python3 tools/check_all.py --fast --changed --no-warn` automatically before commits. Nightly runs and PRs that touch `src/main/`, `tools/` or the Gradle files, in `.github/workflows/nightly.yml` execute `check_generated.py` and `check_boot.py` (with and without Sable) as jobs side by side (the generator check split over two runners with `--shard`); the job `generated-and-boot` collects their results (`tools/cloud_finish.sh` waits for that name, so keep it).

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
| `everyToolBlockHasAToolThatMinesIt` | a block with `requiresCorrectToolForDrops` that no netherite tool mines (it is in no `minecraft:mineable/*` tag), so it never drops in survival |
| `everyBlockstateFileFitsItsBlock` | a blockstate JSON the client could not load: a property or value the block's class does not have (`variants` and `multipart` `when`), a state with no variant or with two, a block with no blockstate file |
| `everyBlockEntityTypeHasBlocks` | a registered block entity type that no block uses |
| `everyItemBuildsStackAndTooltip` | an item whose stack, name, tooltip or NBT round trip throws |
| `everyItemIsInACreativeTab` | an own item in no creative tab (so not in JEI), or listed twice (`CreateEvenMoreRecipes.TAB_DUPLICATES`); hide on purpose via `SmokeGameTests.HIDDEN_FROM_TABS` |
| `everyRecipeIsUsable` | a recipe of ours with an item or fluid ingredient that matches nothing (an empty tag; ores of metals only other mods add are exempt, `OTHER_MODS_METALS`), a Create result or sequenced-assembly step whose item does not exist (Create loads a misspelled id without a word and makes nothing), or a crafting recipe with an empty result (special `CustomRecipe`s are skipped). Test an ingredient with `hasNoItems()`: for an empty tag `getItems()` returns a Barrier |
| `everyHardBlockHasAFasterTool` | a block of hardness 1.5 or more that no tool digs faster (it is in no `minecraft:mineable/*` tag); soft blocks (cakes, rugs, plants) need none |
| `everyAssetHasItsBlockOrItem` | a stale blockstate or item model after a rename: its id is registered nowhere and no other item model uses it |
| `everyFacingBlockRotates` | a block whose `facing`, `axis` or lane side (`positive`) does not turn with `rotate` / `mirror`: it faces the wrong way in a rotated schematic. Fix with `util/Rotations` |
| `everyAdvancementKeepsItsDisplay` | an advancement that did not load, or that silently lost its display (a bad icon id) or an item condition. A TaCZ gun is `tacz:modern_kinetic_gun` with `GunId` in `custom_data`, not an item id |
| `everyCommonMixinApplies` | a common mixin that no longer fits a class the other tests never load (loads every class our mixin config targets) |

Not covered by these: machine behaviour ("Machine recipe tests" below), client code, visuals, and states other than the default one for
block entities. The template is the empty `data/createevenmorerecipes/structure/smoke.nbt`
(`tools/gen_gametest_structure.py`). To add a test: a `@GameTest(template = "smoke", batch = "<own>")` in
`SmokeGameTests`, collecting problems with `Problems`; the rules below apply. The game tests ship in the jar but only
run under a game test server.

### Machine recipe tests

`gametest/MachineGameTests` (same run, about 4 s) builds every machine based on `WorkshopMachineBlockEntity`, all tiers, and runs each of
its recipes (about 7,000 runs): inputs go in through the machine's own item and fluid handlers, the shaft turns at 256 RPM, and every
certain result must come out. It tries heat on all sides, cold on all sides, heat below with cold around, and nothing, and gives the
machine its filter, tool, hob, mesh, electrode, water or vacuum. A new machine on that base is covered without a line; one that needs
another kind of tool gets it in `prepare`.

It finds a recipe that needs more kinds of item than the machine has slots, a recipe another one always beats, too small a tank, and a
result that never comes. `KNOWN_BROKEN_RECIPES` / `KNOWN_BROKEN_MACHINES` list the bugs it found on 2026-12-24 that are not fixed yet;
the test fails when one of them works again, so remove its line with the fix. Never add a new recipe there.

Not covered: machines with a base of their own (Autoclave, Kettle, Reactor, Distillation tower, Grand Multiblocks, ...), the `_lane` parts of
Parallel and Routed machines, speeds, stress, chances and running several recipes in a row.


## Client load check (`check_client.py`)

Mobs and structures: `--mobs REGEX` (five to a picture) and `--structures REGEX` (configured structures and `trial/<room>`: outside, upper half off, cut to head height), saved as `build/shots/scene-NN.png`.

`python3 tools/check_client.py [--sable]` starts the real client on a virtual screen (Xvfb, software OpenGL; Linux, made for cloud
sessions), waits for the title screen, saves `build/client.png`, stops the game and greps the log with `check_log`. It catches what a
server never loads: client setup and client mixins, blockstates, models, atlases, shaders. 1-2 minutes. Not part of `check_all.py`.

**Pictures from a world:** `--world changed` (blocks and items whose blockstate, model or texture differs from `origin/main`) or `--world '<regex over ids>'`

**Table Ponder scenes:** every `--world` run also plays each scene of `tools/tables/ponder_table.py` (and of the machine table) to its end, fails on a broken one (`client-ponder`) and takes a picture of the changed ones (`build/shots/ponder-NN.png`). Handwritten scenes are not played.
(use it after a change that is only in Java). `gametest/WorldShots` opens a new flat world, places the blocks in their default state, 12 per
picture, and saves `build/shots/blocks-NN.png` and `icons-NN.png` (item icons); the output says which block is where. `--flywheel-off` takes the
blocks again with Flywheel off, so renderer and visual can be compared; `--max N` raises the limit of 48. It does nothing in a normal game (system
property `emr.worldshots`). Running machines, multiblocks, other states, GUIs, JEI and Ponder are not in the pictures: the
checklist below still needs a person.

### Client-side manual checklist

Static scripts and `check_boot.py` run headless and cannot execute client renderers, Flywheel visuals, or model baking:

- Launch `./gradlew runClient`, place/spin any changed machine, and inspect it with Flywheel enabled and disabled (`/flywheel backend off` vs instancing) so both `BlockEntityRenderer` and `SimpleBlockEntityVisualizer` paths execute.
- Check block item rendering in hand, inventory, and JEI, plus connected textures (`CreateClient.MODEL_SWAPPER`) and Ponder scenes.
- After closing the client, run `python3 tools/check_log.py` (and `check_log.py --sable` after `-Pwith_sable=true`) to verify zero `Missing textures`, `Unable to resolve`, or `InvalidInjection` errors.

## Temporary game tests
First see whether `python3 tools/probe.py` already does it (a block set off, a mob attacking, an item striking, room odds, which guns take an attachment).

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

## Batching hooks (`.claude/settings.json`)

They do **not** run in claude.ai project threads (checked 2026-12-30, Claude Code 2.1.359: repo hooks and deny rules are not applied there, and a test hook in the VM's `~/.claude/settings.json` did not fire either), so `CLAUDE.md` states the limits for those.

A `PreToolUse` hook (`tools/hooks/batch_guard.py`, matcher `Bash|Read|Edit|Write|NotebookEdit`) denies the calls that waste a
context re-send and says what to do instead: a lone `git add`/`commit`/`push` (chain them or run `/finish`), in a cloud session a push to `main`, `git worktree add` or `tools/finish_merge.sh` (use `tools/cloud_finish.sh`), a lone `grep -n` /
`sed -n 'A,Bp'` (use `tools/grep_ctx.py`), more than 8 KB of
`.java`/`.md`/`.py` text or saved tool output printed by `cat`, `sed -n`, `head`, `tail` or `grep -v` in one command (`CAT_LIMIT`; `java_src.py`, outline tools, `guide_section.py`, `plan_section.py`; loops and pipes into `head`, `tail`, `grep -v` count too), a Read of over 20 KB of it (`READ_LIMIT`), raw `./gradlew build|compileJava|classes|jar` (use `tools/build_quiet.py`), and any
read or edit of `en_us.json`, `fabrication/yields.json` or `mineable/pickaxe.json` (use `lang_find/lang_add`, the generator,
`tag_find/tag_add`). Put `#single` anywhere in a Bash command to skip the git, grep/sed and gradle rules once; for the 8 KB rule it only raises the limit to 20 KB (`SINGLE_LIMIT`). To add a rule, edit the
regexes at the top of the script and pipe-test it (`echo '{"tool_name":"Bash","tool_input":{"command":"..."}}' | python3 tools/hooks/batch_guard.py`:
a deny prints JSON, an allow prints nothing). A new hook only loads after `/hooks` is opened once or the session restarts.

The text of a here-document is ignored (except by the push/worktree rule): 7 of the first 23 denials hit scripts that only named `en_us.json` or `pickaxe.json`, and each script had to be written again.

**Reading budget:** a `PostToolUse` hook (`tools/hooks/output_budget.py`, matcher `Bash|Read`) adds up what those two tools put in the context and adds one reminder at 100 KB and one at 200 KB (`STEPS`); it never blocks. Why: 8 build chats (2026-12-22 to 24) took in about 77k tokens of output each before their first edit, 51k of it Java. A trial: compare that number after about 10 chats and drop the hook if it did not fall.

**Denied tools (`permissions.deny` in `.claude/settings.json`, 2026-12-24):** the first request of a chat carried ~108k tokens, mostly definitions of tools no chat used. Denied: 12 built-in tools (`Grep` and `Glob` too: chats search through Bash, `grep_ctx.py` and `reg_find.py`), the Docs and `ccd_*` servers, and the unused `claude-code-remote` tools (scheduled tasks, other sessions, environments). `ReadNotifications`, `send_later` and the artifacts server were taken off the list again on 2026-12-30 (threads run through them). Delete a line to get that tool back; `python3 tools/token_audit.py context` shows the measured start and what is unused. Off as a result: `/loop`, workflows, scheduled tasks, the `/code-review` findings list, changing the cloud environment from chat.

**Connectors off (2026-12-24):** `disableClaudeAiConnectors` keeps the account's claude.ai connectors (Gmail, Drive, Slack, Docs, ...) out of this repo's chats: denying their tools still left 2.1k tokens of their instructions. They stay connected to the account. A headless session started with it had no connectors; that `claude-code-remote` (chat renaming) stays in a new cloud chat is NOT verified yet: if it is missing, delete the line.

**Hidden connectors and skills (2026-12-24):** the same deny list hides Gmail, Google Drive, Slack and vidIQ in this repo only (they stay connected to the account). `skillOverrides` hides skills no chat used: `off` for the claude.ai and vidIQ ones, `user-invocable-only` for bundled ones (typing `/init` and the like still works). Delete a line to get one back. Tested in a fresh session: all 16 claude.ai skills went. Not tested: the vidIQ plugin skills (the docs say `skillOverrides` does not affect plugin skills); check the skill list size with `python3 tools/token_audit.py context`.

**Tried and left out (2026-12-21):** a check that denied Agent briefs without the batching block (v1.0.223, removed in the next version: the
block has little left to save on Sonnet 5.6, `guide/workflow.md`), and a `PostToolBatch` reminder in long chats (from request 20, after 4 lone calls in a row). Two runs each
on the Millwright brief (Sonnet 5.6 low): 23 and 22 requests with it, 19 and 23 without. The task was too short to judge it (it fired
once per run, near the end); a fair test needs a task of about 50 or more requests.

## Token-saving tools: one line each
Moved from CLAUDE.md 2026-12-24.

**Token-saving tools** (`python3 tools/<name>.py`; usage in `guide/testing.md`; use them instead of reading or running big things raw): `build_quiet.py [task]` (`OK` or only javac errors), `lang_find.py <regex>` / `lang_add.py KEY=VALUE ...` (`en_us.json` is 3.8 MB: never Read or Edit it by hand), `guide_find.py` / `guide_section.py`, `plan_section.py <plan> [N]` (one chat's part of a plan memory; never read the whole plan), `java_outline.py <Class> [-g REGEX]` / `py_outline.py <gen_script> [-g REGEX]` (line ranges, then Read only a range), `java_src.py <Class> [-s REGEX] [-c]` (our Java without imports, comments and blank lines, whole or only the matching members; capped at 12 KB), `java_new.py` (heredoc of `=== folder/Name.java` blocks -> files with package and imports; unclear names are reported, not guessed; `--imports FILE|--changed`, `--add FILE FQN`; 98% of 15,562 imports right when tested on the mod's own files), `merge_json.py` (the git merge driver for `en_us.json` and the tag files, not called by hand), `create_src.py <CreateClass> [-g REGEX | -s REGEX | -l A-B]` (Create's own source: never unzip or cat the sources jar), `which_gen.py <path|name>` (before hand-editing a file), `reg_find.py <name>` (every use of a block or item id), `tag_find.py` / `tag_add.py <tag> ...` (big tag files such as `mineable/pickaxe`: never Read whole; `fabrication/yields.json` is generated: read its script).

Other Gradle runs: `./gradlew runServer`; `./gradlew --refresh-dependencies` if IDE libraries go missing.
