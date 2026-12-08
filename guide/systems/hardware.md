# Hardware update (v1.0.32)

Gives the small parts (nails, rivets, bolts, rods, wire, springs, gears, bushings, bearings, offcuts) real uses: 8 new parts, the Coil Winder tiers, Machine Upgrades, Nail Guns, repairs, part storage blocks, "Used in" tooltips, hardware recipe alternatives, mechanism routes and required parts in this mod's own recipes. Package `hardware/` (holder `Hardware`, client `hardware/client/HardwareClient`, JEI `compat/jei/HardwareJEI` + `CoilingCategory`, Ponder `hardware/ponder/`). Keep this file up to date when changing the system. Status: built and merged; **not checked in game** (see the last section).

## Design rules

- **Two kinds of part recipes.** Create and vanilla blocks get OPTIONAL "hardware" alternatives (originals kept) at 1.35x to 1.5x the normal crafting yield. This mod's own blocks REQUIRE parts (their recipe is replaced in place): see "Required parts".
- **Machines stay better than hand recipes.** Hardware recipes are never a Fabrication **baseline** (the baseline stays the plain crafting recipe), but they ARE routes for the cheapest-cost checks (loop checker, salvage). 2.5x stays the hard cap on any part.
- **No infinite metal.** Every route that makes or consumes a part goes through `tools/fabrication/part_costs.py`, the Fabrication loop checker and `gen_salvage_recipes.py`. No upgrade, tool or recipe adds output to a machine that makes metal. Unpacking a storage block gives back exactly the 9 parts packed. The Nail Gun refund is a net loss.
- **Trip Hammer recipes** for the new parts live in `recipe/hammering/parts_hardware/` (the id sorts after `parts/` and before `vanilla/`, so an ingot on a depot still defaults to a rod). Copper and Gold Wire are in `recipe/hammering/wire/` instead, which sorts after `vanilla/`, because copper and gold sheets already default to the copper door / light pressure plate there. No hammering recipe takes another hammering recipe's output.
- **Thermal gate.** The Coil Winder (Thermal Mechanism) and its tiers (Compressed: Thermal Mechanism; Parallel / Routed: gated Coil Winder inputs) are gated, and every Bronze/Steel fluid block recipe keeps its Thermal Mechanism. See `thermal.md`.
- **Ore line.** Nuggets and parts never make an ore-line item: the hardware Precision Mechanism route drops Create's Crushed Raw Gold failure return (see "Mechanism routes").

## Ids

| Thing | Ids |
|---|---|
| New parts (`Hardware`, simple items) | `copper_wire`, `gold_wire`, `red_alloy_wire` (Redstone R8, registered in `redstone/hardware/RedAlloy`; Trip Hammer 1 `c:plates/red_alloy` -> 4, Coil Winder 1 `c:ingots/red_alloy` -> 8; priced as copper in `part_costs.py`; alternatives for Redstone Link, Logistics Node / Filter in the `Signal blocks (Red Alloy Wire)` group), `iron_spring`, `steel_spring`, `bronze_bushing`, `steel_ball_bearing`, `steel_bolts`, `brass_gear` |
| Part tags | `c:wires/{copper,gold,steel}` (+ `c:wires`), `c:springs/{iron,steel}` (+ `c:springs`), `c:bolts/steel` (+ `c:bolts`), `c:gears/brass` (added to `c:gears`) |
| Mod tags | `createevenmorerecipes:hardware_parts` (24 entries: every small part, old and new, plus the four Offcuts; drives the "Used in" tooltip and the advancement root), `createevenmorerecipes:fasteners` (`iron_nails`, `bronze_rivets`, `steel_bolts`), `createevenmorerecipes:machine_upgrades` (the seven upgrades) |
| Coil Winder (`hardware/coil/`, `CoilWinders`) | blocks `coil_winder`, `compressed_coil_winder`, `parallel_coil_winder`, `routed_coil_winder`, lane blocks `parallel_coil_winder_lane`, `routed_coil_winder_lane` (no item, no loot); recipe type `createevenmorerecipes:coiling` (dir `recipe/coiling/`, written by the Fabrication generator) |
| Machine Upgrades (`hardware/upgrade/`, `MachineUpgrades`) | items `bronze_bearing_kit`, `steel_bearing_kit`, `steel_gearset`, `hardened_gearset`, `spring_loader`, `advanced_spring_loader`, `flywheel_upgrade` (stack 16) |
| Nail Guns (`hardware/nailgun/`, `NailGuns`) | items `nail_gun`, `rivet_gun`, `bolt_driver`; data component `fastener_credit` |
| Storage blocks (`hardware/storage/`, `HardwareStorage`) | `iron_nail_keg`, `bronze_rivet_keg`, `steel_bolt_keg`, `copper_wire_spool`, `gold_wire_spool`, `steel_wire_spool`, `iron_rod_bundle`, `bronze_rod_bundle`, `steel_rod_bundle`, `blazesteel_rod_bundle`, `iron_gear_crate`, `bronze_gear_crate`, `steel_gear_crate`, `hardened_steel_gear_crate`, `brass_gear_crate`, `iron_spring_crate`, `steel_spring_crate` |
| Repairs | `hardware/HardwareRepairs`; `fabrication/stamping/DieItem`, `fabrication/hobber/HobItem`, `workshop/sifter/MeshItem` |
| Tooltips | `hardware/client/PartUsageTooltips`; lang `createevenmorerecipes.hardware.used_in`, `.used_in.more` |
| Advancements (`advancement/hardware/`) | `root` (obtain any `#createevenmorerecipes:hardware_parts`, "Nuts and Bolts"), `coil_winder` ("Wound Up", place), `compressed_coil_winder` ("Tightly Wound"), `parallel_coil_winder` ("Three-Ply"), `routed_coil_winder` ("Special Delivery Spools") (a chain under `coil_winder`), `machine_upgrade` ("Aftermarket Parts", impossible, awarded in code), `nail_gun` ("Nailed It", obtain), `bolt_driver` ("Bolted Down", goal, child of `nail_gun`) |
| Generators | see "Generator run order" |

## Build stages (history)

0. Foundation: parts, tags, Trip Hammer recipes, textures, cost model, holder stubs, `hardware/root`, version 1.0.32.
1. Wave 1, in parallel worktrees: A Coil Winder + Compressed; B Fabrication tables (+ `coiling` machine table); C hardware recipe generator + required replacements + mechanism routes + offcut parts; D repairs; E Machine Upgrades; F Nail Guns; G storage blocks; H "Used in" tooltips.
2. Wave 2: Parallel + Routed Coil Winder, Ponder, advancement tree, JEI info, generator run order, this guide. A follow-up fixed lane upgrades (stress) and the Precision route (no Crushed Raw Gold).

## New parts

