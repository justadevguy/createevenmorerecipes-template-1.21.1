# Required parts (stage: this mod's blocks require the parts)

Recipe JSON under `src/main/resources/data/createevenmorerecipes/recipe/crafting/`, edited in place. Part ids: Steel Spring `c:springs/steel`, Steel Ball Bearing `createevenmorerecipes:steel_ball_bearing`, Brass Gear `c:gears/brass`, Copper / Gold Wire `c:wires/copper|gold`, Bronze Rivets `createevenmorerecipes:bronze_rivets`, Steel Bolts `c:bolts/steel`, Bronze Bushing `createevenmorerecipes:bronze_bushing`, Iron Nails `createevenmorerecipes:iron_nails`, Iron Gear `c:gears/iron`.

## Early crafting (new, `crafting/hardware/early/`)
- `iron_nails`: shapeless 3 `c:nuggets/iron` -> 4 Iron Nails. `iron_gear`: shaped 2 `c:plates/iron` (a column) -> 1 Iron Gear. Same metal cost as the Trip Hammer recipes. Added to `CRAFT` in `tools/fabrication/part_costs.py`; the only generated change is the baseline kind of both parts in `fabrication/yields.json` (hammering -> crafting, same inputs and counts); no generated recipe moved, salvage unchanged.

## Kinetic (Steel, after the Kinetic Mechanism)
| Recipe | Before | After |
|---|---|---|
| clockwork_spring | top `P` = steel plate | top = Steel Spring |
| overload_breaker | casing, clutch, stressometer, redstone, Kinetic Mechanism | + Steel Spring |
| steel_mechanical_bearing | bearing, casing, 2 steel plates, mechanism | 1 steel plate -> Steel Ball Bearing |
| steel_gantry_carriage | gantry, 2 steel plates, mechanism | 1 steel plate -> Steel Ball Bearing |
| ratio_gearbox | casing, gearbox, large cogwheel, cogwheel, mechanism | cogwheel -> Brass Gear |

## Logistics (Brass / Logistics Mechanism)
| Recipe | Change |
|---|---|
| logistics_node | shaped `BFB` -> `BFW`: one brass plate -> Copper Wire |
| logistics_filter | + Copper Wire (the `_clear` recipes untouched) |
| advanced_display_link, advanced_redstone_link | + 4 Gold Wire (the Gold Sheet Block stays: replacing it would cut the gold cost by 97 percent; 4 wire is about one sheet) |

## Fluid tiers (Thermal Mechanisms kept everywhere they were)
- Bronze `tank`, `valve`, `mechanical_pump`, `steam_engine`: + 2 Bronze Rivets. Steel ones: + 2 Steel Bolts. Pipes and smart pipes unchanged.
- `bulk_bronze_*` (tank, valve, pump, steam engine): 1 of 4 bronze plates -> Bronze Rivets (the shapeless recipe is already at the 9-slot limit). `bulk_steel_*`: 1 steel plate -> Steel Bolts.
- `compressed_bronze_{tank,valve,pump,steam_engine}_*_from_compressed_iron`: + 2 Bronze Rivets (they skip the base Bronze block). `compressed_steel_*_from_compressed_bronze`: + 2 Steel Bolts. `compressed_bronze_fluid_tank` (shaped `MS `/`BBB`/`RS `): Bronze Rivets in the free slot; `compressed_steel_fluid_tank` the same with Steel Bolts.
- Compressed Bronze / Steel recipes built from the base Bronze / Steel block (valve, pump, engine, smart pipe) inherit the part through that block. Compressed Blazesteel is not touched (not in scope).

## Workshop
| Recipe | Tier | Change |
|---|---|---|
| seed_oil_press | Andesite | shaped `NPN`/`KTK`/` C `: + 2 Iron Nails |
| mechanical_loom | Andesite | cogwheel -> Iron Gear |
| composter_drum | Andesite | + 2 Iron Nails (`NCN`) |
| kinetic_sifter | Andesite | + Iron Gear in the empty middle (`AGA`) |
| bellows | Andesite | + 2 Iron Nails (`NSN`) |
| trip_anvil | Andesite | + 2 Iron Nails (shapeless) |
| andesite_item_vacuum | Andesite | + Iron Gear (`FGF`); the Brass Vacuum inherits it |
| mechanical_fisher | Andesite | + 2 Iron Nails (`ISI`) |
| honey_extractor | Bronze (uses bronze plates) | + 2 Bronze Bushings (`USU`) |
| coke_oven_controller, coke_oven_valve | Bronze | 1 bronze plate -> Bronze Bushing (controller `BUB`); valve + Bronze Bushing. Written by `tools/workshop/gen_coke_oven.py` (generator edited and rerun) |
| compressed_coke_oven_controller / valve | Steel | + Steel Bolts (`GTG`; valve shapeless). Their base machines carry the bushing |
| compressed_seed_oil_press, compressed_composter_drum, compressed_kinetic_sifter, compressed_mechanical_fisher | Bronze | + 2 Bronze Rivets (`RSR` bottom row) |
| compressed_trip_hammer | Steel | + Steel Bolts (`GST` bottom row) |

## Skipped, and why
- **Trip Hammer** (Bronze, needs a Bronze Bushing per the brief): skipped. Bronze Bushings can only be made by the Trip Hammer (and the Die Caster, Blazesteel tier) and have no crafting recipe, so the Trip Hammer needing one is a deadlock. Fix options: a crafting recipe for the Bushing, or leave the Trip Hammer as it is. Parallel / Routed Trip Hammers inherit nothing from this and were left alone as asked.
- Brass-tier Grinding Wheel, Assembly stations, Parallel/Routed machines, Fabrication machines, `compressed_steel_crucible` (Industry), Compressed Coke Oven Bricks (block) and Create-machine Compressed ones (press, mixer, drain, ...): not Workshop machines in the brief, unchanged.
- Bulk Bronze/Steel recipes get a single part (see above) to stay inside Minecraft's 9 shapeless slots.
