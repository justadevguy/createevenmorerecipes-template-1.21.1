# Redstone Synthesis update

A very long processing line that makes **renewable redstone** from red rock, spread over the whole progression (Frontier -> Thermal -> Foundry -> Industry -> Kinetic). It is a **ladder**: every intermediate on the ladder can be cashed out into redstone, and each step further up pays more per grit, so a player can stop at any tier. Package `redstone/` (holder `RedstoneSynthesis`, client `redstone/client/RedstoneSynthesisClient`). Advancement root `redstone/root`. Item tag `createevenmorerecipes:redstone_synthesis_items` (obtain any = root). Keep this file up to date when changing the system.

R12b (built): Ponder scenes of the Steel group (Amalgamator, Charge Infuser, Stabilizing Bath), see "Ponder (R12b)" at the end. Not checked by eye.
R12a (built): Ponder scenes for the Cinnabar Retort and Mercury Still, see "Ponder" below.
Status: spec written. R0 (foundation) built. R2 (built): the Mercury Still, see the section below.

**R11b (built)**: the Compressed, Parallel and Routed Mercury Stills (`redstone/still/StillTiers`), see "Mercury Still tiers" below.

**R11e (built)**: the Compressed, Parallel and Routed Stabilizing Baths, holder `redstone/bath/BathTiers`; see "Stabilizing Bath tiers" under the Stabilizing Bath section.
R13 (built): 15 advancements in `advancement/redstone/` (under `redstone/root`): vermilion, fine_vermilion, purified_cinnabar, cinnabar_retort, sulfur, mercury_still, signal_amalgam, seed_crystal, raw_crystal, charged, supercharged, stabilized (goal), long_road (challenge), red_alloy, capacitor_bank. Lang keys under `advancements.createevenmorerecipes.redstone.<name>.*` (30 keys, one block after the root keys).
**R8 (built)**: `redstone/hardware/RedAlloy` (3 items, one hook in `CreateEvenMoreRecipes` init and tab), `tools/redstone/gen_red_alloy_assets.py` (textures from vanilla copper ingot, Bronze Sheet and Steel Wire onto a 0xB3302A ramp, models), tags `c:ingots|plates|wires/red_alloy` (also in the `c:ingots`, `c:plates`, `c:wires` aggregates) and `hardware_parts`, the three ids at the end of `redstone_synthesis_items`, lang block before the advancement keys. See "Hardware (R8)".
Status: spec written. R0 (foundation) built (see below); R3 (Amalgamator) built.

**R3 (built)**: the Amalgamator, see the Amalgamator section at the end.
Status: spec written. R0 (foundation) built. R1 (Cinnabar Retort) built. R12c (built): Ponder scenes of the three gadgets, see Ponder (R12c).

**R11c (built)**: Compressed, Parallel and Routed Amalgamator, see "Amalgamator tiers" under the Amalgamator section.
Status: spec written. R0 (foundation) built. R1 (Cinnabar Retort) built.
Status: spec written. R0 (foundation) built; R4 (Charge Infuser) built.

**R0a (built)**: `redstone/RedstoneSynthesis` registers the 19 items (static fields named like the ids, upper case; `FoilItem` for the three charged lattices), the 7 fluids (`CINNABAR_SLURRY`, `QUICKSILVER`, `REFINED_QUICKSILVER`, `SPENT_QUICKSILVER`, `MOLTEN_AMALGAM`, `CHARGE_DISTILLATE`, `RED_VAPOR`, each an `OreProcessing.Slurry`) and the five recipe types as `WorkshopRecipeType` fields `RETORTING`, `QUICKSILVER_REFINING`, `AMALGAMATING`, `CHARGE_INFUSING`, `STABILIZING` (`getType()` / `getSerializer()` / `getId()`). Recipe classes in `redstone/recipe/`: `RetortingRecipe` + `RetortingParams` (`minTemperature()`, `fluidResult()`, 1-9 item ingredients, 1-2 results total, at most 1 fluid), `QuicksilverRefiningRecipe` (`fluidInput()`, `fluidResult()`, `heat()`), `AmalgamatingRecipe` (1-4 item ingredients, `fluidInput()`), `ChargeInfusingRecipe` + `ChargeInfusingParams` (`minSpeed()`, default 128), `StabilizingRecipe` (1 item, 1-2 fluids, 1 item + at most 1 fluid result); each has `time()`. Red Vapor is a Blaze Burner fuel like Fuel Gas: 100 mB = 800 ticks (`RedstoneSynthesis.commonSetup`). `RedstoneSynthesisClient` tints the six slurries (the molten one is drawn by `OreProcessingClient`). Hooks: `CreateEvenMoreRecipes` (`init`, `commonSetup`, `tabItems`) and `CreateEvenMoreRecipesClient`. Items go in the Create base tab in ladder order.

R0b (built): `tools/redstone/gen_redstone_assets.py` writes the 19 item textures (`textures/item/redstone/`, recoloured vanilla / mod textures plus a few hand-drawn pixel maps) and `models/item/<id>.json`. Fluids need no textures: slurry / molten / gas fluids (including `red_vapor`, a slurry like `fuel_gas`) use the shared tinted textures.

R0d (built): lang block (37 keys: 19 items, 7 fluids, 9 cash-out tooltips, advancement title and description under `advancements.createevenmorerecipes.redstone.root.*`, matching the Foundry root), `redstone_synthesis_items` item tag, `c:dusts/sulfur`, `quicksilvers` fluid tag, Red Vapor in `flare_fuels`, advancement `redstone/root` (icon `red_rock_grit`).
R0c (built): `tools/redstone/gen_redstone_recipes.py` writes 38 recipes (jaw_crushing 3, kiln_firing 2, splashing 2, drying 1, milling 2, mixing 5, centrifuging 1, flotation 1, retorting 1, quicksilver_refining 2, amalgamating 1, distilling 1, chilling 1, autoclaving 1, cutting 1, charge_infusing 1, charging 1, stabilizing 1, crushing 1, compacting 8, crafting 1) plus the 7 wet `red_rock_grit` sifting recipes (one per mesh) from `tools/workshop/gen_sifter_recipes.py`. L11 is step 22; L1-L10 are `cash_out_l<n>_*`. It checks ge balance, ladder values, the 2.5 cap, no loops (Spent Quicksilver is the allowed wearing catalyst), no metal outputs and scans the datapack for unknown recipes using line ids (sifting `red_rock_grit_*` and `recipe/*/redstone_decor/` are allowed). Only `crafting/redstone/byproduct/` is owned in crafting; machine crafting recipes may go in `crafting/redstone/` but must be allow-listed in the script if they use line ids. Distilling uses `levels` [5, 8] (superheated, not ultra). Sifter wet time = 80 x mesh factor, 100 mB water.

**R5 (built)**: the Stabilizing Bath, package `redstone/bath/` (`StabilizingBaths` holder: block / item / BE type, capabilities, tab; `StabilizingBathBlock`, `StabilizingBathBlockEntity`, client `redstone/bath/client/StabilizingBathClient`, JEI `compat/jei/StabilizingCategory`). See "Stabilizing Bath" below.

The existing gem line (`redstone_ore_chunk` -> `rough_redstone`, see `ore-refining.md`) is untouched; this line is separate and starts from rock, not ore.

## Mercury Still (R2, built)

Package `redstone/still/`: `MercuryStills` (holder: `STILL` machine via `WorkshopMachines.register`, `init`, `registerCapabilities`, `tabItems`; hooks in `CreateEvenMoreRecipes` init, capabilities and tab), `MercuryStillBlock` (property `distilling`, comparator = output fill, `neighborChanged` rescans heat; takes its BE type as a supplier so tiers can reuse it), `MercuryStillBlockEntity(type, pos, state, speed, tankCapacity)` (R11: pass other speed / capacity). Copy of the Pot Still logic (`frontier/still/`) for one fluid in / one fluid out:

- Sits on a heater, `BlazeBurnerBlock.getHeatLevelOf(below)` read on lazy ticks (10) and neighbour changes; recipe `heat()` tested with `testBlazeBurner`; no heat = `NEEDS_HEAT`, nothing consumed. Implements `HeatDemander`. Seething (superheated) runs x1.5, speed 1 progress per tick, so `processing_time` is ticks (200 / 300).
- Tanks: 2000 mB input (fill only fluids some recipe takes; a stuck input can be drained) and 2000 mB output (drain only), fluid capability on every side (and null). A cycle completes only if the output fits whole, else `STALLED` with progress kept.
- Sync only on change (flags, tanks, progress percent), throttled to every 5 ticks. The `distilling` blockstate (set when the running flag changes) swaps to `block_lit.json` (bubbling quicksilver, light level 7); no renderer.
- Goggles: Status (Idle / Needs heat / Distilling n% / Stalled: output full), Heat, both tanks. Lang block `block.createevenmorerecipes.mercury_still*`, `createevenmorerecipes.mercury_still.*`.
- JEI: `compat/jei/QuicksilverRefiningCategory` (one line in `CreateEvenMoreRecipesJEI`; heat bar, time, Blaze Burner catalyst); title `createevenmorerecipes.recipe.quicksilver_refining`.
- Assets: `tools/redstone/gen_mercury_still.py` (textures `textures/block/mercury_still/`, models, blockstate, item model, loot table). `mineable/pickaxe` and `redstone_synthesis_items` are hand-edited.
- Recipe: `recipe/crafting/redstone/machines/mercury_still.json` (2 glass, copper wire, 4 `#c:plates/cast_iron`, Cast Iron Casing, fluid pipe: Cast Iron makes it Thermal-gated).
- Testing: a temporary game test (Blaze Burner with creative fuel via reflection on `applyCreativeFuel`, 1000 mB quicksilver -> 1000 mB refined; no heater = nothing) passed and was removed.