| Part | Trip Hammer (strikes = `processing_time`) | Better routes |
|---|---|---|
| Copper Wire | 1 `c:plates/copper` -> 4, 3 strikes (`hammering/wire/`) | Coil Winder 1 copper ingot -> 8 (2.00x) |
| Gold Wire | 1 `c:plates/gold` -> 4, 3 strikes (`hammering/wire/`) | Coil Winder 1 gold ingot -> 8 (2.00x) |
| Iron Spring | 1 `c:ingots/iron` -> 2, 3 strikes | Coil Winder 2 Iron Rods -> 4 (2.00x) |
| Steel Spring | 1 `c:ingots/steel` -> 2, 4 strikes | Coil Winder 2 Steel Wire -> 2 (2.00x) |
| Bronze Bushing | 1 `c:plates/bronze` -> 2, 2 strikes | Die Caster 20 mB molten bronze -> 1 (2.25x) |
| Steel Ball Bearing | 1 `c:plates/steel` -> 2, 4 strikes | Die Caster 20 mB molten steel -> 1 (2.25x) |
| Steel Bolts | 1 `c:ingots/steel` -> 6, 3 strikes | Extruder 1 steel ingot -> 12 (2.0x plain, 2.25x lubricated) |
| Brass Gear | 2 `c:plates/brass` -> 1, 3 strikes | Gear Hobber 8 brass plates -> 9 (2.25x) |

None of the eight has a crafting recipe, so its Trip Hammer recipe is its baseline in the cost model. Bronze Bushings and Steel Ball Bearings are the Trip Hammer's (or the Die Caster's) alone.

Early recipes (hand-written): `recipe/cutting/iron_nails.json`, Mechanical Saw 1 `c:plates/iron` -> 12 Iron Nails (100 ticks; same metal as the Trip Hammer's 3 nuggets -> 4, and not a crafting recipe on purpose, so Create's Mixer cannot auto-craft nails from nuggets); `recipe/crafting/hardware/early/iron_gear`, shaped 2 `c:plates/iron` in a column -> 1 Iron Gear. The early game needs neither the Trip Hammer (Bronze) nor a crafting-table nail recipe. Both are in `CRAFT` in `tools/fabrication/part_costs.py` (nails as kind `cutting`). Same cost, so the Part Yields baseline of Iron Nails in `fabrication/yields.json` is the Trip Hammer recipe (the tie goes to hammering); the Iron Gear's is the crafting recipe.

## Fabrication tables

Generator `tools/fabrication/gen_fabrication_recipes.py` (new `COILING` table; `coiling` in `FAB_DIRS`, `MACHINE_IDS`, `MACHINES`). Details in `fabrication.md` "Hardware additions". Wire and springs belong to the Coil Winder only, bolts to the Extruder, gears to the Hobber, bushings and bearings to the Die Caster. Springs take the Extruder's rods / wire as inputs (priced raw, no chain bonus in the ratio). Die Caster parts are one per run (10 mB per unit; 2.25 is the closest under 2.5 for n=1). Recipe counts now: stamping 27, extruding 18, hobbing 17, die_casting 22, coiling 4. No salvage output changed.

## Coil Winder tiers

Package `hardware/coil/` (holder `CoilWinders`, client `coil/client/CoilWinderClient`). JEI `CoilingCategory` (hooked in `HardwareJEI`). Assets by `tools/hardware/gen_coil_winder.py` (a rerun leaves `git status` clean).

- **Classes.** `CoilWinders`: recipe type `COILING` (`WorkshopRecipeType`), the machines, `STRESS_IMPACT = 8`, `INPUT_SLOTS = 4`, `OUTPUT_SLOTS = 6`, `LAYOUT = MachineLayout.items(4, 6)`, `COMPRESSED_LAYOUT = LAYOUT.compressed()` (12 outputs, 16 runs). Display Source: generic `Workshop.MACHINE_DISPLAY_SOURCE`. Arm points per block id. `CoilWinderBlock(props, compressed, typeSupplier)` and `CoilWinderBlockEntity(type, pos, state, compressed[, layout])` hard-code neither block nor type, so the row tiers reuse them. `CoilingRecipe` = hobbing's JSON (`processing_time` at 16 RPM, repeated ingredient entries are counts, up to 128 counted ingredients, up to 4 results, no fluids, no filter).
- **Behaviour.** Shaft from below, 8 SU per RPM, no tank, no Hob, no filter. Compressed: 2x speed, 64 SU per RPM (8x), 16 runs per cycle. Production Ports work through the Workshop base. Sound `CHAIN_PLACE` per cycle, wax-off glint particles while running.
- **Recipes (4, `recipe/coiling/`, owned by the Fabrication generator):** Copper Wire (1 `c:ingots/copper` -> 8, 80 ticks), Gold Wire (1 `c:ingots/gold` -> 8, 80), Iron Spring (2 Iron Rods -> 4, 100), Steel Spring (2 Steel Wire -> 2, 100).
- **Crafting** (`recipe/crafting/hardware/`, hand-written; Thermal gated): `coil_winder` shaped `GMG`/`PCP`/`BSB` (Bronze Gear x2, Thermal Mechanism, Bronze Plate x2, Copper Casing, Bronze Bushing x2, Bronze Sheet Block). `compressed_coil_winder` shaped `MSG`/`SXS`/`GSB` (Thermal Mechanism, 4 Steel Sheet Blocks, Coil Winder, 2 Steel Gears, ONE `c:bolts/steel`: the Trip Hammer pattern leaves only one free slot, so there is one bolt, not two). `parallel_coil_winder` shaped `HHH`/`SMS`/` C ` (3 Coil Winders, Parallel Mechanism, 2 Steel Plates, Andesite Casing; the gate comes through the Coil Winders). `routed_coil_winder` shapeless Parallel Coil Winder + Logistics Node + Logistics Mechanism (gate inherited).
- **Visuals.** Frame (footing ring, casing body, posts, back wall with feed eye) is the block model; the spool (shaft, two flanges, wire windings) is the partial `block/<id>/spool`, spun by `SpinningPartRenderer` (renderer + Flywheel visual). Casing is the Bronze Sheet Block recoloured (dark copper for Compressed); the Parallel / Routed casings are copies of `parallel_kinetics` / `routed_parallel_kinetics` `andesite_casing`. The lane blockstates reuse the tier's `block` model.
- **Parallel + Routed (a row of three whole machines).** The Workshop base is an inventory machine with no belts, so the row is three machines. `ParallelCoilWinderBlock` (master, `axis` = row axis, perpendicular to the placer's look direction) places a `CoilLaneBlock` (`axis`, `positive`) on each side in `onPlace`; a lane takes no shaft (`hasShaftTowards` false). All three blocks use `ParallelCoilWinderBlockEntity` (a `CoilWinderBlockEntity`; one BE type per block, so the lane types are `CoilWinders.PARALLEL_LANE` / `ROUTED_LANE`). A lane's `getSpeed()` / `getTheoreticalSpeed()` return its master's, and its client tick queues a Flywheel visual update when that changes. Each lane has the full inventory (4 in / 6 out), capabilities, goggles, Production Port and arm point; the master is the Display Source and stress holder. `ParallelRow` is NOT used (belt / basin oriented, hard-codes the shared part block). Lane blocks are in `NO_ITEM` / `NO_LOOT` of `tools/check_assets.py`.
- **Break-together / safety.** Breaking any lane (player) breaks the master, master removal removes the lanes, a lane vanishes if its master goes (`updateShape`); wrench rotation disabled, sneak-wrench on a lane passes; `create:non_movable` + `pushReaction(BLOCK)`. Placement needs both neighbours replaceable. A row's contents drop per lane (`destroy`).
- **Numbers.** Same speed as the Coil Winder. Stress registered on the master only: Parallel 8 x 3 (`ParallelCoilWinderBlock.STRESS_MULTIPLIER`) = 24 SU per RPM, Routed x1.5 = 36. Lane upgrades: Machine Upgrades may be fitted on any of the three lanes; the master's `calculateStressApplied()` is (registered impact / 3) x (sum of the three lanes' upgrade stress factors) x Create's speed term; a lane's `onUpgradesChanged()` makes its master push the new value (`updateStressFor`), and a lane that loads with upgrades tells the master in `initialize()`. A lane with no master does nothing. Tested: row 384 SU at 16 RPM; Steel Gearset on a side lane 416 (x1.0833 = (3 + 0.25) / 3), removed 384, Bronze Bearing Kit on a side lane 364.8 (x0.95). No Compressed Parallel tier.
- **Routed.** Routes (`LaneRoutes`, 3) live on the master; a lane's wrench click opens `RoutedMachines.wrench(master, laneIndex)`. A package the lane's route accepts can be inserted (`canInsert`). While one sits in an input slot the lane runs a synthetic job (`ParallelCoilWinderBlockEntity.job()`, prepended in `recipes()`): `PackageProcessing.stroke(..., whole = true)` winds every stack a coiling recipe can use (all of its runs; recipes whose every ingredient entry matches that one stack), results go back in the box, the repacked package(s) land in the output buffer. Job time = the sum of the runs' times, so there is no speed gain, only automation by address. Normal stall rule applies.
- **Lang.** `block.createevenmorerecipes.<id>` (+ `.tooltip.*`) for the four tiers, `createevenmorerecipes.recipe.coiling`, `createevenmorerecipes.coil_winder.jei_time`, `createevenmorerecipes.info.hardware.coil_winder` (copies 8 / 24 / 36 / 64 SU, 4 / 6 slots, 16 runs: update with the code).

