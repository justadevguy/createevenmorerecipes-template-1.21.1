# Hardware recipes (generator, alternatives, mechanism routes, Offcut parts)

Generator `tools/hardware/gen_hardware_recipes.py` (stdlib, imports `tools/fabrication/part_costs.py`). Every file it writes is generated: never hand-edit; a rerun leaves `git status` clean and deletes stale files in the dirs it owns.

## Owned dirs

- `recipe/crafting/hardware/alt/` (only this subdir of `crafting/hardware/`; the Coil Winder, bearing kit, gearset, spring loader, Nail Gun and storage recipes in `crafting/hardware/` are hand-written by their stages).
- `recipe/sequenced_assembly/hardware/`, `recipe/fabricating/hardware/`, `recipe/hammering/hardware/`, and every other `recipe/<type>/hardware/` dir.

## Run order

1. `python3 tools/hardware/gen_hardware_recipes.py` (writes, checks, then itself runs 2-4 and exits 1 if one fails; `--no-chain` skips them)
2. `python3 tools/fabrication/gen_fabrication_recipes.py`
3. `python3 tools/gen_salvage_recipes.py`
4. `python3 tools/fabrication/gen_fabrication_recipes.py`

The hardware recipes are routes for `cheapest`, so the loop checker and the Salvager read them. Last run: no salvage output changed (no recipe file differs), no loop, no ratio above 2.5.

## part_costs.py changes

- `_load_json_routes` also reads `crafting/hardware/alt/` (kind `crafting`) and flags every route whose file sits in a dir named `hardware` (hammering Offcut recipes, the alternatives) as `hw`. Route tuples have a sixth field.
- `hw` routes count for `cheapest` / `item_cost` / `routes` (loops, salvage) but are skipped by `raw_json_routes` and `baseline_routes`, so `baseline` / `raw_cost` (the yield ladder, Part Yields JEI data) never see them.
- Mechanism and Fabricator alternatives are not cost-model routes (mechanisms are not costed).

## Alternatives (75 recipes)

Each yields 1.35x to 1.5x of the normal recipe: (outputs x baseline) / (inputs at raw cost, parts at their own raw cost). Items with under 3 metal nuggets of baseline (wood items, Andesite items) are measured on wood instead (planks 1, slab/stick 0.5, log 4, bamboo 1; the parts are the price). The check also requires the ratio to stay strictly below any Fabrication route of the same item (die casting for the fluid blocks, railway casing). Skipped on purpose: Create cogwheels (the Hobber), rails/iron bars/girders/buckets (Stamping Press 1.5x), chain/tripwire hook/piston pole (Extruder), clutch/gearshift/gearbox/compass/clock (Hobber), steam engine and item frame (no combination of 9 slots in range), comparator/repeater (no metal or wood to measure).

