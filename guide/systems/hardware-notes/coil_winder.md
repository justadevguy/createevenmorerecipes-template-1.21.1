# Coil Winder + Compressed Coil Winder (Hardware, stage A)

Package `hardware/coil/` (holder `CoilWinders`, client `hardware/coil/client/CoilWinderClient`). JEI `compat/jei/CoilingCategory` (hooked in `HardwareJEI`). Assets by `tools/hardware/gen_coil_winder.py` (models, textures; a rerun leaves `git status` clean).

## Classes
- `CoilWinders`: recipe type `COILING` (`createevenmorerecipes:coiling`, `WorkshopRecipeType`), the two machines, constants `STRESS_IMPACT = 8` (Compressed x8 via `WorkshopMachines.stress`), `INPUT_SLOTS = 4`, `OUTPUT_SLOTS = 6`, `LAYOUT = MachineLayout.items(4, 6)`, `COMPRESSED_LAYOUT = LAYOUT.compressed()`. Display Source: generic `Workshop.MACHINE_DISPLAY_SOURCE` (the Fabrication source is Hob/Coolant-specific). Arm points `coil_winder`, `compressed_coil_winder`.
- `CoilWinderBlock(props, compressed, Supplier<BlockEntityType>)` and `CoilWinderBlockEntity(type, pos, state, compressed[, layout])`: neither hard-codes its block or type, so Parallel / Routed winders reuse them (pass their own type supplier, and a layout).
- `CoilingRecipe`: hobbing's JSON (`processing_time` at 16 RPM, up to 128 counted ingredients, up to 4 results, no fluids, no filter). Recipe JSON is written by the Fabrication generator into `recipe/coiling/`.

## Behaviour
Shaft from below, 8 SU per RPM, no tank, no Hob, no filter. Compressed: 2x speed, 64 SU per RPM, 16 runs per cycle. Production Ports work through the base.

## Crafting (Thermal gated)
`recipe/crafting/hardware/coil_winder.json` and `compressed_coil_winder.json`. The Trip Hammer pattern has only ONE free slot (bottom right), so the Compressed recipe holds ONE Steel Bolts (`c:bolts/steel`), not two.

## Visuals
Frame (footing ring, casing body, posts, back wall with feed eye) is the block model; the spool (shaft, two flanges, wire windings) is the partial `block/<id>/spool` spun by `SpinningPartRenderer` (renderer + Flywheel visual). Casing is the Bronze Sheet Block recoloured (dark copper for Compressed). Not checked in game.

## Lang
`block.createevenmorerecipes.{coil_winder,compressed_coil_winder}` (+ `.tooltip.*`), `createevenmorerecipes.recipe.coiling`, `createevenmorerecipes.coil_winder.jei_time`, `createevenmorerecipes.info.hardware.coil_winder` (copies 8 SU, 4/6 slots, 64 SU, 16 runs: update with the code), advancement keys `hardware.coil_winder` ("Wound Up") and `hardware.compressed_coil_winder` ("Tightly Wound").

## Testing
A temporary game test (creative motor below, copper ingots in, 2 -> 9 copper wire at 80 ticks) passed for both tiers; removed. Not checked in game: models, spool turning, JEI page.

## Parallel + Routed Coil Winder (Wave 2)
Blocks `parallel_coil_winder` / `routed_coil_winder` (item, creative tab, red / magenta casing) plus lane blocks `parallel_coil_winder_lane` / `routed_coil_winder_lane` (no item, no loot; in `NO_ITEM` / `NO_LOOT` of `check_assets.py`).
- **Design**: the Workshop base is an inventory machine with no belts, so the row is three whole machines. `ParallelCoilWinderBlock` (master, `axis` = row axis, set perpendicular to the placer's look direction) places a `CoilLaneBlock` (`axis`, `positive`) on each side in `onPlace`; the lane takes no shaft (`hasShaftTowards` false). All three blocks use `ParallelCoilWinderBlockEntity` (a `CoilWinderBlockEntity`; one BE type per block, so the lane types are `CoilWinders.PARALLEL_LANE` / `ROUTED_LANE`). A lane's `getSpeed()` / `getTheoreticalSpeed()` return its master's, and its client tick queues a Flywheel visual update when that changes. Each lane has the full Coil Winder inventory (4 in / 6 out), capabilities, goggles, Production Port and arm point; the master's block is the Display Source / stress holder. `ParallelRow` is NOT implemented (it is belt/basin oriented and hard-codes the shared part block).
- **Break-together / safety**: breaking any lane (player) breaks the master, master removal removes the lanes, a lane vanishes if its master goes (`updateShape`); wrench rotation disabled, sneak-wrench on a lane passes; `create:non_movable` + `pushReaction(BLOCK)`. Placement needs both neighbours replaceable. A Parallel row's contents drop per lane (`destroy`).
- **Numbers**: same speed as the Coil Winder; stress 8 x 3 = 24 SU per RPM (Routed x1.5 = 36), registered only on the master.
- **Routed**: routes (`LaneRoutes`, 3) live on the master; a lane's wrench click opens `RoutedMachines.wrench(master, laneIndex)`. A package the lane's route accepts can be inserted (`canInsert`). While one sits in an input slot the lane runs a synthetic job (`ParallelCoilWinderBlockEntity.job()`, prepended in `recipes()`): `PackageProcessing.stroke(..., whole = true)` winds every stack a coiling recipe can use (all of its runs; recipes whose every ingredient entry matches that one stack), results go back in the box, the repacked package(s) land in the output buffer. Job time = the sum of the runs' times, so there is no speed gain, only automation by address. Normal stall rule applies. Not Compressed (no tier above Routed).
- **Crafting**: `recipe/crafting/hardware/parallel_coil_winder.json` (3 Coil Winders + Parallel Mechanism + 2 Steel Plates + Andesite Casing, the Trip Hammer pattern) and `routed_coil_winder.json` (shapeless: Parallel Coil Winder + Logistics Node + Logistics Mechanism).
- **Lane upgrades and stress**: Machine Upgrades can be fitted on any of the three lanes. Only the master is on the network, so its `calculateStressApplied()` is (registered impact / 3) x (sum of the three lanes' upgrade stress factors) x Create's speed term; a lane's `onUpgradesChanged()` makes its master push the new value (`updateStressFor`), and a lane that loads with upgrades tells the master in `initialize()`. A lane with no master does nothing. Base (non-parallel) machines are unchanged. Tested: row 384 SU at 16 RPM; Steel Gearset on a side lane 416 (x1.0833 = (3+0.25)/3), removed 384, Bronze Bearing Kit on a side lane 364.8 (x0.95).
- **Assets**: `tools/hardware/gen_coil_winder.py` also writes the two tiers' models/textures (casing = copy of `parallel_kinetics` / `routed_parallel_kinetics` `andesite_casing`); the lane blockstates reuse the tier's `block` model. Lang block follows the Coil Winder's; advancements "Three-Ply" and "Special Delivery Spools" (`hardware/parallel_coil_winder`, `hardware/routed_coil_winder`).
- **Testing**: temporary game tests passed (three lanes each wound 2 copper ingots into wire at the master's speed; a player breaking a lane removed the row; a Routed lane wound a 3-ingot package into 24 wire and repacked it to the route's output address); removed. Not checked in game: models, spools, route screen on a lane, JEI.