## Machine Upgrades

Package `hardware/upgrade/`: `MachineUpgrades` (holder, seven items, the right-click event), `MachineUpgradeItem` (kind + numbers), `MachineUpgradeState` (per-machine list, factors, Loader, NBT, goggles). Generator `tools/hardware/gen_upgrade_textures.py`.

| item | kind | effect | recipe (`crafting/hardware/`) |
|---|---|---|---|
| `bronze_bearing_kit` | BEARING | stress x0.85 | 4 Bronze Bushings + Bronze Plate + Andesite Casing |
| `steel_bearing_kit` | BEARING | stress x0.70 | Bronze Bearing Kit + 4 Steel Ball Bearings + Steel Plate |
| `steel_gearset` | GEARSET | speed x1.5, stress x1.25 | `PGP`/` B `/`PGP`: 2 `c:gears/steel`, 4 `c:plates/steel`, Steel Ball Bearing |
| `hardened_gearset` | GEARSET | speed x2.0, stress x1.25 | Steel Gearset + 4 `c:gears/hardened_steel` |
| `spring_loader` | LOADER | every 8 ticks pushes up to 16 items from the output slots into the handler on the stored face | 4 `c:springs/iron` + Chute + Andesite Casing |
| `advanced_spring_loader` | LOADER | pushes up to 64 and pulls up to 16 per 8 ticks from the handler on the opposite face into the inputs | Spring Loader + 2 `c:springs/steel` + Brass Gear + Brass Casing |
| `flywheel_upgrade` | FLYWHEEL | when the shaft stops (speed 0) the machine keeps working at its last speed for 100 ticks (5 s); the momentum refills after 200 ticks (10 s) of continuous running | `PBP`/` F `/`PBP`: 4 `c:plates/cast_iron`, 2 Bronze Bushings (no bronze bushing tag exists: the item), `create:flywheel` |

(Numbers are copied by hand into lang `item.*.tooltip.*`, `info.hardware.upgrade.{bearing,gearset,loader}` and the Ponder text.)

- **Hooks in `WorkshopMachineBlockEntity`:** `public final MachineUpgradeState upgrades`; `tick` (`upgrades.serverTick()`, progress step `* upgrades.speedFactor()` on top of `speedMultiplier()`), `write`/`read` (NBT list `Upgrades`, also in client packets), `destroy` (drops), goggles (one line per upgrade), `calculateStressApplied()` override (`super * stressFactor`) and `onUpgradesChanged()` (calls `getOrCreateNetwork().updateStressFor(this, calculateStressApplied())` like Create's `GeneratingKineticBlockEntity`; `lastStressApplied` is set so saves and goggles agree).
- **Flywheel (Foundry F9a).** State in `MachineUpgradeState` (`flywheelCharge` 0..100 ticks of momentum, `flywheelRun` ticks of continuous running, `flywheelSpeed` last absolute RPM at or above the machine's minimum; NBT `FlywheelCharge` / `FlywheelRun` / `FlywheelSpeed` next to `Upgrades`, also in client packets). `flywheelTick(speed, minRpm)` runs every server tick in `WorkshopMachineBlockEntity.tick` right after `upgrades.serverTick()`: at or above the minimum it stores the speed and counts running ticks (200 in a row refill the momentum to 100); at speed exactly 0 with momentum left and a stored speed it spends 1 tick of momentum; any other speed resets the run counter. The machine reads `workingSpeed()` (the shaft's speed, or `upgrades.coastSpeed()` while the shaft is at 0) for progress and for `state()` (so the goggles show Running, not No power, while coasting). It is a progress-only effective speed: no stress, no rotation, no extra output, and the stress / speed factors are untouched (it is `speedFactor` 1, `stressFactor` 1). Fitting fills the momentum. Every subclass that overrides `tick` calls `super.tick()`, so all of them get the hook; the ones that read the speed themselves use `workingSpeed()` too: the Honey Extractor (reach and the harvest gate), the Composter Drum's generic composting (progress and state), and the Extruder's and Sand Caster's `heatDemand()` (so a Lava Heater keeps burning while the machine coasts). Machines that are not `WorkshopMachineBlockEntity` subclasses (Trip Hammer, Stamping Press, Fisher, Item Vacuum, Bellows) are unaffected. Goggles: `Flywheel: n% momentum` (`createevenmorerecipes.upgrade.goggles.flywheel`). Texture: a graphite disc with a bronze hub (`gen_upgrade_textures.py`).
- **Fitting** is a `PlayerInteractEvent.RightClickBlock` listener at HIGH priority (registered in `MachineUpgrades.register`), so it beats every machine's own `useItemOn` (Hobber Hob, Sifter mesh, fluid containers) for upgrade items only. Not while sneaking. Works on every `WorkshopMachineBlockEntity` subclass (all Workshop-base machines, incl. Fabrication machines and Coil Winders). The clicked face is the Loader's face. Refusals (full / duplicate kind) show an action-bar message. A normal machine holds 1 upgrade, a Compressed one 2 of different kinds (BEARING / GEARSET / LOADER / FLYWHEEL).
- **Removal is sneak + right-click with an EMPTY main hand** (not a wrench): it takes the last upgrade back first, before the Sifter's mesh / Hobber's Hob sneak-click (which come through once none is fitted).
- **Loader.** Server only, every 8 ticks (offset by the position hash), `BlockCapabilityCache`s on the two neighbours. The pull goes through the machine's own `itemHandler().insertItem`, so `canInsert` (the machine's own input rules) applies. Nothing ever adds items.
- Advancement `hardware/machine_upgrade` (impossible; `FanAdvancements.awardNear` on a successful fit). JEI info pages in `HardwareJEI.registerRecipes`.
- **Testing.** A temporary game test (deleted) on a Seed Oil Press with a Creative Motor: stress 4 -> 3.4 with the Bronze Kit and the network total 64 -> 54.4, a second upgrade refused, removal returns the item and restores the network, Steel Gearset x1.25 stress and exactly 15 progress over 10 ticks (10 without), the Spring Loader pushed 16 per pulse into a chest, the Advanced one pushed 64 and pulled 16 seeds per pulse from the chest behind (the dirt stayed).