### Nailed woodwork (Iron Nails) (43)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `chest` | 1 chest | 5 planks, 2 iron_nails, 1 wooden_slabs | wood | 1.455 |
| `barrel` | 1 barrel | 4 planks, 2 wooden_slabs, 2 iron_nails | wood | 1.400 |
| `ladder` | 3 ladder | 5 stick, 1 iron_nails | wood | 1.400 |
| `scaffolding` | 6 scaffolding | 4 bamboo, 1 string, 2 iron_nails | wood | 1.500 |
| `bookshelf` | 1 bookshelf | 4 planks, 2 iron_nails, 3 book | wood | 1.500 |
| `crafting_table` | 2 crafting_table | 5 planks, 2 iron_nails, 1 wooden_slabs | wood | 1.455 |
| `composter` | 1 composter | 5 wooden_slabs, 2 iron_nails | wood | 1.400 |
| `oak_door` | 5 oak_door | 7 oak_planks, 2 iron_nails | wood | 1.429 |
| `oak_trapdoor` | 4 oak_trapdoor | 8 oak_planks, 1 iron_nails | wood | 1.500 |
| `oak_sign` | 3 oak_sign | 4 oak_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `spruce_door` | 5 spruce_door | 7 spruce_planks, 2 iron_nails | wood | 1.429 |
| `spruce_trapdoor` | 4 spruce_trapdoor | 8 spruce_planks, 1 iron_nails | wood | 1.500 |
| `spruce_sign` | 3 spruce_sign | 4 spruce_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `birch_door` | 5 birch_door | 7 birch_planks, 2 iron_nails | wood | 1.429 |
| `birch_trapdoor` | 4 birch_trapdoor | 8 birch_planks, 1 iron_nails | wood | 1.500 |
| `birch_sign` | 3 birch_sign | 4 birch_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `jungle_door` | 5 jungle_door | 7 jungle_planks, 2 iron_nails | wood | 1.429 |
| `jungle_trapdoor` | 4 jungle_trapdoor | 8 jungle_planks, 1 iron_nails | wood | 1.500 |
| `jungle_sign` | 3 jungle_sign | 4 jungle_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `acacia_door` | 5 acacia_door | 7 acacia_planks, 2 iron_nails | wood | 1.429 |
| `acacia_trapdoor` | 4 acacia_trapdoor | 8 acacia_planks, 1 iron_nails | wood | 1.500 |
| `acacia_sign` | 3 acacia_sign | 4 acacia_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `dark_oak_door` | 5 dark_oak_door | 7 dark_oak_planks, 2 iron_nails | wood | 1.429 |
| `dark_oak_trapdoor` | 4 dark_oak_trapdoor | 8 dark_oak_planks, 1 iron_nails | wood | 1.500 |
| `dark_oak_sign` | 3 dark_oak_sign | 4 dark_oak_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `mangrove_door` | 5 mangrove_door | 7 mangrove_planks, 2 iron_nails | wood | 1.429 |
| `mangrove_trapdoor` | 4 mangrove_trapdoor | 8 mangrove_planks, 1 iron_nails | wood | 1.500 |
| `mangrove_sign` | 3 mangrove_sign | 4 mangrove_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `cherry_door` | 5 cherry_door | 7 cherry_planks, 2 iron_nails | wood | 1.429 |
| `cherry_trapdoor` | 4 cherry_trapdoor | 8 cherry_planks, 1 iron_nails | wood | 1.500 |
| `cherry_sign` | 3 cherry_sign | 4 cherry_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `bamboo_door` | 5 bamboo_door | 7 bamboo_planks, 2 iron_nails | wood | 1.429 |
| `bamboo_trapdoor` | 4 bamboo_trapdoor | 8 bamboo_planks, 1 iron_nails | wood | 1.500 |
| `bamboo_sign` | 3 bamboo_sign | 4 bamboo_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `crimson_door` | 5 crimson_door | 7 crimson_planks, 2 iron_nails | wood | 1.429 |
| `crimson_trapdoor` | 4 crimson_trapdoor | 8 crimson_planks, 1 iron_nails | wood | 1.500 |
| `crimson_sign` | 3 crimson_sign | 4 crimson_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `warped_door` | 5 warped_door | 7 warped_planks, 2 iron_nails | wood | 1.429 |
| `warped_trapdoor` | 4 warped_trapdoor | 8 warped_planks, 1 iron_nails | wood | 1.500 |
| `warped_sign` | 3 warped_sign | 4 warped_planks, 2 iron_nails, 1 stick | wood | 1.444 |
| `treated_fence` | 4 treated_fence | 3 treated_planks, 2 iron_nails, 3 rods/wooden | wood | 1.481 |
| `treated_fence_gate` | 2 treated_fence_gate | 5 rods/wooden, 3 treated_planks, 1 iron_nails | wood | 1.455 |
| `treated_slab` | 9 treated_slab | 3 treated_planks, 1 iron_nails | wood | 1.500 |

### Railway (spikes, rods, Bronze Rivets) (4)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `track` | 5 track | 5 sleepers, 1 iron_rod, 3 iron_nails | metal | 1.481 |
| `railway_casing` | 3 railway_casing | 2 brass_casing, 3 plates/obsidian, 1 bronze_rivets | metal | 1.385 |
| `track_signal` | 6 track_signal | 1 railway_casing, 1 electron_tube, 1 iron_nails | metal | 1.440 |
| `track_observer` | 3 track_observer | 1 railway_casing, 1 wooden_pressure_plates, 1 iron_nails | metal | 1.385 |

