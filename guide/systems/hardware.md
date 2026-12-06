# Hardware update (v1.0.32)

Gives the small parts (nails, rivets, bolts, rods, wire, springs, gears, bushings, bearings, offcuts) real uses. Package `hardware/` (holder `Hardware`, client `hardware/client/HardwareClient`, JEI `compat/jei/HardwareJEI`). Keep this file up to date when changing the system. Status: **being built** (stage plan at the end).

## Design rules

- **Two kinds of part recipes.** Create and vanilla blocks get OPTIONAL "hardware" alternatives (originals kept) at about **1.5x** the normal crafting yield. This mod's own blocks REQUIRE parts (their recipe is replaced): see "Required parts".
- **Machines stay better than hand recipes.** Hardware recipes are never a Fabrication **baseline** (the baseline stays the plain crafting recipe), but they ARE routes for the cheapest-cost checks (loops, salvage). 2.5x stays the hard cap on any part.
- **No infinite metal.** Every route that makes or consumes a part goes through `tools/fabrication/part_costs.py`, the Fabrication loop checker and `gen_salvage_recipes.py`. No upgrade, tool or recipe adds output to a machine that makes metal.
- **Trip Hammer recipes** for the new parts live in `recipe/hammering/parts_hardware/` (the id sorts after `parts/` and before `vanilla/`, so an ingot on a depot still defaults to a rod). Copper and Gold Wire are in `recipe/hammering/wire/` instead, which sorts after `vanilla/`, because copper and gold sheets already default to the copper door / light pressure plate there. No hammering recipe takes another hammering recipe's output.
- **Thermal gate.** The Coil Winder tiers and every Bronze/Steel fluid block recipe keep a Thermal Mechanism (or a gated input).

## Ids (fixed before Wave 1; do not rename)

| Thing | Ids |
|---|---|
| New parts (`Hardware`) | `copper_wire`, `gold_wire`, `iron_spring`, `steel_spring`, `bronze_bushing`, `steel_ball_bearing`, `steel_bolts`, `brass_gear` |
| Part tags | `c:wires/{copper,gold,steel}` (+ `c:wires`), `c:springs/{iron,steel}` (+ `c:springs`), `c:bolts/steel` (+ `c:bolts`), `c:gears/brass` (added to `c:gears`) |
| Mod tags | `createevenmorerecipes:hardware_parts` (every small part, old and new, plus the four Offcuts: the "Used in" tooltip and the advancement root), `createevenmorerecipes:fasteners` (`iron_nails`, `bronze_rivets`, `steel_bolts`: Nail Gun ammo) |
| Coil Winder (`hardware/coil/`, `CoilWinders`) | blocks `coil_winder`, `compressed_coil_winder`, `parallel_coil_winder`, `routed_coil_winder`; recipe type `createevenmorerecipes:coiling` (dir `recipe/coiling/`, written by the Fabrication generator) |
| Machine Upgrades (`hardware/upgrade/`, `MachineUpgrades`) | items `bronze_bearing_kit`, `steel_bearing_kit`, `steel_gearset`, `hardened_gearset`, `spring_loader`, `advanced_spring_loader`; tag `createevenmorerecipes:machine_upgrades` |
| Nail Guns (`hardware/nailgun/`, `NailGuns`) | items `nail_gun`, `rivet_gun`, `bolt_driver` |
| Storage blocks (`hardware/storage/`, `HardwareStorage`) | `iron_nail_keg`, `bronze_rivet_keg`, `steel_bolt_keg`, `copper_wire_spool`, `gold_wire_spool`, `steel_wire_spool`, `iron_rod_bundle`, `bronze_rod_bundle`, `steel_rod_bundle`, `blazesteel_rod_bundle`, `iron_gear_crate`, `bronze_gear_crate`, `steel_gear_crate`, `hardened_steel_gear_crate`, `brass_gear_crate`, `iron_spring_crate`, `steel_spring_crate` |
| Tooltips (`hardware/client/PartUsageTooltips`) | lang `createevenmorerecipes.hardware.used_in`, `.used_in.more` |
| Advancements | `advancement/hardware/root` (obtain any `#createevenmorerecipes:hardware_parts`), children added per stage |
| Generators | `tools/hardware/gen_part_textures.py` (part + storage block textures), `tools/hardware/gen_hardware_recipes.py` (alternative recipes, mechanism routes, offcut parts; owns every `recipe/<type>/hardware/` dir) |