## Nail Guns

Package `hardware/nailgun/` (`NailGuns` holder + geometry + payment, `NailGunItem`, client `nailgun/client/NailGunClient`). Textures from `tools/hardware/gen_tool_textures.py`.

- Items: `nail_gun` (cooldown 4 ticks), `rivet_gun` (8), `bolt_driver` (6, reach 8). Stack 1, no durability. Data component `fastener_credit` (int 0..64) on the gun = blocks already paid for.
- **Boxes** (`NailGuns.glueBox`, `SuperGlueEntity.span`): Nail Gun the clicked block + the block behind (1x1x2); Rivet Gun the 3x3 of the face plane + behind (3x3x2); Bolt Driver 5 blocks going away along the face normal (1x1x5, `BOLT_LINE`). Entity spawned with `playPlaceSound` + `spawnParticles`. Cost = non-air blocks in the box; fewer than 2 = nothing; a box wholly inside one existing glue box = "Already glued".
- **Payment** (`NailGuns.pay`): credit first, then Steel Bolts (4 blocks each), Bronze Rivets (2), Iron Nails (1), whole fasteners only; leftover goes to the credit. Nothing is taken if the inventory is short ("Out of fasteners" message). Creative pays nothing. Any gun takes any fastener.
- **Sneak-click removal** removes every `SuperGlueEntity` containing the block (`contains(pos)`); the refund is 1 Iron Nail per 4 solid blocks in the removed boxes (floor; always a net loss; none in Creative).
- **Bolt Driver reach.** `NailGunItem.use` (click on air / far block) does `player.pick(8)` server-side and validates the hit distance through `SableCompat.distanceSqr`; close clicks go through `useOn`.
- **Client.** `NailGunClient` outlines the target box with Create's `Outliner` (green = would place, red = invalid / covered / removal). Skipped for blocks on a Sable sub-level (plot space): a known gap.
- Recipes `crafting/hardware/{nail_gun,rivet_gun,bolt_driver}.json`: Nail Gun `SSA`/`PG `/` P ` (2 Iron Plates, Andesite Alloy, 2 `c:springs/iron`, Super Glue); Rivet Gun = Nail Gun + 4 Bronze Bushings + 3 `c:plates/bronze`... exact patterns in the JSON (`SBS`/`BNB`/` S `); Bolt Driver = Rivet Gun + 2 Steel Ball Bearings + Steel Spring + 3 Steel Plates (`SPS`/`BRB`/` S `). Advancements `hardware/nail_gun`, `hardware/bolt_driver`; JEI info `createevenmorerecipes.info.hardware.nail_guns` (an ingredient info on each gun in `HardwareJEI.registerRecipes`).
- **Testing.** Temporary game test (deleted): credit across clicks, 3x3x2 and 1x1x5 boxes, covered check, no ammo, removal + refund.

## Repairs (Dies, Hobs, Meshes)

The Trip Hammer already repairs an item on its Trip Anvil whenever `Item#isValidRepairItem(toRepair, supply)` accepts the supply (`workshop/trip_hammer/HammerHeads.anvilJob`, `REPAIR`): each strike uses one material and restores a quarter of max durability. The 20 tools below were plain `Item`s (no repair material), so they now use three small classes that only override `isValidRepairItem` (`HardwareRepairs.isRepairMaterial(...) || super...`): `fabrication/stamping/DieItem` (used by `StampingPresses.die(...)`), `fabrication/hobber/HobItem` (`GearHobbers.hob(...)`), `workshop/sifter/MeshItem` (`Sifters.mesh(...)` and the Blazesteel Mesh). Durability and every other property are unchanged. `hardware/HardwareRepairs` holds the private map, `isRepairMaterial(tool, material)` and `all()` (unmodifiable, for JEI).

| Tool | Repair material |
|---|---|
| `frame_die`, `plate_die`, `rail_die`, `shell_die`, `iron_hob` | `iron_offcuts` |
| `cast_iron_{frame,plate,rail,shell}_die` | `cast_iron_offcuts` |
| `cast_iron_hob` | `cast_iron_flange` |
| `cast_iron_mesh` | `cast_iron_nugget` |
| `bronze_hob`, `bronze_mesh` | `bronze_rivets` |
| `steel_hob` | `steel_bolts` |
| `blazesteel_hob`, `blazesteel_mesh` | `blazesteel_rod` |
| `string_mesh` | `minecraft:string` |
| `netting_mesh` | `netting` |
| `iron_mesh` | `iron_nails` |
| `steel_mesh` | `steel_wire` |

JEI: one `addItemStackInfo` page over the 20 tools, `createevenmorerecipes.info.hardware.repair` (generic text, no `%s`; lang block right after `item.createevenmorerecipes.copper_wire.tooltip.summary`).

## Part storage blocks