### Riveted pressure (Bronze Rivets) (7)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `fluid_tank` | 2 fluid_tank | 2 plates/copper, 2 barrels/wooden, 5 bronze_rivets | metal | 1.412 |
| `mechanical_pump` | 3 mechanical_pump | 3 cogwheel, 2 fluid_pipe, 1 iron_nails | metal | 1.400 |
| `fluid_valve` | 3 fluid_valve | 2 plates/iron, 2 fluid_pipe, 1 bronze_rivets | metal | 1.432 |
| `smart_fluid_pipe` | 2 smart_fluid_pipe | 1 plates/brass, 2 fluid_pipe, 1 electron_tube, 2 bronze_rivets | metal | 1.435 |
| `hose_pulley` | 1 hose_pulley | 1 copper_casing, 1 dried_kelp_block, 2 bronze_rivets, 1 iron_nails | metal | 1.412 |
| `spout` | 2 spout | 1 copper_casing, 2 dried_kelp, 2 bronze_rivets, 1 iron_nails | metal | 1.412 |
| `item_drain` | 2 item_drain | 1 copper_casing, 2 iron_bars, 1 bronze_rivets | metal | 1.435 |

### Wired logistics (Copper / Gold Wire) (9)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `transmitter` | 1 transmitter | 1 lightning_rod, 5 copper_wire, 1 dusts/redstone | metal | 1.412 |
| `electron_tube` | 2 electron_tube | 1 plates/iron, 2 polished_rose_quartz, 1 copper_wire, 2 iron_nails | metal | 1.412 |
| `packager` | 1 packager | 2 ingots/iron, 3 copper_wire, 1 cardboard_block, 2 dusts/redstone | metal | 1.455 |
| `redstone_contact` | 3 redstone_contact | 1 plates/iron, 4 cobblestone, 1 dusts/redstone, 1 iron_nails | metal | 1.385 |
| `daylight_detector` | 1 daylight_detector | 3 glass, 3 quartz, 2 wooden_slabs, 1 copper_wire | wood | 1.500 |
| `steam_whistle` | 2 steam_whistle | 1 plates/gold, 1 ingots/copper, 3 copper_wire | metal | 1.455 |
| `brass_funnel` | 3 brass_funnel | 1 electron_tube, 1 ingots/brass, 1 dried_kelp, 1 iron_nails | metal | 1.440 |
| `brass_tunnel` | 3 brass_tunnel | 1 electron_tube, 2 ingots/brass, 2 dried_kelp, 1 iron_nails | metal | 1.459 |
| `sequenced_gearshift` | 1 sequenced_gearshift | 1 brass_casing, 1 cogwheel, 2 bronze_rivets | metal | 1.490 |

### Springs (Iron / Steel Springs) (3)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `weighted_ejector` | 2 weighted_ejector | 1 plates/gold, 1 gold_wire, 2 depot, 2 cogwheel | metal | 1.429 |
| `piston` | 1 piston | 3 planks, 2 cobblestone, 1 iron_spring, 2 iron_nails, 1 redstone | metal | 1.500 |
| `clockwork_bearing` | 2 clockwork_bearing | 2 wooden_slabs, 1 brass_casing, 1 electron_tube, 1 iron_spring, 3 iron_nails | metal | 1.455 |

### Bearings and bushings (Bronze Bushing / Steel Ball Bearing) (7)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `mechanical_bearing` | 3 mechanical_bearing | 2 wooden_slabs, 3 andesite_casing, 3 shaft, 1 bronze_bushing | wood | 1.500 |
| `windmill_bearing` | 3 windmill_bearing | 2 wooden_slabs, 3 stones, 3 shaft, 1 bronze_bushing | wood | 1.500 |
| `turntable` | 3 turntable | 2 wooden_slabs, 3 shaft, 1 bronze_bushing | wood | 1.500 |
| `gantry_carriage` | 3 gantry_carriage | 2 wooden_slabs, 3 andesite_casing, 3 cogwheel, 1 bronze_bushing | wood | 1.500 |
| `mechanical_piston` | 3 mechanical_piston | 2 wooden_slabs, 3 andesite_casing, 3 piston_extension_pole, 1 bronze_bushing | wood | 1.500 |
| `analog_lever` | 3 analog_lever | 2 rods/wooden, 3 andesite_casing, 1 bronze_bushing | wood | 1.500 |
| `mechanical_crafter` | 4 mechanical_crafter | 1 brass_casing, 1 player_workstations/crafting_tables, 1 steel_ball_bearing, 2 bronze_rivets | metal | 1.455 |