**Condensing Coil hook (Fluid Expansion B12).** `MercuryStillBlockEntity.tick` multiplies its progress step by `CondensingCoils.speed(level, pos)` (1.25 with a `condensing_coil` directly on top, 1 without; every tier, the Parallel / Routed lanes included since each still is a `MercuryStillBlockEntity`), and the goggles call `CondensingCoils.addGoggleLine`. See `fluid-expansion.md`.

### Mercury Still tiers (R11b, built)

Holder `redstone/still/StillTiers` (init, capabilities and tab hooks in `CreateEvenMoreRecipes`; JEI: all three are catalysts of `QuicksilverRefiningCategory`). No Compressed Parallel tier. Base class change: `MercuryStillBlockEntity` got a `batch` constructor arg (runs per cycle), overridable `sampleHeat()` / `heatChanged()`, `heatLevel()` and `fluidHandler(side)`; a base Still (batch 1) behaves as before.

- `compressed_mercury_still`: x2 speed (progress 2 per tick, so the 200-tick recipe takes 100), batch 4 (a cycle needs the whole 4,000 mB in the tank, gives 4,000 mB, needs the whole output to fit), 8,000 mB tanks, same heater rule (Superheated x1.5 on top). Recipe: Still + Thermal Mechanism + 4 Cast Iron Sheet Blocks + 2 Cast Iron Gears + Cast Iron plate (`MSG/SXS/GSB`).
- `parallel_mercury_still` (+ `parallel_mercury_still_lane`, no item, no loot): row of three stills over the `axis` property (`ParallelStillBlock`, `StillLaneBlock` with `positive`, `ParallelStillBlockEntity`; same shape as the Parallel Coil Winder, non-movable, break-together, no wrench rotation). Only the master needs a heater below; each lane's `sampleHeat()` reads the master BE's heat level and the master calls `requestHeatScan()` on its lanes when its own heat changes (lanes also rescan every 10 ticks). Each still has its own 2,000 mB tanks and speed. Recipe: 3 Mercury Stills + Parallel Mechanism + 2 Cast Iron plates + Cast Iron Casing.
- `routed_mercury_still` (+ lane): the Parallel row plus a per-still **drain side**. A fluid machine has no item packages to route, so Routed means: a wrench click on a still sets the clicked face as the only side its output can be drained from (same face again clears it; fill is always from any side); saved in NBT, shown in goggles and the action bar, enforced by a side filter wrapped around the fluid handler (`fluidHandler(side)`). Recipe: shapeless Parallel + Logistics Node + Logistics Mechanism.
- Assets: `tools/redstone/gen_mercury_still.py` (the `TIERS` table: recoloured base, same model shape; row master and lane share one model, blockstates differ by `axis` / `positive`). Lang block after the Still's `jei_time` key.
- Tested with a temporary game test (deleted): Compressed on a creative Blaze Burner (applied twice = Heated): 8000 in -> after one cycle 4000 out / 4000 in; Parallel row with a burner only under the master: the lane refined 1000 mB. Not tested: the Routed drain side, visuals.
**R1 (built)**: the Cinnabar Retort, see "Cinnabar Retort" below.
**R11a (built)**: the Compressed, Parallel and Routed Cinnabar Retorts, see "Retort tiers" under "Cinnabar Retort".

The existing gem line (`redstone_ore_chunk` -> `rough_redstone`, see `ore-refining.md`) is untouched; this line is separate and starts from rock, not ore.

## Cinnabar Retort (R1)

Package `redstone/retort/`: `CinnabarRetorts` (holder: `RETORT` machine, `init`, `registerCapabilities`, `tabItems`; constants `BASE_SPEED` 1.0 and `BASE_BATCH` 1), `CinnabarRetortBlock` (FACING + LIT, light 12 while lit, comparator = output slot fill, right-click Coke / ingredient puts it in, empty hand takes the outputs), `CinnabarRetortBlockEntity` (a `SmartBlockEntity` + `TemperatureSource` + `BellowsTarget` + `HotBlastTarget`; the constructor takes `speed` and `batch`, R11 passes other values), `RetortRecipes` (retorting recipes with merged counted requirements, cached per `RecipeManager`). JEI: `compat/jei/RetortingCategory` (id `retorting`, catalyst the retort, "Needs N degrees C (Band)", the fluid + items; it also registers the info page), one line in `CreateEvenMoreRecipesJEI`. Hooks in `CreateEvenMoreRecipes`: `init`, `registerCapabilities`, tab items. No client class: the model is static.

Numbers (copied into lang and the JEI info page `createevenmorerecipes.info.redstone.cinnabar_retort`; change together):
- Fuel slot takes `#c:coal_coke` only; 1 Coke burns 1600 ticks. A new Coke is lit only if a recipe has its ingredients, it is not stalled and no redstone signal is given (so an idle retort wastes no Coke).
- While a Coke burns the target is 600 (no air), 950 (Bellows air: strength sum >= 0.5 within `Temperature.AIR_TIMEOUT`), 1150 (hot blast of strength >= 0.5, which also counts as air); otherwise ambient. `Temperature.step` every `Temperature.UPDATE_INTERVAL`.
- Recipe pick: the hottest recipe the 6 input slots satisfy and the temperature reaches, else the coolest unreached one; re-picked every 10 ticks and when the inputs change (saved progress survives a reload). Progress only at temperature >= `min_temperature`, x1.5 above 1100, times `speed`. A finished cycle runs up to `batch` cycles if the tank and the 2 output slots fit them, else it waits (STALLED; delivery is retried every 5 ticks whatever the temperature). The Quicksilver tank is 4000 mB.
- Items: top and sides = 6 input slots (only recipe ingredients) + fuel slot (Coke only), nothing extracted; bottom = the 2 output slots (extract only). Fluid: drain only, every side.
- Goggles: Status (Idle / Too cold: needs N / Retorting n% / Stalled: output full / Out of fuel), temperature + band, target, fuel, Bellows air, hot blast, tank. Synced only on change (at most every 5 ticks).
- Pyrometer: reads any `TemperatureSource` block entity, so it works on the retort with no change.
- Recipe (hand-written, Thermal gate through Cast Iron): `recipe/crafting/redstone/machines/cinnabar_retort.json` (4 Cast Iron plates, 2 Cast Iron Casings, 2 Fluid Pipes, a Blast Furnace). Block is in `mineable/pickaxe` and at the end of `redstone_synthesis_items`.
- Assets: `tools/redstone/gen_cinnabar_retort.py` (textures `textures/block/cinnabar_retort/`, models `block/cinnabar_retort/{lit,unlit}.json`, blockstate, item model, loot table); a rerun leaves `git status` clean.
- Testing: a temporary game test (deleted again, 2 tests passed): with Coke, 5 Purified Cinnabar and Bellows + hot blast every tick it made 1000 mB Quicksilver + 1 Sulfur, emptied the inputs and showed LIT; without air it sat at 600 or less, did nothing and consumed nothing. Not looked at in a client: the model and its door texture.
**R4 (built)**: the Charge Infuser, see its section below.
**R11d (built)**: the Compressed, Parallel and Routed Charge Infusers, see "Charge Infuser tiers" below.

The existing gem line (`redstone_ore_chunk` -> `rough_redstone`, see `ore-refining.md`) is untouched; this line is separate and starts from rock, not ore.

### Retort tiers (R11a)