17 decorative blocks, 9 parts <-> 1 block (crafting both ways). Package `hardware/storage/` (holder `HardwareStorage`, client stub `storage/client/StorageClient`). Textures in `textures/block/hardware_storage/` (`<id>_side|_top|_bottom|_end.png`, opaque, no render type) by `tools/hardware/gen_part_textures.py`.

| Group | Blocks (part) | Shape / model | Tool |
|---|---|---|---|
| Kegs | `iron_nail_keg`, `bronze_rivet_keg`, `steel_bolt_keg` (`iron_nails`, `bronze_rivets`, `steel_bolts`) | plain, `cube_bottom_top` (side, top, bottom) | axe |
| Spools | `copper_wire_spool`, `gold_wire_spool`, `steel_wire_spool` | pillar (`cube_column` + `_horizontal`, side, end) | axe |
| Rod bundles | `iron_rod_bundle`, `bronze_rod_bundle`, `steel_rod_bundle`, `blazesteel_rod_bundle` | pillar | pickaxe |
| Crates | `{iron,bronze,steel,hardened_steel,brass}_gear_crate`, `{iron,steel}_spring_crate` | plain, `cube_column` (side, `end` = `_top`) | axe |

- **Properties.** Wooden (kegs, spools, crates): `mapColor(WOOD)`, `strength(2.0f)`, `SoundType.WOOD`. Rod bundles: `mapColor(METAL)`, `strength(5.0f, 6.0f)`, `SoundType.METAL`, `requiresCorrectToolForDrops()`; the Blazesteel bundle item is `fireResistant()`.
- **Classes.** `HardwareStorage.plain(...)` (Block + simple BlockItem) and `pillar(...)` (`RotatedPillarBlock` + BlockItem, optional fire resistance); each adds its item to `ITEMS_IN_ORDER`, `tabItems()` returns them in table order. `Hardware` already calls the holder's hooks.
- **Data.** Blockstates (plain = one `""` variant; pillars = vanilla log shape: `axis=y`, `axis=z` with `x: 90`, `axis=x` with `x: 90, y: 90`), item models parent the block model, loot tables drop the block, the 13 axe blocks in `mineable/axe.json`, the 4 rod bundles in `mineable/pickaxe.json`. Recipes in `recipe/crafting/hardware/storage/`: `<id>.json` (shaped `###` x3 of the part) and `<id>_unpack.json` (shapeless, 1 block -> 9 parts), category `building`. They are hand-written: `gen_hardware_recipes.py` owns only the `alt/` subdir of `crafting/hardware/`, so it never touches them. Lang `block.createevenmorerecipes.<id>` and `.tooltip.summary` ("Stores _9 <parts>_ in one block.") right after `item.createevenmorerecipes.steel_spring.tooltip.summary`.

## "Used in" tooltips

`hardware/client/PartUsageTooltips`: with Shift held, items of the tag `createevenmorerecipes:hardware_parts` list up to 6 (`MAX_LINES`) result items of recipes that use them, then "...and N more".

- Index (part -> results) is built lazily on the first Shift tooltip from the client recipe manager in one pass; dropped on `RecipesUpdatedEvent` and `ClientPlayerNetworkEvent.LoggingOut`; nothing is built when no level is loaded.
- A recipe uses a part if any ingredient of `getIngredients()` matches. Extras: `StampingRecipe.supply()`, and for Create's `SequencedAssemblyRecipe` the start ingredient and every step recipe's ingredients.
- Skipped: recipe type `createevenmorerecipes:salvaging`, results in `c:nuggets`, `c:ingots`, `c:plates`, `c:storage_blocks`, buckets, results equal to the part; fluid-only recipes drop out.
- Order: this mod's and Create's items first, then display name. The listener is `EventPriority.LOWEST` so it follows Create's `TooltipModifier` lines.

## Required parts (this mod's own recipes; replaced in place)

Edited JSON in `recipe/crafting/` (hand-written). Part ids: Steel Spring `c:springs/steel`, Steel Ball Bearing, Brass Gear `c:gears/brass`, Copper / Gold Wire `c:wires/copper|gold`, Bronze Rivets, Steel Bolts `c:bolts/steel`, Bronze Bushing, Iron Nails, Iron Gear `c:gears/iron`.

- **Kinetic.** `clockwork_spring`: top plate -> Steel Spring. `overload_breaker`: + Steel Spring. `steel_mechanical_bearing` and `steel_gantry_carriage`: one steel plate -> Steel Ball Bearing. `ratio_gearbox`: the cogwheel -> Brass Gear.
- **Logistics.** `logistics_node`: shaped `BFB` -> `BFW` (one brass plate -> Copper Wire). `logistics_filter`: + Copper Wire (the `_clear` recipes untouched). `advanced_display_link`, `advanced_redstone_link`: + 4 Gold Wire (the Gold Sheet Block stays: replacing it would cut the gold cost by 97 percent; 4 wire is about one sheet).
- **Fluid tiers** (Thermal Mechanisms kept everywhere they were). Bronze `tank`, `valve`, `mechanical_pump`, `steam_engine`: + 2 Bronze Rivets; Cast Iron ones (Foundry F2, inserted between Bronze and Steel) + 2 `c:flanges/cast_iron` (the `compressed_cast_iron_*` recipes the same way); Steel ones + 2 Steel Bolts (they now take the Cast Iron block, and `compressed_steel_*_from_compressed_cast_iron` replaced `_from_compressed_bronze`); pipes and smart pipes unchanged. `bulk_bronze_*` (tank, valve, pump, steam engine): 1 of 4 bronze plates -> Bronze Rivets (the shapeless recipe is at the 9-slot limit); `bulk_steel_*`: 1 steel plate -> Steel Bolts. `compressed_bronze_*_from_compressed_iron`: + 2 Bronze Rivets (they skip the base Bronze block); `compressed_steel_*_from_compressed_bronze`: + 2 Steel Bolts; `compressed_bronze_fluid_tank` (shaped `MS `/`BBB`/`RS `) has Bronze Rivets in the free slot, `compressed_steel_fluid_tank` the same with Steel Bolts. Compressed Bronze / Steel recipes built from the base Bronze / Steel block inherit the part through it. Compressed Blazesteel is untouched.
- **Workshop.** Andesite tier (so the early game does not move; Iron Nails / Iron Gear are hand-craftable): `seed_oil_press` (+ 2 Iron Nails, `NPN`/`KTK`/` C `), `mechanical_loom` (cogwheel -> Iron Gear), `composter_drum` (+ 2 Iron Nails), `kinetic_sifter` (+ Iron Gear in the middle, `AGA`), `bellows` (+ 2 Iron Nails), `trip_anvil` (+ 2 Iron Nails, shapeless), `andesite_item_vacuum` (+ Iron Gear; the Brass Vacuum inherits it), `mechanical_fisher` (+ 2 Iron Nails, `ISI`). Bronze tier: `honey_extractor` (+ 2 Bronze Bushings, `USU`), `coke_oven_controller` (1 bronze plate -> Bronze Bushing, `BUB`), `coke_oven_valve` (+ Bronze Bushing); the Coke Oven recipes come from `tools/workshop/gen_coke_oven.py` (generator edited and rerun). Steel tier: `compressed_coke_oven_controller` / `_valve` (+ Steel Bolts; `GTG`, valve shapeless; the base machines carry the bushing). Compressed Workshop machines: `compressed_seed_oil_press`, `compressed_composter_drum`, `compressed_kinetic_sifter`, `compressed_mechanical_fisher` (Bronze) + 2 Bronze Rivets (`RSR` bottom row); `compressed_trip_hammer` (Steel) + Steel Bolts (`GST` bottom row).
- **Left unchanged on purpose.** The Trip Hammer recipe (Bronze, `SBS`/` P `): Bronze Bushings can only be made by the Trip Hammer (or the Blazesteel-tier Die Caster) and have no crafting recipe, so requiring one would be a deadlock; the Parallel / Routed Trip Hammers inherit nothing. Also unchanged: the Brass-tier Grinding Wheel, Assembly stations, Parallel / Routed machines, Fabrication machines, `compressed_steel_crucible`, Compressed Coke Oven Bricks and Create-machine Compressed ones (press, mixer, drain, ...).