## New parts (Stage 0)

| Part | Trip Hammer (`hammering/parts_hardware/`, wires `hammering/wire/`) | Better routes |
|---|---|---|
| Copper Wire | 1 `c:plates/copper` -> 4, 3 strikes | Coil Winder (2x) |
| Gold Wire | 1 `c:plates/gold` -> 4, 3 strikes | Coil Winder (2x) |
| Iron Spring | 1 `c:ingots/iron` -> 2, 3 strikes | Coil Winder from Iron Rods (2x) |
| Steel Spring | 1 `c:ingots/steel` -> 2, 4 strikes | Coil Winder from Steel Wire (2x) |
| Bronze Bushing | 1 `c:plates/bronze` -> 2, 2 strikes | Die Caster (2.5x) |
| Steel Ball Bearing | 1 `c:plates/steel` -> 2, 4 strikes | Die Caster (2.5x) |
| Steel Bolts | 1 `c:ingots/steel` -> 6, 3 strikes | Extruder (2x) |
| Brass Gear | 2 `c:plates/brass` -> 1, 3 strikes | Gear Hobber (2.25x) |

None has a crafting recipe, so the Trip Hammer recipe is each one's baseline in the cost model.

## Required parts (this mod's own blocks; recipe replaced)

- Kinetic: Clockwork Spring and Overload Breaker need Steel Springs; Steel Bearing and Steel Gantry need Steel Ball Bearings; Ratio Gearbox needs Brass Gears.
- Logistics: Logistics Node and Logistics Filter need Copper Wire; Advanced Display Link and Advanced Redstone Link need Gold Wire.
- Fluid tiers: Bronze tanks/pumps/steam engines need Bronze Rivets, Steel ones Steel Bolts (Thermal Mechanism kept).
- Workshop: Andesite-tier machines (Sifter, Loom, Seed Oil Press, Composter Drum, ...) need Iron Nails or Iron Gears, so the early game does not move; Bronze-and-up machines (Trip Hammer and later) need Bronze Bushings; Compressed Workshop machines need Steel Bolts.

## Machine Upgrades (Wave 1 E)

Fitted by right-clicking a Workshop-base machine (`WorkshopMachineBlockEntity`, all its subclasses), stored on the block entity, dropped on break, removed with a wrench. One upgrade per machine, Compressed machines take two (different kinds). Bronze Bearing Kit -15% stress, Steel Bearing Kit -30%; Steel Gearset +50% speed, Hardened Gearset +100% speed (both +25% stress); Spring Loader pushes finished outputs into the inventory the machine's output side faces; Advanced Spring Loader (Brass tier) also pulls inputs from the inventory behind. No upgrade adds output.

## Nail Guns (Wave 1 F)

Nail Gun (one block), Rivet Gun (3x3 on the clicked face), Bolt Driver (a line of 5, longer reach). Each click glues the targeted block(s) to the block behind them with Create's Super Glue (`SuperGlueEntity`). Any gun takes any fastener from the inventory: Iron Nails 1 per block, Bronze Rivets 1 per 2, Steel Bolts 1 per 4. Sneak-click removes the glue and refunds.

## Stage plan

0. Foundation: parts, tags, Trip Hammer recipes, textures, cost model, holder stubs, `hardware/root`, version 1.0.32.
1. Wave 1, in parallel: A Coil Winder + Compressed; B Fabrication tables (+ `coiling` machine table); C hardware recipe generator + required replacements + mechanism routes + offcut parts; D repairs (Dies, Hobs, Meshes at the Trip Anvil); E Machine Upgrades; F Nail Guns; G storage blocks; H "Used in" tooltips.
2. Wave 2: Parallel + Routed Coil Winder (after A), merge, generator run order (hardware, fabrication, salvage, fabrication), Ponder, advancement tree, JEI info, guide.