Holder `redstone/retort/RetortTiers` (blocks `compressed_cinnabar_retort`, `parallel_cinnabar_retort`, `routed_cinnabar_retort`, lane blocks `parallel_cinnabar_retort_lane`, `routed_cinnabar_retort_lane` with no item and no loot; hooks in `CreateEvenMoreRecipes`: `init`, `registerCapabilities`, tab items). The Coil Winder pattern (`hardware.md`): Compressed = the same classes with bigger numbers, Parallel / Routed = a row of three whole machines. No Compressed Parallel tier. All tiers use `CinnabarRetortBlockEntity` (one BE type per block); the base retort's behaviour is unchanged (the old 5-arg constructor still gives 6 / 2 / 4000).
- **Compressed**: speed x2 (`RetortTiers.COMPRESSED_SPEED`), batch 4 runs per cycle, 12 input slots, 4 output slots, 16000 mB tank. One cycle still burns the same Coke (1600 ticks per Coke), so it is fuel-efficient: 20 Purified Cinnabar -> 4000 mB Quicksilver + 4 Sulfur in 100 ticks.
- **Row** (`RetortRowBlock` master, `axis` = row axis perpendicular to the placer's look, plus `facing` and `lit`; `RetortLaneBlock` on each side with `axis`, `positive`, `facing`, `lit`, same `FACING` as the master): placement needs both neighbours replaceable, lanes are placed in `onPlace`, breaking any of the three breaks all, no wrench rotation, `create:non_movable` + `pushReaction(BLOCK)`. Every block has the base numbers (6 in / 2 out / 4000 mB) and its own inventory and tank. **Only the master burns Coke and takes Bellows air and hot blast** (`onBellows` / `onHotBlast` ignore a lane); the master lights a Coke while ANY of the three has work that is not stalled, a redstone signal on the master stops it. A lane reads the master's temperature (`temperature()` / `targetTemperature()` forward, so the Pyrometer and goggles work on any of the three) and its goggles show the master's fuel and air. Coke inserted into a lane (hand or item capability) goes to the master's fuel slot.
- **Routed**: the row plus a `LaneRoutes` (3, on the master; wrench a block to edit its lane's route, `RoutedMachines.wrench`). A package its lane's route accepts (`PackageProcessing.accepts`) can be inserted into an input slot; while one sits there the lane runs a package job instead of a recipe: `PackageProcessing.stroke(..., whole = true)` retorts every stack some recipe can use whole (the hottest recipe the stack can supply; Sulfur goes back into the package, the fluid into the lane's tank, never more than the tank holds, an unprocessed remainder stays in the package), and the repacked package(s) go to the output slots. Job time = the runs' times added up (no speed gain), needed temperature = the hottest recipe used, both a pure function of the package so progress is stable; same stall rule (waits while the output slots cannot take the packages). Job state saves as `Job` in NBT.
- Recipes (hand-written, `recipe/crafting/redstone/machines/`): `compressed_cinnabar_retort` shaped `SSS`/`BXB`/`GTG` (3 Steel Sheet Blocks, 2 Compressed Firebricks, Cinnabar Retort, 2 `#c:gears/steel`, Thermal Mechanism, like the Compressed Blast Furnace); `parallel_cinnabar_retort` shaped `HHH`/`SMS`/` C ` (3 Cinnabar Retorts, Parallel Mechanism, 2 `#c:plates/steel`, Andesite Casing); `routed_cinnabar_retort` shapeless Parallel + Logistics Node + Logistics Mechanism. The Thermal gate comes through the retorts.
- Assets: `tools/redstone/gen_cinnabar_retort_tiers.py` recolours the base retort's shapes (Compressed: blue steel with dark copper fittings and extra bands; Parallel: red iron; Routed: magenta iron): textures, lit / unlit models, blockstates (master and lanes), item models, loot tables of the three item blocks. `tools/check_assets.py` lists the lanes in `NO_ITEM` / `NO_LOOT`. JEI: the three are catalysts of `RetortingCategory` and have an info page (`createevenmorerecipes.info.redstone.cinnabar_retort_tiers`).
- Testing: a temporary game test (deleted again, 3 passed): Compressed runs 4 batches of 5 `purified_cinnabar` in one cycle (4000 mB + 4 Sulfur); a Parallel row forms 3 blocks, a lane with inputs makes Quicksilver at the master's temperature while the master's tank stays empty, and breaking a lane removes the master and the other lane; a Routed lane takes an addressed package of 10 Purified Cinnabar and outputs a package addressed by its route plus 2000 mB. Not checked by eye.

## Charge Infuser (R4)

Package `redstone/infuser/`: `ChargeInfusers` (holder: `INFUSER` machine = block, item, BE type through `WorkshopMachines.register`; `commonSetup` gives 32 SU/RPM and the Workshop Display Source (status / progress / contents); `registerCapabilities`; `tabItems`), `ChargeInfuserBlock` (extends `WorkshopMachineBlock`; horizontal `axis` property: the shaft runs through it sideways, placement lines up with a neighbouring shaft or runs left to right; `working` boolean for the glow; comparator = progress 0-15), `ChargeInfuserBlockEntity` (extends `WorkshopMachineBlockEntity<ChargeInfusingRecipe>`), `client/ChargeInfuserClient` (partials `armature`, `armature_x`, `armature_z`; a `KineticBlockEntityRenderer` picks the X or Z partial because Create's kinetic transform only spins a model about its axis, the Flywheel visual `SingleAxisRotatingVisual.of(ARMATURE)` turns the Y-authored partial itself). JEI `compat/jei/ChargeInfusingCategory` (arrow, machine, "Needs N RPM"; one line in `CreateEvenMoreRecipesJEI`).

Numbers: stress 32 SU/RPM; layout `MachineLayout.items(1, 1)` (one input slot of up to 64, one output slot, one run per cycle); a recipe's `processing_time` is its length in ticks at 128 RPM, so progress per tick is |RPM| / 128 x lubrication x upgrades x `speedFactor` (the base counts at 16 RPM, so `processingTime` is `time x 8`). Needs the recipe's `min_speed` (`requiredRpm()`, a new overridable on `WorkshopMachineBlockEntity` used by the state, tick, goggles and Display Source; default the layout's `minRpm`): below it the state is `TOO_SLOW` ("Too slow: needs N RPM") and nothing progresses. The line's only recipe (faceted -> charged lattice) is 200 ticks at 128 RPM, 100 at 256. Output full: stalls with the progress kept. Items go in from the top and the sides, out from below (`itemHandler(Direction)`: side `null` sees everything); belts and funnels work, a Mechanical Arm point was not registered (the sided handlers would not suit it).

Tiering (R11): the protected BE constructor takes `compressed`, a `MachineLayout` (slots, `maxRuns` = batch size) and `speedFactor`; the block has a protected `compressed` constructor. Stress comes from the block's registered impact (x8 when compressed).

Assets: `tools/redstone/gen_charge_infuser.py` also writes the tiers: models `block/<id>/{block,block_working,armature,armature_x,armature_z,item}`, a dark steel casing and dark winding for the Compressed one (`textures/block/compressed_charge_infuser/`), the Parallel / Routed tiers' andesite casing copies referenced from `parallel_kinetics` / `routed_parallel_kinetics`, blockstates (the lanes use the master's variants), item models and loot tables of the three machines.
- Testing: a temporary game test (deleted again; 4 tests passed): Compressed at 256 RPM turned 5 lattices into 5 charged ones in one cycle (2 output slots) and at 64 RPM produced nothing in 600 ticks (`TOO_SLOW`); a Parallel row placed its two lanes (north / south of an X-axis master, `positive` right) and a lane charged a lattice with only the master powered; a Routed master placed its lanes and removing the master removed them. Not tested: package jobs, the route screen, stress with per-lane upgrades. Not looked at in a client: the tier models and textures, lane armature alignment.

Assets: `tools/redstone/gen_charge_infuser.py` (textures `textures/block/charge_infuser/{pole,winding,glow}.png`, models `block/charge_infuser/{block,block_working,armature,armature_x,armature_z,item}`, blockstate, item model, loot table; the casing is the Steel Casing texture). `block_working` has the emissive arc faces (`neoforge_data` light 15, cutout). Crafting recipe `recipe/crafting/redstone/machines/charge_infuser.json` (Steel Casing, Kinetic Mechanism, 2 Thermal Mechanisms, 2 Copper Wire, Redstone Block, 2 Shafts; Thermal-gated). Lang block at the end of `en_us.json` (name, description, speed line, JEI title and "Needs %s RPM").

Testing: a temporary game test (deleted again; 2 tests passed): a Creative Motor facing the infuser's shaft at 256 RPM turns 2 faceted lattices into charged ones (output below), at 64 RPM nothing is produced in 450 ticks, the state is `TOO_SLOW` and the progress 0; items go in from the top and are refused from below, nothing can be taken from the top. Not looked at in a client: the body, working glow and armature models, the rotor's alignment on a Z shaft without Flywheel, the sparks.

### Charge Infuser tiers (R11d)

Package `redstone/infuser/`: `InfuserTiers` (own holder: `COMPRESSED`, `PARALLEL`, `ROUTED` machines, `PARALLEL_LANE` / `ROUTED_LANE` (block without item or loot table + BE type), `commonSetup` (stress, Display Source), `registerCapabilities`, `tabItems`; one-line hooks next to `ChargeInfusers`' in `CreateEvenMoreRecipes`), `ParallelChargeInfuserBlock` (master), `ChargeInfuserLaneBlock`, `ParallelChargeInfuserBlockEntity` (master and lane, a `RoutedMachine`), `client/InfuserTiersClient` (per-tier armature partials `<id>/armature{,_x,_z}`, renderer and Flywheel visual for every type including the lanes). `ChargeInfuserBlock` got a protected constructor taking the BE type supplier. JEI: the three blocks are catalysts of `ChargeInfusingCategory`. No Compressed Parallel tier. Not given Mechanical Arm points (as the plain Infuser).
- **Compressed**: `ChargeInfuserBlockEntity.LAYOUT.compressed()` (1 input slot, 2 output slots, 16 runs per cycle), x2 speed (the base's compressed flag), stress 32 x 8 = 256 SU/RPM. A recipe's `min_speed` applies to the real RPM (the lattice still needs 128): at 256 RPM it does 5 lattices in one cycle, at 64 RPM nothing.
- **Parallel / Routed**: a row of three whole infusers. The shaft runs along `axis` as on the plain infuser (placement still lines up with a neighbouring shaft) and the **row runs across it** (`ParallelChargeInfuserBlock.rowAxis`, the horizontal axis that is not `axis`), so the lanes never stand in the shaft's line. The master is the middle block and the only one on the kinetic network; `ChargeInfuserLaneBlock` (`axis` = the master's, `positive` = which side) has no shaft, takes its master's speed and theoretical speed (so its state, goggles and progress compare the master's RPM with the recipe's `min_speed`) and its own inventory, upgrades and sided item handler (in from the top and sides, out from below). A lane renders and spins its own armature. Placement needs both row sides free; breaking any part breaks the row; no wrench rotation, `create:non_movable`; a structure rotation turns lanes consistently. Stress registered 96 SU/RPM (Parallel, 3 x 32) and 144 (Routed, x1.5), split over the lanes as the Coil Winder does (per-lane upgrades). Same copy of the Coil Winder pattern: the three lanes' routes live on the master.
- **Routed**: a package whose address a lane's route accepts goes into the lane's input slot and runs as one job: each item in it that a `charge_infusing` recipe takes is charged (all of the stack), the job lasts the sum of the runs' times and needs the **highest `min_speed`** among the contents (`requiredRpm()` override), the repacked package comes out. Wrench on a lane opens that lane's route.
- Crafting (`recipe/crafting/redstone/machines/`): Compressed = Charge Infuser + 4 Steel Sheet Blocks + Thermal Mechanism + 2 Steel Gears + Steel Bolt (the Compressed Coil Winder's shape); Parallel = 3 Charge Infusers + Parallel Mechanism + 2 steel plates + Andesite Casing (the Parallel Coil Winder's shape); Routed = shapeless Parallel + Logistics Node + Logistics Mechanism. The three items are at the end of `redstone_synthesis_items`.
- ## Rules (every stage follows these)

- **Ids are fixed below.** A stage registers only its own ids. It refers to another stage's blocks, items and fluids by id (`BuiltInRegistries.*.get(ResourceLocation)` at use time, never in a static initialiser) or by tag, never by another stage's Java field. Exception: R0's `RedstoneSynthesis` holder and the recipe classes in `redstone/recipe/` are the shared API every later stage may import.
- Each stage registers in its **own holder class** with one-line hooks in `CreateEvenMoreRecipes` / `CreateEvenMoreRecipesClient`, writes its lang keys as **one contiguous block** in `en_us.json`, and its assets come from its **own generator script** under `tools/redstone/`.
- **Ladder cap.** The line never gives more than **2.5 redstone per Red Rock Grit**, and every cash-out point gives exactly its ladder value (table below). `tools/redstone/gen_redstone_recipes.py` checks this and exits 1 on a violation.
- **No loops**: nothing turns a later intermediate back into an earlier one (the generator checks the recipe graph). Byproducts (Sulfur, Red Silt, Red Vapor, Spent Quicksilver) never become a line input except where listed (Sulfur into the Amalgamator, Spent Quicksilver back into Refined at a loss).
- **No metal.** Quicksilver is **fluid only**: no ingot, nugget, block, `c:ingots/*` / `c:nuggets/*` / `c:dusts/*` tag, and it never enters the ore line. No recipe of this update outputs any metal item. None of our intermediates go in `c:dusts/*` (Sulfur is the one exception: `c:dusts/sulfur`, it is not an ore intermediate).
- **Thermal gate**: the Cinnabar Retort, Mercury Still, Amalgamator, Charge Infuser and Stabilizing Bath recipes each contain a Thermal Mechanism or an already gated input (Cast Iron is gated).
- **Hand-copied numbers**: JEI info text and lang quote the ladder and machine constants. Change them together.
- **Performance**: no per-tick world scans; neighbours cached and revalidated on neighbour change / lazy tick; client sync only on change.

## The ladder (redstone per Red Rock Grit)

| Ladder | Tier | Cash-out item | Cash-out recipe | Per grit |
|---|---|---|---|---|
| L1 | Frontier | `vermilion_powder` | compacting 5 -> 1 redstone | 0.2 |
| L2 | Frontier | `fine_vermilion` | compacting 10 -> 3 | 0.3 |
| L3 | Thermal | `cinnabar_concentrate` | compacting 20 -> 9 | 0.45 |
| L4 | Thermal | `purified_cinnabar` | compacting 5 -> 3 | 0.6 |
| L5 | Foundry | 1000 mB `quicksilver` | mixing (no heat) 1000 mB -> 4 | 0.8 |
| L6 | Foundry | 1000 mB `refined_quicksilver` | mixing (no heat) 1000 mB -> 5 | 1.0 |
| L7 | Industry | `signal_amalgam` | compacting 4 -> 5 | 1.25 |
| L8 | Industry | `redstone_seed_crystal` | compacting 2 -> 3 | 1.5 |
| L9 | Kinetic | `charged_redstone_lattice` | compacting 5 -> 9 | 1.8 |
| L10 | Kinetic | `supercharged_redstone_lattice` | compacting 10 -> 21 | 2.1 |
| L11 | Kinetic | `redstone_lattice_shard` (end of line) | milling 1 -> 1 | 2.5 |

**Grit equivalents (ge)**, used by the generator's check. Every solid line item from `red_rock_grit` to `stabilized_redstone_lattice` is 1 ge; `redstone_lattice_shard` is 0.4 ge (2.5 shards per lattice); `quicksilver`, `refined_quicksilver` and `spent_quicksilver` are 5 ge per 1000 mB; `cinnabar_slurry`, `molten_amalgam` and `charge_distillate` are 4 ge per 1000 mB. The generator checks that (a) no recipe outputs more ge than it consumes (expected values for chances), (b) each cash-out gives exactly its ladder value per ge, and (c) nothing beats 2.5 redstone per ge anywhere.

## The full line (recipes, all generated by `tools/redstone/gen_redstone_recipes.py` into `recipe/<type>/redstone/`)

`ID` = `createevenmorerecipes:`. Times are suggestions the generator fixes; counts are exact.

### Frontier (Andesite / Copper; no Bronze)
1. **Jaw Crusher** (`jaw_crushing`, 200 t): `create:crimsite` -> 1 `red_rock_grit` + 25% `red_rock_grit`; `minecraft:netherrack` -> 50% `red_rock_grit`; `minecraft:red_sand` -> 50% `red_rock_grit`. (Granite and Red Sandstone already have Jaw Crusher recipes; leave them.)
2. **Sifter, wet only** (added to `tools/workshop/gen_sifter_recipes.py`, the owner of `recipe/sifting/`; any mesh): `red_rock_grit` -> 1 `cinnabar_flakes` + 25% `red_silt`. No dry recipe.
3. **Pottery Kiln** (`kiln_firing`, 100 t): `cinnabar_flakes` -> `vermilion_powder`. **L1.**
4. **Bulk Washing** (`create:splashing`): `vermilion_powder` -> `washed_vermilion`.
5. **Bulk Drying** (`drying`): `washed_vermilion` -> `vermilion_cake`.
6. **Millstone** (`create:milling`, 100 t): `vermilion_cake` -> `fine_vermilion`. **L2.**

### Thermal (needs the Centrifuge)
7. **Mixer, heated**: 4 `fine_vermilion` + 1000 mB `distilled_water` -> 1000 mB `cinnabar_slurry`.
8. **Centrifuge** (`centrifuging`, 300 t): 1000 mB `cinnabar_slurry` -> 4 `cinnabar_concentrate` + 25% `red_silt` + 250 mB `minecraft:water`. **L3.**
9. **Flotation Cell** (`flotation`, 200 t): 4 `cinnabar_concentrate` + 250 mB `frothing_agent` -> 4 `purified_cinnabar` + 100 mB `minecraft:water` (no Tailings: Tailings reclaim into metal). **L4.**

### Foundry (Cast Iron, temperature)
10. **Cinnabar Retort** (new, R1; `retorting`, 200 t, `min_temperature` 800): 5 `purified_cinnabar` -> 1000 mB `quicksilver` + 1 `sulfur`. **L5.**
11. **Mercury Still** (new, R2; `quicksilver_refining`, 200 t, heated): 1000 mB `quicksilver` -> 1000 mB `refined_quicksilver`. Also 1000 mB `spent_quicksilver` -> 900 mB `refined_quicksilver` (300 t, heated). **L6.**

### Industry (Steel)
12. **Amalgamator** (new, R3; `amalgamating`, 160 t): 1000 mB `refined_quicksilver` + 2 `minecraft:glowstone_dust` + 1 `sulfur` -> 5 `signal_amalgam`. **L7.**
13. **Mixer, superheated**: 4 `signal_amalgam` -> 1000 mB `molten_amalgam`.
14. **Distillation Column** (`distilling`, superheated, 200 t): 1000 mB `molten_amalgam` -> 1000 mB `charge_distillate` (level 5) + 250 mB `red_vapor` (level 8).
15. **Cryo Chiller** (`chilling`, 200 t): 1 `minecraft:quartz` + 250 mB `charge_distillate` -> 1 `redstone_seed_crystal`. **L8.**

### Kinetic
16. **Autoclave** (`autoclaving`, 300 t, not ultra): 1 `redstone_seed_crystal` + 250 mB `charge_distillate` -> 2 `raw_redstone_crystal`.
17. **Mechanical Saw** (`create:cutting`, 100 t): `raw_redstone_crystal` -> `faceted_redstone_lattice`.
18. **Charge Infuser** (new, R4; `charge_infusing`, 200 t, `min_speed` 128): `faceted_redstone_lattice` -> `charged_redstone_lattice`. **L9.**
19. **Storm Collector** (`charging`, charge 400): `charged_redstone_lattice` -> `supercharged_redstone_lattice`. **L10.**
20. **Stabilizing Bath** (new, R5; `stabilizing`, 200 t): `supercharged_redstone_lattice` + 100 mB `refined_quicksilver` + 100 mB `coolant` -> `stabilized_redstone_lattice` + 100 mB `spent_quicksilver`.
21. **Crushing Wheels** (`create:crushing`, 150 t): `stabilized_redstone_lattice` -> 2 `redstone_lattice_shard` + 50% `redstone_lattice_shard`.
22. **Millstone** (`create:milling`, 50 t): `redstone_lattice_shard` -> 1 `minecraft:redstone`. **L11.**

The bath's quicksilver is a catalyst that wears: 100 mB Refined -> 100 mB Spent, and Spent comes back at 900 / 1000 (step 11), so the line slowly eats Quicksilver and stays under 2.5.

### Byproducts (generated by the same script, `recipe/<type>/redstone/byproduct/`)
- Gunpowder: mixing 1 `sulfur` + 1 `minecraft:charcoal` + 1 `minecraft:bone_meal` -> 2 `minecraft:gunpowder`.
- Red dye: crafting shapeless 1 `vermilion_powder` -> 2 `minecraft:red_dye`.
- Red Silt: Pottery Kiln `red_silt` -> `red_silt_brick` (item, R0); splashing `red_silt` -> 50% `minecraft:clay_ball`.
- Red Vapor: a fuel. Fluid tag `createevenmorerecipes:flare_fuels` (R0d) and `BurnerFluidFuel.register` with the same numbers as Fuel Gas (R0a).

## Ids

### Items (R0, `RedstoneSynthesis`; plain `Item`, all in `redstone_synthesis_items`; texture hint in brackets)

| id | Lang | Texture |
|---|---|---|
| `red_rock_grit` | Red Rock Grit | `iron_ore_dust` style grit recoloured brick red `0x9E3B2E` |
| `cinnabar_flakes` | Cinnabar Flakes | flat red-pink shards `0xC2343F` with grey rock bits |
| `vermilion_powder` | Vermilion Powder | redstone dust shape, orange-red `0xE34234` |
| `washed_vermilion` | Washed Vermilion | vermilion powder, darker and glossy (wet) |
| `vermilion_cake` | Vermilion Cake | a cracked flat cake, `0xD4402E` |
| `fine_vermilion` | Fine Vermilion | finer dust, brighter `0xF0503A` |
| `cinnabar_concentrate` | Cinnabar Concentrate | `redstone_concentrate` recoloured `0xB0303A` |
| `purified_cinnabar` | Purified Cinnabar | a rhombic crystal `0xD0202E`, white highlight |
| `sulfur` | Sulfur | yellow dust `0xE8D23A` (tag `c:dusts/sulfur`) |
| `red_silt` | Red Silt | clay ball shape recoloured `0xA65A45` |
| `red_silt_brick` | Red Silt Brick | brick recoloured `0xA65A45` |
| `signal_amalgam` | Signal Amalgam | silvery lump with red and yellow glints |
| `redstone_seed_crystal` | Redstone Seed Crystal | small glowing red crystal |
| `raw_redstone_crystal` | Raw Redstone Crystal | amethyst shard shape recoloured `0xC81010` |
| `faceted_redstone_lattice` | Faceted Redstone Lattice | cut gem with a grid |
| `charged_redstone_lattice` | Charged Redstone Lattice | the lattice, brighter, yellow sparks |
| `supercharged_redstone_lattice` | Supercharged Redstone Lattice | brightest, white-hot core, blue sparks |
| `stabilized_redstone_lattice` | Stabilized Redstone Lattice | the lattice in a thin silver (quicksilver) rim |
| `redstone_lattice_shard` | Redstone Lattice Shard | a sharp red shard |

`charged_*`, `supercharged_*` and `stabilized_*` have the enchantment glint (`isFoil` true).

### Fluids (R0; through `OreProcessing.slurry(id, tint, hot)` / `OreProcessing.molten(id, tint)` like `quartz_solution`, or the Industry fuel-gas pattern for `red_vapor`; bucketless)

| id | Lang | Kind | Tint |
|---|---|---|---|
| `cinnabar_slurry` | Cinnabar Slurry | slurry, hot | `0xFFB8323A` |
| `quicksilver` | Quicksilver | slurry, not hot | `0xFFC9CCD1` |
| `refined_quicksilver` | Refined Quicksilver | slurry, not hot | `0xFFEDEFF3` |
| `spent_quicksilver` | Spent Quicksilver | slurry, not hot | `0xFF7D7A80` |
| `molten_amalgam` | Molten Amalgam | molten | `0xFFD4504A` |
| `charge_distillate` | Charge Distillate | slurry, not hot | `0xFFFF3B3B` |
| `red_vapor` | Red Vapor | gas like `fuel_gas` | `0xFFE07070` |

Fluid tag `createevenmorerecipes:quicksilvers`: `quicksilver`, `refined_quicksilver`.

### Recipe types (R0, `redstone/recipe/`; all Create `StandardProcessingRecipe`-style with own params where needed, copy `BlastSmeltingRecipe` + `BlastSmeltingParams` for `min_temperature`, `GalvanizingRecipe` for item+fluid; each registered type + serializer in `RedstoneSynthesis`; repeated item entries are counts)

| Type | Class | JSON |
|---|---|---|
| `retorting` | `RetortingRecipe` + `RetortingParams` | 1-9 item ingredients, 1-2 results (at most 1 fluid), `processing_time`, required `min_temperature` |
| `quicksilver_refining` | `QuicksilverRefiningRecipe` | exactly 1 fluid ingredient, exactly 1 fluid result, `processing_time`, `heat_requirement` |
| `amalgamating` | `AmalgamatingRecipe` | 1-4 item ingredients, exactly 1 fluid ingredient, 1-2 item results, `processing_time` |
| `charge_infusing` | `ChargeInfusingRecipe` + `ChargeInfusingParams` | exactly 1 item, exactly 1 item result, `processing_time`, `min_speed` (int RPM, default 128) |
| `stabilizing` | `StabilizingRecipe` | exactly 1 item, 1-2 fluid ingredients, 1 item result + at most 1 fluid result, `processing_time` |

Example (`retorting`): `{"type":"createevenmorerecipes:retorting","ingredients":[{"item":"createevenmorerecipes:purified_cinnabar"}, x5],"results":[{"id":"createevenmorerecipes:quicksilver","amount":1000},{"id":"createevenmorerecipes:sulfur","count":1}],"processing_time":200,"min_temperature":800}`. Fluid ingredients are `{"type":"neoforge:single","fluid":"...","amount":N}` as everywhere else.

### Machines (blocks, ids fixed; each stage builds one)

| Stage | Block id | Lang | Tier / sibling to copy | Notes |
|---|---|---|---|---|
| R1 | `cinnabar_retort` | Cinnabar Retort | Cast Iron; `foundry/bessemer` + `foundry/heat` | A `TemperatureSource` + `BellowsTarget` + `HotBlastTarget`. Burns Coke (fuel slot). Target temperature: 600 with no air, 950 with Bellows air (strength >= 0.5 within `Temperature.AIR_TIMEOUT`), 1150 with a hot blast too; `Temperature.step`. Runs the hottest recipe it reaches (`min_temperature`); above 1100 it works x1.5. Input slots (items), a 4000 mB output tank (Quicksilver), an output slot (Sulfur). Pyrometer-readable. |
| R2 | `mercury_still` | Mercury Still | Cast Iron; `frontier/still` (Pot Still) | Sits on a heater (`heat_requirement`), 2000 mB in / 2000 mB out tanks. |
| R3 | `amalgamator` | Amalgamator | Steel; kinetic, like the Pot Still or Galvanizing Vat machines with a shaft | Shaft-driven stirrer, 8 SU/RPM, speed scales progress. Item input (4 slots), 2000 mB fluid tank, output slots. |
| R4 | `charge_infuser` | Charge Infuser | Steel / Kinetic; `frontier/lathe` or `workshop/machine` base | Needs `min_speed` RPM (recipe) or it idles; 32 SU/RPM; progress x \|RPM\|/128. One input, one output slot, comparator = progress. |
| R5 | `stabilizing_bath` | Stabilizing Bath | Steel; `frontier/galvanizing` (Galvanizing Vat) | Dip bath: two input tanks (Quicksilver + Coolant), a Spent tank, item slot. |

R11 (later) adds `compressed_<id>`, `parallel_<id>`, `routed_<id>` for each (see `parallel.md`, `compressed.md`).

### Hardware (R8) (built)
`red_alloy_ingot` (mixing, heated: 1 `#c:ingots/copper` + 4 `minecraft:redstone` -> 1; `recipe/mixing/redstone_hardware/`), `red_alloy_sheet` (`create:pressing`; `recipe/pressing/redstone_hardware/`), `red_alloy_wire` (Trip Hammer 1 `c:plates/red_alloy` -> 4 in 3 strikes, `recipe/hammering/wire/`; Coil Winder 1 `c:ingots/red_alloy` -> 8, 80 ticks, `recipe/coiling/`, a `COILING` entry of the Fabrication generator, 2.00x like Copper Wire). Nothing turns Red Alloy back into copper or redstone (no melting, crushing or salvaging; the salvage generator is a hand list and has no Red Alloy entry). The cost model (`part_costs.py`) prices Red Alloy ingot / sheet and `c:*/red_alloy` as copper, nugget for nugget (redstone carries no metal), so wire yields and alternatives are checked exactly like Copper Wire.

Hardware alternatives (`tools/hardware/gen_hardware_recipes.py`, group `Signal blocks (Red Alloy Wire)`, `recipe/crafting/hardware/alt/`, all within 1.35-1.5x):
- `redstone_link`: 1 Transmitter + 1 Andesite Casing + 2 Red Alloy Wire -> 3 Redstone Links (Create's: 2 from Transmitter + Casing), 1.387x.
- `logistics_node`: 2 Electron Tubes + 2 Brass Plates + 2 Package Filters + 2 Red Alloy Wire -> 2 nodes, 1.404x.
- `logistics_filter`: 2 Logistics Nodes + 3 Paper + 4 Red Alloy Wire -> 3 filters, 1.406x.
- Skipped: Advanced Redstone Link (the cost model does not price the Logistics Mechanism it needs; the generator supports only a priced route) and the Network tier's signal blocks (no clear fit). The generator takes several alternatives of one item only under different file names; these blocks have no other hardware alternative.

### Gadgets (R9, built)
Package `redstone/gadget/` (holder `RedstoneGadgets`, one hook in `CreateEvenMoreRecipes.init` and `tabItems`, no client hook), assets from `tools/redstone/gen_redstone_gadgets.py` (textures, models, blockstates, item models, loot tables), crafting recipes hand-written in `recipe/crafting/redstone/gadget/` (the recipe generator allow-lists that dir: it must never output redstone or a line item). Each block has a `SmartBlockEntity` (goggles).
- `mercury_tilt_switch` (Mercury Tilt Switch; `FACING` all 6 = the block's up, `tilt` 0-3 = signal / 4, the bead's bucket). Signal = angle between the block's up and world up, 0-90 degrees -> 0-15 (rounded down, past 90 = 15). On a Sable sub-level the angle includes the sub-level's orientation (`SableCompat.tiltDegrees`, which returns -1 off a sub-level); off one: UP 0, sideways 15, DOWN 15. Cached; recomputed on the first tick, every 10 ticks on a sub-level and every 40 off one (only to notice an assembly); neighbours and comparators update only when the value changes. Weak power to every side; comparator = the same value. Recipe: glass pane + brass ingot + Purified Cinnabar + redstone -> 2.
- `capacitor_bank` (Capacitor Bank; `FACING` = the input side, the back, like a repeater; the pulse leaves the opposite side; `charge` 0-4 = ceil(stored / 16)). Every rising edge at the back stores 1 (max 64). A signal on either side starts a discharge: one 2-tick pulse of 15 out the front every 4 ticks per stored charge until empty; charges arriving meanwhile are paid out too, and the discharge continues if the side signal drops. Comparator = stored x 15 / 64 rounded down; goggles show stored / 64; saved in NBT. Recipe `PCP/LRL/PCP` (copper plate, comparator, Charged Redstone Lattice, redstone block).
- `signal_amplifier` (Signal Amplifier; a `DiodeBlock`, `FACING` = the input side like a repeater, `powered`). Input at the back >= the threshold (`ScrollValueBehaviour` 1-15, default 1, on the top face; changing it re-checks after 1 tick) -> 15 at the front after 1 tick, else 0. Recipe `TST/SLS` (redstone torch, smooth stone, Supercharged Redstone Lattice) -> 2.

#### Ponder (R12c, built)
`redstone/ponder/scenes/GadgetScenes.java`, structures from `tools/ponder/redstone_gadgets.py` (`ponder/redstone/<name>.nbt`), tag `redstone_synthesis`. Not checked by eye. Scenes set every power / tilt / charge by hand (no server logic in Ponder):
- `redstone/mercury_tilt_switch` "Tilt Switch" (`mercury_tilt_switch`): upright 0, sideways 15, upside down 15, each with dust and a lamp; text on the Sable sub-level reading the true ship tilt.
- `redstone/capacitor_bank` "Storing Pulses" (`capacitor_bank`): three lever pulses stored, comparator readout (x 15 / 64), side lever discharging three pulses into a lamp, charge texture.
- `redstone/signal_amplifier` "Boosting Signals" (`signal_amplifier`): a weak (7) dust line restored to 15, the scroll threshold (1-15), threshold 8 blocking, 7 passing.

### Decor (R10, `tools/redstone/gen_redstone_decor.py`)
R10 (built): holder `redstone/decor/RedstoneDecor.java` (vanilla `Block` / `StairBlock` / `SlabBlock` / `WallBlock` / `RedstoneLampBlock`, hooked from `CreateEvenMoreRecipes`); 23 blocks, all written by `tools/redstone/gen_redstone_decor.py` (textures in `textures/block/redstone/`, models, blockstates, loot, tag appends, lang block, recipes; rerun leaves git clean). Final ids: `cinnabar_block`, `polished_cinnabar(_stairs/_slab/_wall)`, `vermilion_bricks`, `vermilion_brick_(stairs/slab/wall)`, `red_silt_bricks`, `red_silt_brick_(stairs/slab/wall)`, `sulfur_block`, `charged_redstone_lamp_<t>`. Recipes: storage pairs (`cinnabar_block` <-> 9 `purified_cinnabar`, `sulfur_block` <-> 9 `sulfur`) in `recipe/crafting/redstone_decor/` (allowed by the datapack scan); `vermilion_bricks` = ` B `/`BVB`/` B ` with `minecraft:bricks` + `vermilion_powder` -> 4; `red_silt_bricks` = 2x2 `red_silt_brick`; stairs 6 -> 4, slab 3 -> 6, wall 6 -> 6 and stonecutting (slab 2) for both brick sets; polished cinnabar and its shapes are stonecut from `cinnabar_block` (and the shapes also from `polished_cinnabar`); lamps ` P `/`PLP`/` P ` with P = `create:andesite_alloy` / `#c:plates/<copper|brass|bronze|cast_iron|steel>`, L = `charged_redstone_lattice` -> 4. These are in `recipe/crafting/redstone/decor/`, which `gen_redstone_recipes.py` allows when nothing in it outputs redstone, a line item or a metal.

`cinnabar_block` (9 `purified_cinnabar`, and back: storage, no ge change), `polished_cinnabar` + `_stairs` / `_slab` / `_wall` (stonecutting from `cinnabar_block`), `vermilion_bricks` + `_stairs` / `_slab` / `_wall` (crafting 4 bricks + 1 `vermilion_powder` -> 4), `red_silt_bricks` + `_stairs` / `_slab` / `_wall` (4 `red_silt_brick`), `sulfur_block` (9 `sulfur` and back), and **Charged Redstone Lamps** `charged_redstone_lamp_<t>` for t in `andesite`, `copper`, `brass`, `bronze`, `cast_iron`, `steel` (a `RedstoneLampBlock`, light 15, frame of that material, crafted from 4 of its plate / alloy + 1 `charged_redstone_lattice` -> 4).

### Quartz tie-in (R14, after the Quartz update merges)
**R14 (built).** Two recipes, both generated:
- `crystal_growing/quartz/flawless_rose_quartz_from_lattice` (`tools/quartz/gen_quartz_recipes.py`): 1 `grown_rose_quartz` + 1 `charged_redstone_lattice` + 250 mB `#crystal_growth_solutions`, **heated** (not Ultra), 400 ticks -> 2 `flawless_rose_quartz`. The base Ultra route (1 grown + 500 mB -> 1) stays. `scan_datapack` in `gen_redstone_recipes.py` allows this one file to consume a line item: it must give no redstone, no line item and no metal.
- `filling/redstone/electron_tube` (`gen_redstone_recipes.py`): `#c:plates/iron` + 100 mB `refined_quicksilver` -> 1 `create:electron_tube` (a mercury-vapour tube, no Rose Quartz; 0.5 ge per tube against 8 redstone for a Rose Quartz).

## Stages

- **R0 foundation** (parallel): R0a Java (items, fluids, recipe types, holder, tags in code), R0b assets (`tools/redstone/gen_redstone_assets.py`: item textures and models), R0c recipes (`tools/redstone/gen_redstone_recipes.py` + the sifter generator entry + checks), R0d lang, tags, item tag, advancement root.
- **R1-R5** the machines (each with its JEI category, goggles, assets script, lang block); **R8** Red Alloy; **R9** gadgets (built); **R10** decor; **R13** advancements (parallel after R0).
- **R11** Compressed / Parallel / Routed tiers; **R12** Ponder (after R1-R5).
- **R14** Quartz tie-in; final integration (CLAUDE.md row, progression.md, version).

## Stabilizing Bath (R5)

Steel-tier, non-kinetic, needs no heat. Sibling of the Galvanizing Vat (`frontier/galvanizing/`), runs `RedstoneSynthesis.STABILIZING`.

- **Classes**: `StabilizingBaths` (hooks: `init` and `registerCapabilities` / `tabItems` in `CreateEvenMoreRecipes`, `StabilizingBathClient.init` in the client class, one line in `CreateEvenMoreRecipesJEI`), `StabilizingBathBlock` (right-click with a usable part dips it into the input slot; empty hand takes the output; comparator = output slot fill), `StabilizingBathBlockEntity`.
- **Tiering**: `StabilizingBathBlockEntity.Params(tankCapacity, batch, speed)`, `STEEL` = 2000 mB, 1, x1. R11 subclasses pass their own `Params` to the protected constructor (progress per tick = `speed`, parts per cycle = `batch`, fluid use and results scale with the count).
- **Tanks**: two input tanks (2000 mB each, accept only fluids some stabilizing recipe uses; a fluid goes into the tank already holding it, else an empty one) and one output tank (2000 mB, drain only). One handler for every side; `getTanks` = 3.
- **Items**: slot 0 input (recipe parts only), slot 1 output. Capability by side: top / sides insert only, below extract only, null side both. Belts through `DirectBeltInputBehaviour`.
- **Cycle**: idle, takes up to `batch` parts if both fluids are in the tanks (else state `MISSING_FLUID`, goggles name the first missing fluid), runs `time()` ticks / speed, then uses the fluids and makes the results only if the output slot and the output tank have room (else `STALLED` at full progress, nothing used). Today's recipe: 200 ticks, 100 mB Refined Quicksilver + 100 mB Coolant per lattice -> 100 mB Spent Quicksilver.
- **Goggles**: Idle / Missing fluid: X / Stabilizing n% / Stalled: output full, plus the three tanks.
- **Renderer** (`StabilizingBathClient.BathRenderer`, no Flywheel visual: not kinetic): the three fluids stacked in the cavity (Spent at the bottom, then the input tanks, each up to a third of the depth, smoothed) and the dipped part sinking in and out like the Galvanizing Vat.
- **Assets**: `tools/redstone/gen_stabilizing_bath.py` (steel tub on a steel-casing frame, frosted rim, silvery inside; all opaque so no cutout). Crafting `recipe/crafting/redstone/machines/stabilizing_bath.json` (2 `#c:plates/steel`, 2 `steel_casing`, `thermal_mechanism`, 2 `cauldron`, `fluid_pipe`: Thermal gate). Lang is one block at the end of `en_us.json`; `mineable/pickaxe` and `redstone_synthesis_items` entries.
- **Tested** with a temporary game test (deleted): fills Coolant and Refined Quicksilver into separate tanks, refuses Quicksilver, refuses draining inputs, inserts a Supercharged lattice and polls for a Stabilized lattice, 100 mB Spent Quicksilver in the output tank and 1800 mB left; and with no Coolant the lattice stays queued, nothing is used and the state is `MISSING_FLUID`.
### Stabilizing Bath tiers (R11e, built)

Ids: `compressed_stabilizing_bath`, `parallel_stabilizing_bath` (+ `parallel_stabilizing_bath_lane`), `routed_stabilizing_bath` (+ `routed_stabilizing_bath_lane`). No Compressed Parallel tier. Holder `BathTiers` (one-line hooks `init`, `registerCapabilities`, `tabItems` in `CreateEvenMoreRecipes`; the renderer is registered for `BathTiers.types()` in `StabilizingBathClient`; JEI catalysts in `StabilizingCategory`).

- **Compressed**: `Params(8000, 4, 2.0)`: 8000 mB tanks, 4 lattices per cycle (400 mB of each fluid), progress x2 (a cycle takes 5 s), slots hold a stack. The same block / BE classes under its own BE type. Dark-copper look.
- **Parallel / Routed**: `ParallelStabilizingBathBlock` (master in the middle, blockstate `axis`, places a `StabilizingBathLaneBlock` on both sides, break-together, no wrench rotation, like the Coil Winder rows) and `ParallelStabilizingBathBlockEntity` (`Params` `ROW` = 6000 mB tanks, batch 1, x1 per tub). **The three tubs share the master's three tanks**: a lane's `tanks[]` elements are bound to the master's `FluidTank` objects (`bindTanks()` before every use: tick, fluid capability, goggles), the lane saves no tanks (`ownsTanks()` false) and the renderer draws `tankHolder()`'s fluids and levels in every tub. Every tub has its own input slot, output slot and cycle, so three lattices run at once; they compete for the shared tanks (a tub waits on Missing Fluid). Red (Parallel) / magenta (Routed) look, `ParallelTier` casing frames.
- **Routed**: the master holds three `LaneRoutes` (wrench a tub to open its route screen, `RoutedMachines`). A package the lane's route accepts goes into the input slot (`canTakeInput`); `tickPackage()` then runs package cycles: each cycle dips up to `batch` parts of the next stack with a stabilizing recipe (same time and fluids as loose lattices, no speed bonus), `PackageProcessing.stroke` records progress on the package, which stays in the input slot (`pkgActive`, `dipping` is only a display copy and is not dropped) until everything is done; the repacked package goes to the output slot (waits while it is full, or while fluid / output-tank room is missing). Package path is not covered by a game test.
- **Base class hooks added**: `canTakeInput`, `ownsTanks`, `bindTanks`, `tankHolder`, `tickPackage`; `StabilizingBathBlock` takes its BE type as a supplier.
- **Crafting** (`recipe/crafting/redstone/machines/`): Compressed = the bath + 4 `steel_sheet_block` + Thermal Mechanism + 2 `steel_gear` + `#c:bolts/steel` (the Compressed Coil Winder pattern); Parallel = 3 baths + Parallel Mechanism + 2 `#c:plates/steel` + `steel_casing`; Routed = shapeless Parallel + Logistics Node + Logistics Mechanism.
- **Assets**: `tools/redstone/gen_stabilizing_bath.py` also writes the three tiers' textures (recoloured body / band / rim, the Compressed frame a dark-copper steel casing), models, blockstates (rows by `axis`, lanes by `axis` + `positive`), item models and loot tables (lanes have none and no item; listed in `tools/check_assets.py`). Tags: `mineable/pickaxe`, `create:non_movable` (the rows), the three items at the end of `redstone_synthesis_items`. Lang is one block after the bath's.
- **Tested** with a temporary game test (deleted): the Compressed bath turns 6 lattices into 4 + 2 using 400 mB then 200 mB of each fluid; a Parallel row with fluid piped into the east lane only stabilizes a lattice in all three tubs from the shared tanks.

## Amalgamator (R3, built)

Package `redstone/amalgamator/`: `Amalgamators` (holder: block, item, BE type through `WorkshopMachines.register`, stress 8 SU/RPM, Display Source, capabilities, tab), `AmalgamatorBlock` (a `WorkshopMachineBlock` with the shaft on the TOP, `hasShaftTowards(UP)`, comparator = `ItemHelper.calcRedstoneFromInventory(outputInv)`), `AmalgamatorBlockEntity` (extends `WorkshopMachineBlockEntity<AmalgamatingRecipe>`; constructor `(type, pos, state, MachineLayout, speedFactor)` so R11 tiers pass their own), client `client/AmalgamatorClient` (stirrer partial `block/amalgamator/stirrer` through `SpinningPartRenderer.register` / `.visual`, so Flywheel on and off both draw it). Hooks: one line each in `CreateEvenMoreRecipes` (init, commonSetup, registerCapabilities, tab) and `CreateEvenMoreRecipesClient`; JEI `compat/jei/AmalgamatingCategory` (one line in `CreateEvenMoreRecipesJEI`, catalyst the Amalgamator, title `createevenmorerecipes.recipe.amalgamating`).

Numbers: `LAYOUT = new MachineLayout(4, 4, 2000, 0, 0, 1, 0)` = 4 input slots, 4 output slots, one 2000 mB input tank (accepts only fluids some recipe takes), no output tank, one run per cycle. Progress per tick = |RPM| / 32 x Lubrication speed factor (`SPEED_FACTOR` 16/32 over the base's |RPM| / 16), so `processing_time` is ticks at 32 RPM: the one recipe (160 t) takes 160 ticks at 32 RPM, 320 at 16. A finished cycle stalls until the results fit; the recipe is re-selected only when an input changes (both the base's behaviour). Items: in from the four sides (input slots only), out from below (output slots only), nothing on top; fluid in from the sides and below, not the top. Goggles: Idle / Needs rotation (`createevenmorerecipes.amalgamator.status.no_power`) / Amalgamating n% / Stalled: output full, plus tank, speed, stress and the lubrication line. The base got a tiny hook `WorkshopMachineBlockEntity.statusText(State)` so a machine can reword a status.

Recipe (crafting, hand-written): `recipe/crafting/redstone/machines/amalgamator.json` (steel casing, steel plates, Whisk, Fluid Tanks, Thermal Mechanism). Assets: `python3 tools/redstone/gen_amalgamator.py` writes `textures/block/amalgamator/{window,silver}.png` (the body reuses `steel_casing`), `models/block/amalgamator/{block,stirrer,item}.json` (body is cutout), blockstate, item model and loot table; a rerun leaves `git status` clean. Lang: one block at the end of `en_us.json`. Tags: `mineable/pickaxe`, last entry of `redstone_synthesis_items`.

Testing: a temporary game test (deleted again, passed): 1000 mB Refined Quicksilver through the side fluid handler (water refused), 2 Glowstone Dust + 1 Sulfur through the side item handler (dirt refused), a Creative Motor above facing down; 5 Signal Amalgam appear in the below handler, the tank is empty, the top has no handlers. Not looked at in a client: the vat and stirrer models and the window texture.

## Ponder (R12b, built; not checked by eye)

Group class `redstone/ponder/scenes/SteelScenes` (helpers in `SteelSceneKit`, no text), structures from `tools/ponder/redstone_steel.py` (`ponder/redstone/{amalgamator,charge_infuser,stabilizing_bath}.nbt`), tagged `REDSTONE_SYNTHESIS`. Each scene is registered on the base, `compressed_`, `parallel_` and `routed_` ids of its machine.

- `redstone/amalgamator` "Mixing Signal Amalgam": shaft from above (8 SU/RPM), Refined Quicksilver piped in (1,000 mB), 2 Glowstone Dust + Sulfur by funnel, 160 ticks at 32 RPM (320 at 16), 5 Signal Amalgam out below by chute, oil speeds (x1.25 / x1.5 / x2).
- `redstone/charge_infuser` "Charging Lattices": shaft through the side (32 SU/RPM), Too slow below 128 RPM (shown at 32), 200 ticks at 128 RPM and 100 at 256, comparator + lamp for progress, Charged Lattice out, then the Storm Collector (400 charge) for the Supercharged Lattice.
- `redstone/stabilizing_bath` "Sealing the Charge": Refined Quicksilver and Coolant piped in, Supercharged Lattice dipped (waits with Coolant missing), 200 ticks, 100 mB of each, Stabilized Lattice and 100 mB Spent Quicksilver out, back to a heated Mercury Still (1,000 -> 900 mB).
## Ponder (R12)

### R12a (built, scenes not checked in a client): `redstone/ponder/scenes/HeatScenes` + package-private `HeatSceneKit`
Structures from `tools/ponder/redstone_heat.py` (`ponder/redstone/<name>.nbt`); text inline in `HeatScenes` (read by `tools/gen_ponder_lang.py`). Every scene is tagged `REDSTONE_SYNTHESIS` and registered on all four tier ids of its machine (ids of tiers that do not exist yet are harmless). `HeatSceneKit` scripts the machines (Ponder runs no server logic): Retort slots / tank / temperature / progress through public fields and `clientData`, Still tanks and flags the same way, the Hot Blast Stove like the Foundry kit.
- `redstone/cinnabar_retort` "Roasting Cinnabar" (retort, tiers, Purified Cinnabar): 5 Purified Cinnabar + Coke; 600 C with no air (too cold, 800 needed); Pyrometer on top (Warm band); a Bellows brings 950 C (Hot); a Hot Blast Stove 1150 C and x1.5 (133 ticks instead of 200); 1000 mB Quicksilver in the 4000 mB tank + Sulfur in the output slots; a wall Lever (redstone signal) stops it lighting a new Coke.
- `redstone/mercury_still` "Refining Quicksilver" (still, tiers, Refined Quicksilver): the Still on a Blaze Burner, piped Quicksilver in (2000 mB tanks), 200 ticks to 1000 mB Refined, Seething x1.5, Spent Quicksilver -> 900 mB Refined in 300 ticks.
- `redstone/heat_tiers` "Retort and Still Tiers" (all eight tier ids): base blocks in the structure, text only: Compressed x2 and 4 runs, Parallel three in a row sharing the master's temperature / burner. Re-check the text against R11 when it lands.
### Amalgamator tiers (R11c, built)

Holder `redstone/amalgamator/AmalgamatorTiers` (one-line hooks beside the `Amalgamators` ones in `CreateEvenMoreRecipes` init / commonSetup / registerCapabilities / tab, and `client/AmalgamatorTiersClient` in the client constructor). It copies the Coil Winder tiers (`hardware/coil/`). No Compressed Parallel tier.

- **Compressed Amalgamator** (`compressed_amalgamator`): same `AmalgamatorBlock` / `AmalgamatorBlockEntity` (block and BE got a `compressed` constructor variant; the `(type, pos, state, layout, speedFactor)` one stays). `COMPRESSED_LAYOUT = LAYOUT.compressed().withInputTank(8000)`: 4 input slots, 8 output slots, an 8000 mB tank, 16 runs per cycle. Speed factor = the Amalgamator's x2 (`CompressedMachine.SPEED_MULTIPLIER`), stress 8 x 8 = 64 SU per RPM. Dark steel casing look.
- **Parallel Amalgamator** (`parallel_amalgamator` + `parallel_amalgamator_lane`, lane has no item and no loot) and **Routed Amalgamator** (`routed_amalgamator` + `routed_amalgamator_lane`): a row of three whole Amalgamators across the `axis` property. `ParallelAmalgamatorBlock` is the master (shaft on top; places the lanes in `onPlace`), `AmalgamatorLaneBlock` the lane (turns at its master's speed, breaks together, wrench opens its route on the Routed tier), `ParallelAmalgamatorBlockEntity` serves master and lanes (master holds the three `LaneRoute`s; lanes take the master's speed and a lane's Flywheel visual is queued for update when it changes). Each lane has its own inventory and tank (the plain Amalgamator layout) and its own stirrer partial (renderer and visual registered for the lane types too). Stress 8 x 3 = 24 SU per RPM (Parallel), x1.5 = 36 (Routed). Parallel look red (`parallel_kinetics` casing), Routed magenta.
- **Routed package job**: a package the lane's route accepts (route allows it, not already done by this machine, and at least one recipe's items fit its contents) is inserted into an input slot. The job pools the box's contents and runs amalgamating recipes on the pool, the fluid from the lane's own tank, at most 64 runs; time is the sum of the runs' times (no speed gain). Leftovers, results and crafting remainders are repacked (`PackageProcessing.pack`, addressed by the route's output, marked done). It waits while the tank is short and stalls while the output buffer is full. A package whose items fit no recipe is not accepted.
- Capabilities for all five types are the Amalgamator's (items in from the sides and out below, fluids in from the sides). Hooks kept: `statusText(State)`, `requiredRpm()`.
- Recipes (hand-written, `recipe/crafting/redstone/machines/`): Compressed = Amalgamator + 4 Steel Sheet Blocks + Thermal Mechanism + 2 Steel Gears + Steel Bolt (the Compressed Coil Winder's shape); Parallel = 3 Amalgamators + Parallel Mechanism + 2 Steel Plates + Steel Casing; Routed = shapeless Parallel + Logistics Node + Logistics Mechanism. All contain a Thermal Mechanism or an already gated input.
- Assets: `python3 tools/redstone/gen_amalgamator_tiers.py` (run after `gen_amalgamator.py`) writes `textures/block/<id>/casing.png`, models (`block`, `stirrer`, `item`), blockstates (also both lanes), item models and loot tables of the three; a rerun leaves `git status` clean. The lanes are exempt from the item model / loot check in `tools/check_assets.py`. Tags: `mineable/pickaxe` (all five), `create:non_movable` (the four row blocks), the three items at the end of `redstone_synthesis_items`. JEI: the three are catalysts of `AmalgamatingCategory`.
- Testing: a temporary game test (deleted again, passed): the Compressed one finishes 8 runs (40 Signal Amalgam) in one cycle from an 8000 mB tank; a Parallel row places two lanes and a lane makes 5 Signal Amalgam with only the master powered; a Routed lane turns a package of 2 Glowstone Dust + 1 Sulfur (tank 2000 mB) into a package of 5 Signal Amalgam addressed by the route's output.