## Generator run order

Hardware recipes are routes for `cheapest`, so the loop checker and the Salvager read them. Run, from the repo root:

1. `python3 tools/hardware/gen_hardware_recipes.py` writes and checks the hardware recipes, then ITSELF runs steps 2-4 in order and exits 1 if one fails; `--no-chain` skips them. Last run: no salvage output changed, no loop, no ratio above 2.5.
2. `python3 tools/fabrication/gen_fabrication_recipes.py`
3. `python3 tools/gen_salvage_recipes.py`
4. `python3 tools/fabrication/gen_fabrication_recipes.py`

A rerun must leave `git status` clean. Never hand-edit generated files. If you change `tools/fabrication/part_costs.py` or any part recipe, run the whole chain.

| Generator | Owns |
|---|---|
| `tools/hardware/gen_hardware_recipes.py` (stdlib; imports `part_costs.py`) | `recipe/crafting/hardware/alt/` ONLY (not the other files in `crafting/hardware/`: Coil Winders, upgrades, Nail Guns, `early/` and `storage/` are hand-written), `recipe/sequenced_assembly/hardware/`, `recipe/fabricating/hardware/`, `recipe/hammering/hardware/`, and every other `recipe/<type>/hardware/` dir (deletes stale files in them) |
| `tools/fabrication/gen_fabrication_recipes.py` | `recipe/{stamping,extruding,hobbing,die_casting,coiling}/`, Offcut recipes, `fabrication/yields.json` (incl. the Coil Winder table) |
| `tools/gen_salvage_recipes.py` | `recipe/salvaging/` |
| `tools/hardware/gen_part_textures.py` (Pillow) | item textures of the 8 parts (copper / gold wire recoloured from `steel_wire.png`, ...) and the 17 storage block textures |
| `tools/hardware/gen_coil_winder.py` (Pillow) | Coil Winder tiers' models (`block.json`, `spool.json` for the first two) and block textures |
| `tools/hardware/gen_upgrade_textures.py` (Pillow) | the six upgrades' item textures and item models |
| `tools/hardware/gen_tool_textures.py` | Nail Gun / Rivet Gun / Bolt Driver item textures |
| `tools/ponder/hardware_{coil,upgrades,nailguns,repairs}.py` via `tools/gen_ponder_structures.py` | the four Ponder structures (`ponder/hardware/*.nbt`); Ponder lang through `tools/gen_ponder_lang.py` (`hardware/ponder` in its `PONDERS`) |
| `tools/workshop/gen_coke_oven.py` | the Coke Oven recipes this update edited (controller, valve) |

Storage blocks, blockstates, loot tables, tags, advancements and lang are hand-written (no generator).

## Hardware recipe generator

Checks (exit 1 on violation): every alternative yields 1.35x to 1.5x of the normal recipe, measured the cost model's way: (outputs x baseline) / (inputs at raw cost, parts at their own raw cost). Items under 3 metal nuggets of baseline (wood items, Andesite items) are measured on wood instead (planks 1, slab / stick 0.5, log 4, bamboo 1; the parts are the price). An alternative must stay strictly below any Fabrication route of the same item (die casting for the fluid blocks, railway casing). Mechanism routes: fewer loops OR a higher success weight than the original (every route built has both), the same transitional item, the original's failure returns minus ore-line items, and no deployed input more expensive than the original's (Precision exempt).

`part_costs.py` changes: `_load_json_routes` also reads `crafting/hardware/alt/` (kind `crafting`) and flags every route whose file sits in a dir named `hardware` (hammering Offcut recipes, the alternatives) as `hw` (sixth tuple field). `hw` routes count for `cheapest` / `item_cost` / `routes` (loops, salvage) but are skipped by `raw_json_routes` and `baseline_routes`, so `baseline` / `raw_cost` (the yield ladder, Part Yields JEI data) never see them. Mechanism and Fabricator alternatives are not cost-model routes (mechanisms are not costed).

### Alternatives (79 files in `recipe/crafting/hardware/alt/`)

Cast Iron Gear is priced like 18 nuggets, so it only pays off on expensive outputs: a gear-based gearbox or cogwheel route cannot reach 1.35x (a gearbox is 2 nuggets), so the gear route is the Adjustable Chain Gearshift (13 nuggets).

Skipped on purpose: Create cogwheels (the Hobber), rails / iron bars / girders / buckets (Stamping Press 1.5x), chain / tripwire hook / piston pole (Extruder), clutch / gearshift / gearbox / compass / clock (Hobber), steam engine and item frame (no 9-slot combination in range), comparator / repeater (no metal or wood to measure).

