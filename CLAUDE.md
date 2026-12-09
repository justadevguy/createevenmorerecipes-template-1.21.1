# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## QUICK REMINDER
The user likes content and features. Always suggest extras that you think would make the features better. Only do this when planning an update, not for bug fixes or one-line edits. (example: if making a new heater feature, ask if there should be tiers, or a compressed version, or something that you think would make it better)

Small tasks (a single file, or just a few lines of change) are done directly: do NOT spawn any subagents and do NOT create a new git worktree. Only use worktrees and subagents for larger, multi-file work.
When creating/modifying/adding files, make a new git worktree and tell the user that you are, so that parallel Claude agents can run (this applies to larger tasks, not small ones as described above).
Delete worktrees once a task is finished and nothing useful on the worktree remains (as in it has been committed and merged).
When planning with the user, remember that the user loves extra content, and performance should be optimized (the user favors adding 15 > 5 new features, even if it means more work)
Model split to save usage: plan with Sonnet by default; use Opus only for large cross-system updates (several systems or tiers at once, new progression rules), mixin design against Create internals, and the final review of large merges. Once the plan is agreed, the planning model does NOT implement features itself. It spawns Haiku or Sonnet subagents to write the code (Agent tool with `model`). **Haiku is the priority:** for every unit of work, use Haiku if a precise brief can make the task mechanical, and spawn Sonnet only when the task needs judgment Haiku can't be trusted with. **Always split the work across more than one subagent whenever possible** so it finishes faster: one subagent per independent unit of work, as many at once as the dependency graph allows, up to 6 at a time (if task C does not depend on A or B, start C alongside A and B instead of waiting). Split along any seam that works: by block or machine, Java vs. its asset JSON (the Java agent and the Haiku asset agent run in parallel when the brief fixes the ids up front), recipes vs. lang vs. assets. Fall back to a single subagent only when the work is genuinely sequential or too small to split:
- Haiku (`model: "haiku"`), the default: anything the brief fully specifies. That covers asset JSON (blockstates, block/item models, loot tables, `mineable` and other tags, lang entries) copied from a sibling named in the brief with the exact ids given; recipe JSON whose every ingredient, result, amount and heat level the brief lists exactly; and simple Java that copies a named sibling class or adds registration lines with the names given. It must run `python3 tools/check_assets.py` (and `./gradlew compileJava` if it touched Java) and report the result. Never anything in a generated dir (see "Rules that cross systems"), never recipe balance decisions, never mixins.
- Sonnet (`model: "sonnet"`), only when needed: new Java logic (block entities, behaviours, renderers, Flywheel visuals, JEI categories, Ponder scenes), generator scripts (`tools/`), and recipes or advancements whose details the brief leaves to judgment; brief it with the rules from "Rules that cross systems" that apply and the `guide/systems/` files it needs.
- Planner (Sonnet by default, Opus for the cases above): planning, writing the briefs, mixins and cross-system work, and reviewing what subagents return (build, `check_assets.py`, and the client-log grep for asset problems the build can't catch).
Before delegating, map the work into a dependency graph (which tasks need another task's code, assets, or recipes). Run every task with no unmet dependency at the same time, not strictly one at a time, and start each dependent task as soon as its inputs are done. Give each parallel subagent its own worktree branched from the feature branch, then merge back. To keep merges trivial, each agent registers in its own holder/client class with one-line hooks in the shared files, writes its lang keys as one contiguous block, and appends texture-script entries under a comment. Stages that need another stage's code stay sequential.
Status updates while subagents run: when a subagent finishes and others are still working, report which agents are still running, an estimated time remaining for each, and an estimated total time until all agents finish (the longest remaining time, since they run in parallel).
## What this is

"Create: Even More Recipes!" (`mod_id` `createevenmorerecipes`): a NeoForge 1.21.1 add-on for Create 6.0.11 that adds data-pack processing recipes and many blocks and machines extending Create, grouped into updates (Fan, fluid and metal tiers, Ore Refining, Compressed / Parallel / Routed tiers, Logistics, Network, Kinetic, Thermal, Workshop, Industry, Fabrication, Hardware, Foundry, Frontier, Infrastructure, Lubrication, Millworks, Quartz, Redstone Synthesis, Smart Pump, TaCZ). The systems table below maps each one to its package and guide. Hard dependencies: Create, JEI, TaCZ (see `src/main/templates/META-INF/neoforge.mods.toml`). Optional: Sable (sub-level physics, the engine behind Create: Simulated / Aeronautics).

## Commands

```bash
./gradlew build            # compile + jar -> build/libs/createevenmorerecipes-<mod_version>.jar (what CI runs)
./gradlew compileJava      # quick compile check
./gradlew runClient        # dev client; logs at DEBUG, mixin application is visible ("Mixing X from createevenmorerecipes.mixins.json")
./gradlew runServer
./gradlew --refresh-dependencies   # if IDE libraries go missing
./gradlew runClient -Pwith_sable=true   # any run, with Sable installed (or set with_sable in gradle.properties)
```

`--offline` works once dependencies are cached. There are no unit tests, no game tests, and no linter. The `data` (datagen) run is configured but unused: all JSON assets/data are hand-written. Verify changes by building, then launching the client and grepping the log for `/ERROR]`, `InvalidInjection`, `Missing textures`, `Unable to`. The `minecraft:placeable` tag error comes from TaCZ and is expected.

For logic that needs a real server world, a temporary game test works (delete it before committing): a class annotated `@GameTestHolder(MODID)` + `@PrefixGameTestTemplate(false)` (NeoForge registers it automatically), an empty structure `.nbt` under `data/createevenmorerecipes/structure/` as its template, then `./gradlew runGameTestServer` (no EULA needed). The game-test server ticks much faster than real time, so anything on a wall clock (TaCZ's draw and fire cooldowns) needs a long `timeoutTicks`.

Version lives in `gradle.properties` (`mod_version`), as do dependency versions and the ranges expanded into `neoforge.mods.toml` (`create_version_range` is capped at `[6.0.10,6.1)` because the mixins target Create internals).

## Architecture

**Registration** is plain `DeferredRegister` (not Registrate) in `CreateEvenMoreRecipes.java`: blocks, items, block entity types, creative tab entries (Create's base tab). Things Create does through Registrate `onRegister` hooks must be done by hand in `commonSetup` inside `enqueueWork`: `BlockStressValues.IMPACTS/CAPACITIES/RPM`, `BoilerHeater.REGISTRY`, `MountedFluidStorageType.REGISTRY`, `MovementBehaviour.REGISTRY`, `DisplaySource.BY_BLOCK`, `EncasingRegistry.addVariant`, and `TooltipModifier.REGISTRY` (registered for every item, as Create's Registrate does: Create's "Hold [Shift]" item description, read from `<description id>.tooltip.summary` / `.conditionN` / `.behaviourN` lang keys, then the kinetic stats). Capabilities are registered via `RegisterCapabilitiesEvent`.

**Client** (`CreateEvenMoreRecipesClient.java`, `@Mod(dist = CLIENT)`):
- Block entity renderers in `EntityRenderersEvent.RegisterRenderers`.
- Flywheel visuals via `SimpleBlockEntityVisualizer` in `FMLClientSetupEvent`. Kinetic renderers return early when Flywheel is active, so moving parts need a visual.
- Baked-model wrappers (connected textures, pipe attachments, tank CT model) through `CreateClient.MODEL_SWAPPER.getCustomBlockModels()`. Multiple functions registered for one block are chained.
- `PartialModel`s and sprite shifts are created in static holders (`*Partials.init()`) called from the client constructor, because they must exist before models/atlases load.

**Pattern for extending Create blocks**: subclass Create's block, give it **its own `BlockEntityType`** (often reusing Create's BE class, e.g. `FluidPipeBlockEntity`, `SmartFluidPipeBlockEntity`). The distinct type is what keeps behaviour separate: Create's `ConnectivityHandler` only merges tanks of the same BE type, renderers are per type, and mixins test `instanceof` on our subclasses. Override Create methods that hard-code `AllBlocks.X` / `AllBlockEntityTypes.X` where they are overridable. Where they aren't, use a mixin.

**Mixins** (`createevenmorerecipes.mixins.json`; `mixin/` common, `mixin/client/` client-only) use MixinExtras (`@WrapOperation`, `@WrapMethod`, `@ModifyReturnValue`, `@ModifyExpressionValue`, `@Local`) with `remap = false`. `defaultRequire` is 1, so a wrong target crashes on class load. Verify descriptors with `javap -c -p` against the Create jar in `~/.gradle/caches/modules-2/files-2.1/com.simibubi.create/`; a sources jar is cached next to it. Don't put helper classes in the mixin package (Mixin refuses to load them). Inner-class targets use `@Mixin(targets = "...Outer$Inner")`; to read a protected superclass field, the mixin can extend the target's superclass.

### Cross-file systems

Each system's full notes (classes, mixins, numbers, recipes, assets, testing) live in `guide/systems/`. **Before changing a system, read the Contents block at the top of its guide and then only the line ranges you need** (Read with offset/limit); the big guides are 50-105 KB, so never read one whole. Keep the guide up to date in the same change, then run `python3 tools/gen_guide_toc.py` to refresh the Contents line numbers. When briefing a subagent, name the guide file and the sections (line ranges) it needs instead of pasting their contents.

| System | Packages | Guide |
|---|---|---|
| Fan Extension, Nozzles, Bulk Sweetening / Growing / Sanding / Melting / Fluxing | `fan_extension/`, `nozzle/`, `sweetening/`, `growing/`, `sanding/`, `bulk_processing/` | `fan.md` |
| Fluid tiers, Bronze/Steel, Blazesteel, Canisters, Extreme Blaze Burner, Smart Pump (+ `mixin/SmartPumpFilterMixin`, `mixin/FluidNetworkSmartPumpMixin`) | `tiered_fluids/`, `blazesteel/`, `canister/`, `extreme_burner/`, `smart_pump/` | `fluids-and-metals.md` |
| Compressed Spout/Drain/kinetics, Ultra Glue | `compressed_spout/`, `compressed_drain/`, `compressed_kinetics/` | `compressed.md` |
| Ore Refining (Centrifuge, Flotation, Autoclave, yields) | `ore_processing/`, `centrifuge/`, `flotation/`, `autoclave/` | `ore-refining.md` |
| Parallel / Routed / Compressed Parallel | `parallel/` | `parallel.md` |
| Logistics | `compressed_packager/`, `compressed_frogport/`, `logistics_node/`, `advanced_gauge/`, `advanced_logistics/` | `logistics.md` |
| Network | `network/` | `network.md` |
| Kinetic (incl. Ponder) | `kinetic/` | `kinetic.md` |
| TaCZ | `tacz/` | `tacz.md` |
| Thermal | `thermal/` | `thermal.md` |
| Workshop (+ Bulk Drying) | `workshop/`, `drying/` | `workshop.md` |
| Industry (+ Distillation, Bulk Freezing) | `industry/`, `freezing/` | `industry.md` |
| Fabrication | `fabrication/`, `compat/jei/` | `fabrication.md` |
| Hardware | `hardware/`, `compat/jei/` | `hardware.md` |
| Foundry (Cast Iron) | `foundry/` (also `fabrication/sand_caster/`, `tiered_fluids/`, `hardware/upgrade/`) | `foundry.md` |
| Frontier (pre-Bronze) | `frontier/`, `compat/jei/`, `workshop/vacuum/`, `tiered_fluids/` | `frontier.md` |
| Infrastructure | `infrastructure/` (+ `mixin/GeneratingKineticEStopMixin`, `mixin/BoilerSmokestackMixin`) | `infrastructure.md` |
| Lubrication | `lubrication/` (+ `mixin/*LubricationMixin`, `mixin/ContraptionLubricationMixin`) | `lubrication.md` |
| Millworks | `millworks/` (+ `mixin/BoilerDataAccessor`, `mixin/KineticNetworkStressReducerMixin`) | `millworks.md` |
| Quartz | `quartz/` (+ `hardware/upgrade/` crystal slot, `mixin/AirCurrentBoosterMixin`) | `quartz.md` |
| Redstone Synthesis | `redstone/` (+ `SableCompat.tiltDegrees`) | `redstone.md` |
| Sable compatibility | `compat/sable/` | `sable.md` |

- **JEI** (`compat/jei/`): `CreateEvenMoreRecipesJEI` builds this mod's own categories with Create's `CreateRecipeCategory.Builder` (title lang key `createevenmorerecipes.recipe.<id>`). It also adds our machines as catalysts on Create's categories. Per-system categories and info pages are listed in each guide.

### Rules that cross systems

These hold everywhere, whether or not you read a guide:

- **Generated files: never hand-edit.** Many recipe dirs (`recipe/<type>/{ore,refinery,alloy,gem}/`, sifting, Fabrication, Hardware, Frontier, Quartz, Redstone, ...), textures, models, blockstates, loot tables, Ponder structures and some lang keys are written by scripts in `tools/`. Before hand-editing any data or asset file, `grep -n` its directory or name in `guide/generated-files.md` (the full list, with run order where it matters). Edit the script and rerun it instead; a run must leave `git status` clean.
- **No infinite metal.** 10x per crushed ore is the hard, final cap. No loops (nothing turns a crystal, ingot, rough gem or gem back into a lower step, nothing turns a concentrate back into dust or grit), no renewable source of metal except sifting (fishing and any other new loot stay metal-free), and our intermediates stay out of `c:dusts/*`. **Sifting may give metal NUGGETS only** (renewable): it never gives raw ore, crushed ore, Ore Dust, concentrates, crystals or gems, no nugget may ever become an input to the ore line, and the eighteen sifting gravels may only be consumed by sifting (nothing turns them back into stone; Veridium/Asurine/Ochrum/Crimsite compacting makes the gravel, not the stone). `tools/workshop/gen_sifter_recipes.py` checks all of this. Details in `guide/systems/ore-refining.md`.
- **Blazesteel gate.** Only Bulk Fluxing (Ultra heat) may consume a Blazesteel Blend or Blazesteel Crystal: never give them smelting, blasting, melting or molten recipes.
- **Thermal gate.** Every recipe for a Thermal-gated item (Centrifuge, Fan Extension, Pressurized Nozzle, Compressed Steam Engines, Bronze/Steel fluid blocks except pipes, Compressed Bronze/Steel fluid blocks, the Bronze/Steel-graded Compressed machines, Steel Canister, Extreme Blaze Burner, Extruder, the Coil Winder tiers, the Blast Furnace and everything made of Cast Iron, which only the Blast Furnace makes) contains a Thermal Mechanism or an already gated input. See `guide/systems/thermal.md`.
- **Pre-Bronze (Frontier).** No base-tier Frontier recipe contains Bronze, Cast Iron, Steel, Blazesteel or a Thermal Mechanism; only their Compressed versions do (Bronze-graded, Thermal-gated). Andesite machines need the Andesite Mechanism, Brass ones Create's Precision Mechanism. Galvanized Iron comes only from the Galvanizing Vat, whose Molten Zinc bath is fill-only. See `guide/systems/frontier.md`.
- **Hand-copied numbers.** JEI info pages and lang text quote numbers from the code (yields, speeds, odds, capacities). When you change a number, update the lang text and the guide too.
- **Sable.** A check that mixes a block position with a global one (players, entities, distances) goes through `SableCompat`. When adding or changing a mixin, also run with `-Pwith_sable=true` and make the target class load. See `guide/systems/sable.md`.
- **Assets.** After adding blocks or items run `python3 tools/check_assets.py`. The advancement item tags (`ore_dusts`, `crystals`, ...) are hand-listed: update them when adding a metal, alloy or gem.
- **Game tests.** Give each `@GameTest` its own `batch` when it builds outside its template; never build over or power the structure block at relative (0,0,0); use `FakePlayerFactory` (TaCZ breaks `makeMockServerPlayerInLevel`); power kinetics with `create:creative_motor` and poll for results instead of asserting after a fixed tick count. Per-system tips are in the guides.

### Rendering gotchas

- Textures with transparent pixels need `"render_type": "minecraft:cutout"` (or `cutout_mipped`) in the block model JSON, or the gaps render black.
- A baked-model wrapper that merges several models must only return each sub-model's quads for render layers that model declares. Plain models return their quads for any layer, so see-through parts get drawn again in the solid layer as black. `TieredPipeAttachmentModel.getQuads` shows the fix.
- `display` transforms (`rotation`, `translation`, `scale`) in model JSON must be 3-element arrays; a 2-element one only fails in the client log (`check_assets.py` and the build miss it).
- Blockstate variant keys use the property's real name, not the field name: a `HORIZONTAL_AXIS` is `axis`, a `FACING` is `facing`. A wrong key silently matches nothing (the block renders as the missing model) and again only the client log says so.
- Most compressed models are child JSONs that `parent` Create's model and override its texture keys (`#0`, `#1`, ...). Textures are recoloured placeholders of Create's.

## Data / assets

- Recipes: `src/main/resources/data/createevenmorerecipes/recipe/<type>/` (`crafting/`, `compacting/`, `mixing/`, `milling/`, `pressing/`, `splashing/`, `mechanical_crafting/`, and our own `sweetening/`, `growing/`, `sanding/`, `melting/`, `fluxing/`, `oil_pressing/`, ...; Workshop recipes of Create's types go in `<type>/workshop/`). `guide/create_recipe_guide.md` documents Create 6 recipe JSON (singular `recipe/` folder; results use `"id"`). `guide/adding_blocks.md` walks through adding a block (models, blockstates, loot, tool tags, render types, connected textures).
- Every block needs a blockstate, models, a loot table, a lang entry, and an entry in `data/minecraft/tags/block/mineable/*.json`.
- The `colorful_block` and `transparent_floor` blocks, `Config`, and the example log lines are leftovers from the MDK/tutorial template.
- `guide/` is also where in-game screenshots get dropped for debugging. They aren't meant to be committed. `guide/refrences.md` is notes from a different mod.