### Rods and wire (Steel Wire) (2)

| File | Makes | Ingredients | Measured | Ratio |
|---|---|---|---|---|
| `rope_pulley` | 1 rope_pulley | 1 andesite_casing, 1 wool, 2 steel_wire, 1 bronze_rivets | metal | 1.429 |
| `elevator_pulley` | 1 elevator_pulley | 1 brass_casing, 1 dried_kelp_block, 1 steel_wire, 1 bronze_rivets | metal | 1.412 |

Notes: Create's Track recipe is a sequenced assembly the cost model prices as 1 sleeper + 2 nuggets (`part_costs.CRAFT`; the JSON has no `loops`, so Create's default 5 loops would be 10 nuggets): the track alternative is measured on that number, re-check it if the model is corrected. The Bearings group is measured on slabs (one bushing saves a third of a slab per machine), exactly 1.5.

## Mechanism routes

Originals are kept. Each alternative is a `create:sequenced_assembly` with the original's transitional item and the same failure returns, fewer loops AND a higher success weight, and (except Precision) cheaper deployed inputs at `cheapest` prices. A failed run must return less metal than the deployed inputs are worth.

| Mechanism | Assembly (loops, success vs orig) | Deployed per loop | Fabricator alternative |
|---|---|---|---|
| Precision | 3 loops (orig 5), 82.4% (80.0%) | Brass Gear, Iron Spring, iron nugget | gold plate, Brass Gear, Iron Spring, 2 iron nuggets; 70 ticks (orig 100) |
| Thermal | 2 loops (3), 85.7% (83.3%) | Bronze Rivets, Bronze Bushing, 250 mB lava, press (inputs 10.5 vs 27) | precision, 4 rivets, bushing, 250 mB lava; 100 ticks (150) |
| Logistics | 2 loops (3), 85.7% (83.3%) | tube, gold plate, 2 Copper Wire (instead of a Transmitter), press (45 vs 216) | precision, 2 tubes, 2 gold plates, 6 Copper Wire; 100 ticks (150) |
| Parallel | 2 loops (3), 87.6% (85.5%) | rose quartz, 2 Gold Wire, 100 mB lava, press (9 vs 27) | logistics, 2 quartz, 1 steel plate, 4 Gold Wire, 100 mB lava; 140 ticks (200) |
| Kinetic | 2 loops (3), 87.6% (85.5%) | Steel Ball Bearing, Steel Spring, 100 mB gear oil, press (18 vs 27) | parallel, 2 ball bearings, 2 Steel Springs, Blazesteel Rod, 100 mB gear oil; 250 ticks (300) |

Precision is the exception to the cost rule: Brass Gears and springs cost far more raw metal than Create's cogwheels (70.5 vs 5.3 nuggets per run, 33.5 vs 20 for the Fabricator), so its route is only faster (fewer loops, higher success). It gets cheaper once the Gear Hobber and Coil Winder make the parts. Network mechanism has no alternative. The Thermal gate is untouched; no Blazesteel Blend or Crystal is used.

## Offcut recipes (Trip Hammer, `hammering/hardware/`)

| Recipe | In | Out | Metal in / out |
|---|---|---|---|
| `iron_nails_from_offcuts` | 3 iron_offcuts | 4 iron_nails (2 strikes) | 3 / 3 |
| `copper_wire_from_offcuts` | 9 copper_offcuts | 4 copper_wire (3 strikes) | 9 / 9 |
| `gold_wire_from_offcuts` | 9 gold_offcuts | 4 gold_wire (3 strikes) | 9 / 9 |

Brass Offcuts -> Brass Gear is skipped: a gear is worth 18 brass nuggets, one hammering stack holds at most 9 entries, and a crafting recipe of 8 offcuts + 1 plate (17) or 9 offcuts + 1 plate (10 slots) cannot match the cost without a gain or an overflow.