| Group | Files | Ratio | Part |
|---|---|---|---|
| Nailed woodwork (43) | `chest`, `barrel`, `ladder`, `scaffolding`, `bookshelf`, `crafting_table`, `composter`, door / trapdoor / sign of the 12 wood types + bamboo's (`oak_`, `spruce_`, `birch_`, `jungle_`, `acacia_`, `dark_oak_`, `mangrove_`, `cherry_`, `bamboo_`, `crimson_`, `warped_` x `door`, `trapdoor`, `sign`), `treated_fence`, `treated_fence_gate`, `treated_slab` | 1.400 to 1.500 (wood) | Iron Nails (1 to 2 each; doors 2, trapdoors 1, signs 2) |
| Railway (4) | `track` (5 sleepers + Iron Rod + 3 Iron Nails -> 5), `railway_casing` (+ 1 Bronze Rivet), `track_signal`, `track_observer` | 1.385 to 1.481 (metal) | Iron Nails, Bronze Rivets |
| Riveted pressure (7) | `fluid_tank`, `mechanical_pump`, `fluid_valve`, `smart_fluid_pipe`, `hose_pulley`, `spout`, `item_drain` | 1.400 to 1.435 | Bronze Rivets (+ Iron Nails) |
| Wired logistics (9) | `transmitter`, `electron_tube`, `packager`, `redstone_contact`, `daylight_detector`, `steam_whistle`, `brass_funnel`, `brass_tunnel`, `sequenced_gearshift` | 1.385 to 1.500 | Copper Wire (+ nails / rivets) |
| Springs (3) | `weighted_ejector` (Gold Wire), `piston` (Iron Spring + 2 nails), `clockwork_bearing` | 1.429 to 1.500 | Iron Spring |
| Bearings and bushings (7) | `mechanical_bearing`, `windmill_bearing`, `turntable`, `gantry_carriage`, `mechanical_piston`, `analog_lever` (1 Bronze Bushing each, measured on slabs: exactly 1.5), `mechanical_crafter` (Steel Ball Bearing + 2 Rivets, 1.455) | 1.455 to 1.500 | Bronze Bushing / Steel Ball Bearing |
| Rods and wire (2) | `rope_pulley`, `elevator_pulley` (Steel Wire + Bronze Rivet) | 1.412 to 1.429 | Steel Wire |
| Cast Iron hardware (4, Foundry F9a) | `flanged_fluid_pipe` (2 copper plates + Cast Iron Flange -> 5, 1.387), `flanged_mechanical_pump` (Flange + 2 Fluid Pipes + 2 Cogwheels -> 4, 1.377), `flanged_fluid_valve` (Flange + Fluid Pipe + iron plate -> 2, 1.426), `geared_chain_gearshift` (Cast Iron Gear + Andesite Casing + redstone -> 2 Adjustable Chain Gearshifts, 1.368) | 1.368 to 1.426 | Cast Iron Flange / Gear |

Create's Track recipe is a sequenced assembly with no `loops` key; the cost model prices it as 1 sleeper + 2 nuggets (`part_costs.CRAFT`), and the track alternative is measured on that number. Re-check it if the model is corrected. Exact ingredients per file: read the JSON or the generator's `ALTS` tables.

### Mechanism routes (`sequenced_assembly/hardware/`, `fabricating/hardware/`)

Originals are kept. Each alternative is a `create:sequenced_assembly` with the original's transitional item, the original's failure returns minus ore-line items (`ORE_LINE = ^create:crushed_raw_`), fewer loops and a higher success weight, and (except Precision) cheaper deployed inputs at `cheapest` prices. A failed run must return less metal than the deployed inputs are worth.

| Mechanism | Assembly (loops, success vs original) | Deployed per loop | Fabricator alternative |
|---|---|---|---|
| Precision | 3 loops (orig 5), 82.4% (80.0%) | Brass Gear, Iron Spring, iron nugget | gold plate, Brass Gear, Iron Spring, 2 iron nuggets; 70 ticks (orig 100) |
| Thermal | 2 loops (3), 85.7% (83.3%) | Bronze Rivets, Bronze Bushing, 250 mB lava, press (inputs 10.5 vs 27) | precision, 4 rivets, bushing, 250 mB lava; 100 ticks (150) |
| Logistics | 2 loops (3), 85.7% (83.3%) | tube, gold plate, 2 Copper Wire (instead of a Transmitter), press (45 vs 216) | precision, 2 tubes, 2 gold plates, 4 Copper Wire (9 item inputs; inputs cost 33.38 nuggets vs 144.9 for the original); 100 ticks (150) |
| Parallel | 2 loops (3), 87.6% (85.5%) | rose quartz, 2 Gold Wire, 100 mB lava, press (9 vs 27) | logistics, 2 quartz, 1 steel plate, 4 Gold Wire, 100 mB lava; 140 ticks (200) |
| Kinetic | 2 loops (3), 87.6% (85.5%) | Steel Ball Bearing, Steel Spring, 100 mB gear oil, press (18 vs 27) | parallel, 2 ball bearings, 2 Steel Springs, Blazesteel Rod, 100 mB gear oil; 250 ticks (300) |

- **Precision is the exception to the cost rule:** Brass Gears and springs cost far more raw metal than Create's cogwheels (70.5 vs 5.3 nuggets per run, 33.5 vs 20 for the Fabricator), so its route is only faster; it gets cheaper once the Hobber and Coil Winder make the parts.
- **No Crushed Raw Gold.** Create's Precision Mechanism lists `create:crushed_raw_gold` as a 2% failure return. The hardware route deploys iron NUGGETS, so with that return it would turn nuggets into an ore-line item; the generator drops every `create:crushed_raw_*` result from the copy (`gen_sifter_recipes.py` checks the same rule). The original is untouched.
- **`loops` default.** A recipe without a `loops` key is 1 loop (Create's codec default); the generator's `DEFAULT_LOOPS = 1`, and `PRECISION_ORIG` carries Create's real 5. The Track note above is the same codec default.
- **Fabricator input limit.** The Mechanism Fabricator rejects more than 9 item inputs, so the generator checks `FABRICATOR_MAX_ITEMS` (9) for every Fabricator alternative (the Logistics one was 6 Copper Wire, 12 items, and was cut to 4).
- The Network mechanism has no alternative. The Thermal gate is untouched; no Blazesteel Blend or Crystal is used.

### Offcut recipes (Trip Hammer, `hammering/hardware/`)

| Recipe | In | Out | Metal in / out |
|---|---|---|---|
| `iron_nails_from_offcuts` | 3 iron_offcuts | 4 iron_nails (2 strikes) | 3 / 3 |
| `copper_wire_from_offcuts` | 9 copper_offcuts | 4 copper_wire (3 strikes) | 9 / 9 |
| `gold_wire_from_offcuts` | 9 gold_offcuts | 4 gold_wire (3 strikes) | 9 / 9 |

**Brass Offcuts -> Brass Gear was skipped:** a gear is worth 18 brass nuggets, one hammering stack holds at most 9 entries, and a crafting recipe of 8 offcuts + 1 plate (17) or 9 offcuts + 1 plate (10 slots) cannot match the cost without a metal gain or an overflow.

### Brittle Cast Iron (Trip Hammer, `hammering/hardware/`, Foundry F9a)

The Trip Hammer cannot forge Cast Iron into parts: no rod, gear, nail, rivet or wire recipe takes `#c:ingots/cast_iron` or `#c:plates/cast_iron`. What it does is crack it:

| Recipe | In | Out | Metal in / out |
|---|---|---|---|
| `cast_iron_ingot_cracks` | 1 `#c:ingots/cast_iron` | 6 `cast_iron_offcuts` (3 strikes) | 9 / 6 |
| `cast_iron_plate_cracks` | 1 `#c:plates/cast_iron` | 6 `cast_iron_offcuts` (3 strikes) | 9 / 6 |

Written by `gen_hardware_recipes.py` (`BRITTLE` table; it exits 1 unless the Offcuts are worth strictly less than what went in). `cast_iron_offcuts` is in `part_costs.BASE` as iron, 1 nugget, like `iron_offcuts`; the Fabrication generator's `OFFCUTS` table gives it the Offcut recipes (`compacting/fabrication/cast_iron_offcuts_to_ingot` 12 -> 1 Cast Iron Ingot, a loss: 12 in, 9 out; `mixing/fabrication/cast_iron_offcuts_to_molten` superheated, 1 -> 5 mB `molten_cast_iron`). Cast Iron Offcuts can only come from the Trip Hammer (no Stamping Press drops them). The Trip Hammer's tooltip and JEI info text mention that Cast Iron cracks. Cast Iron parts come only from the Sand Caster.

## Ponder

Package `hardware/ponder/` (client only; part of the mod's one Ponder plugin, hooked with one line each from `KineticPonderScenes.register` / `KineticPonderTags.register`, like Fabrication's). `HardwarePonderTags` registers the tag `createevenmorerecipes:hardware` ("Hardware", icon Steel Ball Bearing) and lists every item with a scene in `HARDWARE_ITEMS` (all four Coil Winders, six upgrades, three guns, four Dies, four Hobs, six Meshes: 27 ids); `HardwarePonderScenes.register` calls one static `register` per scene class. Helpers: package-private `scenes/HardwareSceneKit` (machine slots and state, Trip Hammer stroke / supply / anvil item; copies of the private Workshop ones). Scene text numbers are hand-copied from the code: when the numbers in the sections above change, search the scene sources and `en_us.json` (`createevenmorerecipes.ponder.hardware/*`).

- `hardware/coil_winder` (`CoilWinderScenes`; the same scene opens from all four winders; tags Kinetic Appliances, Hardware; `hardware_coil.py`): shaft from below, 8 SU, times at 16 RPM, 1 Copper Ingot -> 8 Copper Wire (80 ticks), 2 Iron Rods -> 4 Iron Springs (100), Steel Springs from Steel Wire, funnels in / out with a depot, Compressed (2x speed, 16 runs per cycle: 16 ingots -> 128 wire, 64 SU per RPM).
- `hardware/machine_upgrades` (`UpgradeScenes`; all six upgrades; `hardware_upgrades.py`): fitting on a Seed Oil Press, bearing kits (4 SU -> 3.4 / 2.8), refusal of a second upgrade, sneak + empty hand to take it back, gearsets, Spring Loader onto a chest on the clicked face, Advanced one pulling from a barrel on the opposite face, Compressed press with two kinds. The upgrade itself is never fitted in the scene (fitting runs server logic): controls and text only.
- `hardware/nail_guns` (`NailGunScenes`; tags Contraption Assembly, Hardware; `hardware_nailguns.py`): Nail Gun (2 blocks), Rivet Gun (3x3x2 = 18 blocks, 9 Rivets), Bolt Driver (line of 5, 2 Bolts, reach 8), ammo costs and credit, sneak-click removal, then a plain Mechanical Piston pushing a plank with a glued plank on top (the Steel piston scene's rig, mirrored east). Glue is shown with Create's `scene.effects().superGlue(pos, side, true)` particles plus green / red outlines; Ponder cannot spawn a real `SuperGlueEntity`.
- `hardware/repairs` (`RepairScenes`; four Dies, four Hobs, six Meshes; `hardware_repairs.py`): a worn Plate Die on a Trip Anvil, Iron Offcuts in the hammer's supply, four strikes 230 -> 166 -> 102 -> 38 -> 0 wear (64 per strike of 256), then the repair-part table in two texts.

## JEI

`HardwareJEI` (called once per hook from `CreateEvenMoreRecipesJEI`): `CoilingCategory` (our `coiling` type), the Coil Winder info page (`CoilingCategory.registerInfo`), the repairs info page on the 14 tools, an info page per upgrade kind (`info.hardware.upgrade.{bearing,gearset,loader}`), and a Nail Guns info on each gun. `PartYieldsCategory.MACHINES` includes `coil_winder`.

## Testing

Every sub-system section lists its own temporary game tests (all deleted afterwards). On the merged branch a temporary game test loaded all 4,604 recipes (149 from this update) with no parsing errors, and the dev client loaded with no model, blockstate or texture errors.

## Not checked in game

Everything in this update: it was verified by compile, `tools/check_assets.py`, the generators' checks and temporary game tests (deleted), never in a client. Look at in a client:
- Coil Winder models, spool turning (SpinningPartRenderer + Flywheel visual), lane visuals of the Parallel / Routed rows, route screen on a Routed lane, the Coil Winder JEI category and info pages.
- Machine Upgrade item textures, goggle lines, action-bar text, fitting on every Workshop-base machine type (only a Seed Oil Press and the Coil Winders were tested), Loader on a Compressed machine.
- Nail Guns: item textures, the outline preview, assembling a glued pair with a piston (not tested), the Bolt Driver at long reach, Sable sub-level behaviour (outline skipped there).
- Storage block textures, blockstates (pillar rotations), loot tables.
- "Used in" tooltips (index build time with a large recipe set).
- Ponder: funnel / depot placement and flapping in the Coil Winder scene, the chest / barrel appearing in the upgrade scene, structure size and camera framing of the 10x4x7 nail gun scene (scaled to .7), whether the glue particles show on the moved section (positions are in the moved coordinates, z = 3), and `.whileSneaking()` control icons.
- The 75 alternatives and five mechanism routes in a real run (yields are generator-checked, not played); the Mechanism Fabricator alternatives.

### Tuning Crystal effects (Quartz Q3)

The crystal slot's effects (Signal, Heat-Hold, Coolant, Verdant, Silent, Prismatic) are implemented in the Workshop machine base; see "Q3 Tuning Crystal effects (built)" in `guide/systems/quartz.md`. `MachineUpgradeState.hasEffect` is now a bit test on a mask rebuilt by `recompute()`, safe every tick. New machine sounds must go through `WorkshopMachineBlockEntity.machineSound`, and a new heated machine must store `holdHeat(AutoclaveHeat.of(...))`.

**Fitted stacks keep their components (Quartz Q9).** `MachineUpgradeState.Entry` is now `(item, face, stack)`: `fit(item, face, heldStack)` stores one item of the held stack, `removeLast` and `drops` give that stack back (so an Ender Tuning Crystal keeps its `ender_binding` component), and `fittedStack(item)` returns it (null if not fitted). NBT: the entry's `id` / `face` as before, plus `stack` (the saved item, only when it carries components); `write(compound, registries)` now takes the registries. `MachineUpgrades.tryFit` passes the held stack.
