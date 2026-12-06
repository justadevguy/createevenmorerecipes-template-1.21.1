# Foundry update (Cast Iron tier)

The tier between Bronze (Heated, Thermal Mechanism) and Steel (Superheated). Cast Iron is fluid grade 3 (Bronze 2, Steel 4). Its middle heat step is a **temperature** inside the new machines, because Create's `HeatLevel` enum can't be extended: Coke and Bellows heat a Blast Furnace, a Hot Blast Stove makes it hotter. Package `foundry/`, holder `Foundry`, client `foundry/client/FoundryClient`, advancement root `advancement/foundry/root`, item tag `createevenmorerecipes:foundry_items` (obtain any = root). Version 1.0.34.

This file starts as the build spec (the contract every stage builds against) and becomes the system guide: each stage replaces its own "Spec" section with what it actually built.

## Contract (every stage)

- **Ids are fixed below.** A stage registers only its own ids. It never reads another stage's Java fields: it refers to another stage's blocks, items and fluids by id (`BuiltInRegistries.*.get(ResourceLocation)` at use time, never in a static initialiser) or by tag. Shared API lives in `foundry/heat/` (`BlastGrade`, `HotBlastTarget`, `TemperatureSource`, `TemperatureBand`, `Temperature`) and `foundry/FoundryFluids` (`molten_cast_iron`, `coke_oven_gas`): use them, don't change them (ask in your report if you need a change).
- **Hooks**: one line per method in `Foundry` / `FoundryClient`, under the stage's own comment (`// F5 Blast Furnace`). Each stage has its own sub-holder in its own sub-package.
- **Lang**: one contiguous block per stage at the END of `en_us.json`, opened by no comment (JSON has none): just keep your keys together.
- **Tags**: add your entries to shared tag files (`mineable/pickaxe.json`, `foundry_items.json`, ...) as new lines; create `foundry_items.json` only in F1 (others append).
- **Textures**: each stage has its own Pillow script under `tools/foundry/` that writes its textures (recolours of vanilla/Create/this mod's textures); a rerun must leave `git status` clean. Cast Iron's colour is graphite: a ramp from `#1E1F22` (shadow) through `#3B3D42`, `#55585E` to `#7A7E86` (highlight), slightly blue-cool. Firebrick is buff/cream: `#8C6A45` → `#B8935F` → `#D9BE8A` → `#EBD9AE`, mortar `#6E5A44`.
- **Rules that cross systems** (CLAUDE.md) all apply. In particular: Cast Iron is made ONLY from iron ingots in the Blast Furnace (never ore, raw ore, crushed ore, dust or nuggets), so the ore cap and the "no infinite metal" rules are untouched; no new recipe turns metal into more metal; anything containing Cast Iron is Thermal-gated automatically (Cast Iron only comes from the Thermal-gated Blast Furnace), so list new Cast Iron items in `guide/systems/thermal.md`'s gate list only if they DON'T contain Cast Iron or the Thermal Mechanism.
- **Checks before reporting**: `./gradlew compileJava`, `python3 tools/check_assets.py`, and any generator you touched (rerun leaves `git status` clean). Commit on your branch.
- **Performance**: no per-tick world scans. Multiblocks validate on lazy ticks (every 10-20) and neighbour changes, cache the result. Temperatures update every `Temperature.UPDATE_INTERVAL` (10) ticks with `Temperature.step`. Bellows/hot-blast input is stored in a field when `onBellows`/`onHotBlast` is called and read on the target's own tick.

## Temperature (shared, `foundry/heat/`)

| Band | from (°C) | meaning |
|---|---|---|
| Cold | 0 | ambient 20 |
| Warm | 400 | |
| Hot | 800 | about Create's Heated |
| Blasting | 1100 | the new middle step: needs Bellows |
| White-hot | 1400 | about Superheated: needs a Hot Blast Stove |

Max 1700. `Temperature.step(current, target)` moves 5% of the gap per update heating, 3% cooling (at least 1). Goggles show `Temperature: 1234°C (Blasting)` and the target.

## Ids by stage

Everything is `createevenmorerecipes:`.

### F1 Materials (`foundry/materials/`, holder `FoundryMaterials`)
Items: `cast_iron_ingot`, `cast_iron_nugget`, `cast_iron_sheet`, `cast_iron_gear`, `cast_iron_flange`, `cast_iron_offcuts`, `fireclay_ball`, `firebrick`, `refractory_lining` (stack 16), `casting_sand`, `basic_slag`.
Blocks (+ block items): `cast_iron_sheet_block` (mirror `bronze_sheet_block`), `firebricks` (like vanilla bricks, hardness 2.5, pickaxe), `firebrick_stairs`, `firebrick_slab`, `firebrick_wall`, `compressed_firebricks` (hardness 4).
Tags: `c:ingots/cast_iron`, `c:nuggets/cast_iron`, `c:plates/cast_iron`, `c:gears/cast_iron` (and the parent `c:ingots`, `c:nuggets`, `c:plates`, `c:gears`), `c:flanges/cast_iron` + `c:flanges`, `c:storage_blocks/cast_iron_sheet`? NO: mirror exactly the tags `bronze_sheet_block` has. Block tags: `createevenmorerecipes:blast_furnace_shell` (`firebricks`), `createevenmorerecipes:compressed_blast_furnace_shell` (`compressed_firebricks`), `createevenmorerecipes:furnace_insulation` (empty list here; F4 adds `slag_wool`). Item tags: `createevenmorerecipes:blast_flux` (`minecraft:calcite`, `create:limestone`), `createevenmorerecipes:foundry_items` (all F1 items). `cast_iron_offcuts` and `cast_iron_gear`/`cast_iron_flange` go in `createevenmorerecipes:hardware_parts`.
Textures: `tools/foundry/gen_material_textures.py` (Cast Iron graphite recolours of the steel ones, procedural flange / compressed firebricks / refractory lining / casting sand, firebrick recolours of vanilla bricks).
Recipes (`recipe/<type>/foundry/`):
- `fireclay_ball`: `create:mixing` no heat: 2 `minecraft:clay_ball` + 1 `#c:sands` + 1 `#c:gravels` → 3 `fireclay_ball`.
- `firebrick`: `minecraft:smelting` and `minecraft:blasting` of `fireclay_ball` (xp 0.3, 200 / 100 ticks).
- `firebricks`: crafting 2x2 `firebrick` → 1; stairs (6 → 4), slab (3 → 6), wall (6 → 6), plus `stonecutting` from `firebricks` for each.
- `compressed_firebricks`: crafting 8 `firebricks` around 1 `#c:plates/steel` → 4. (Steel tier, like the Compressed Coke Oven bricks.)
- `refractory_lining`: crafting `FCF`/`BSB`/`FCF` where F = `firebrick`, C = `fireclay_ball`, B = `firebricks`, S = `#c:plates/cast_iron` → 2.
- `casting_sand`: `create:mixing` no heat: 4 `#c:sands` + 1 `minecraft:clay_ball` + 100 mB water → 4 `casting_sand`.
- `basic_slag`: `create:milling` 1 `createevenmorerecipes:slag` → 1 `basic_slag` + 50% 1 `basic_slag`, 100 ticks.
- Cast Iron: nugget ↔ ingot (9), `create:pressing` ingot → sheet, sheet block ↔ 9 sheets? MIRROR the bronze sheet block recipes exactly. `cast_iron_gear`: NO crafting recipe (the Sand Caster makes it). `cast_iron_flange`: crafting 2 `#c:plates/cast_iron` + 1 `#c:nuggets/iron` → 3 (shapeless). `cast_iron_offcuts`: no recipe here (F9a).
- There is deliberately NO smelting/mixing recipe that makes Cast Iron: only the Blast Furnace (F5).

### F2 Cast Iron fluid tier (`tiered_fluids/`)
`FluidTier.Material.CAST_IRON(3, Blocks.IRON_BLOCK, false)`; tiers APPENDED at the end of the enum: `CAST_IRON("cast_iron_", CAST_IRON, false)`, `COMPRESSED_CAST_IRON("compressed_cast_iron_", CAST_IRON, true)`. Ids are prefix + Create's names (`cast_iron_fluid_tank`, `cast_iron_steam_engine`, `cast_iron_fluid_pipe`, `cast_iron_encased_fluid_pipe`, `cast_iron_glass_fluid_pipe`, `cast_iron_mechanical_pump`, `cast_iron_smart_fluid_pipe`, `cast_iron_fluid_valve`, same with `compressed_cast_iron_`). Textures: graphite recolours of the Steel (and Compressed Steel) ones. Canister: `cast_iron_canister` (96 buckets).
**Chain is inserted**: Bronze block + cast iron sheet → Cast Iron; Cast Iron block + steel sheet → Steel (replaces Bronze block + steel sheet). Compressed: Compressed Bronze + cast iron sheet block → Compressed Cast Iron; Compressed Cast Iron + steel sheet block → Compressed Steel (replaces the bronze one). Bulk recipes `crafting/bulk_cast_iron_*` and the Steel bulk ones now take Cast Iron blocks. Required parts: the Cast Iron tank, valve, pump and steam engine also take 2 `#c:flanges/cast_iron` (pipes do not). Steel Canister now takes a Cast Iron Canister in place of a Bronze one if it takes the previous canister (follow the existing pattern).

### F3 Coke Firebox (`foundry/firebox/`, holder `Fireboxes`)
Block `coke_firebox`: reuses Create's `BlazeBurnerBlock.HEAT_LEVEL` (blockstate `blaze`: NONE / KINDLED / SEETHING only), so Basins read it, like the Lava Heater (`thermal/heater/`). `BoilerHeater.REGISTRY`: 1 when KINDLED, 2 when SEETHING. One fuel slot (`#c:coal_coke`; a `coke_block` counts as 9), hopper/funnel insertable, light 13 when lit.
- Burns only on demand, like the Lava Heater: `HeatDemand.required` for a Basin above, `HeatDemander.heatDemand()` for one of our machines above, or a boiler with engines above.
- KINDLED (Heated): 1 Coke per 2400 ticks of work.
- SEETHING (Superheated): only while the demand is SUPERHEATED AND a `BlastGrade.HOT` hot blast (a Fuel Gas Hot Blast Stove) reached it within `Temperature.AIR_TIMEOUT` ticks with strength ≥ 0.5; burns 1 Coke per 300 ticks. Implements `HotBlastTarget`. A WARM blast does nothing for the Firebox (it only makes it read "Needs hot blast" on goggles when Superheated is wanted).
- Goggles: heat, fuel count, burn time left, blast status. Recipe: crafting `FSF`/`FUF`/`FFF`, F = `firebricks`, S = `#c:plates/cast_iron`, U = `minecraft:furnace` → 1.

### F4 Decor, Skillet, Slag (`foundry/decor/`, holder `FoundryDecor`)
- `cast_iron_bars` (vanilla `IronBarsBlock`), `cast_iron_fence` (`FenceBlock`), `cast_iron_lamp_post` (a 4 px post, waterloggable; a lamp head on top when the block above is air; light 15; connects visually when stacked: blockstate `part` bottom/middle/top/single like the Distillation Segment's `shape`), `cast_iron_manhole_cover` (`TrapDoorBlock` with a BlockSetType that opens by hand, iron sounds), `cast_iron_radiator` (horizontal `facing`, a finned slab-thick block, `noOcclusion`, pure decor).
- `slag_wool` (wool-like block, WOOL sound, shears/hoe/axe? use `mineable/hoe` + flammable no), in block tag `createevenmorerecipes:furnace_insulation`.
- `cast_iron_skillet`: a `SwordItem` with a custom Tier: durability 640, attack damage total 7, attack speed -3.0 (so 1.0), extra knockback +1.0 (attribute modifier), repairs with `#c:ingots/cast_iron`; on a hit plays `SoundEvents.ANVIL_LAND` at volume 0.5 pitch 1.6.
- `basic_slag` behaves as bone meal (subclass `BoneMealItem`, also works in a Dispenser/Deployer like bone meal).
Recipes (`recipe/<type>/foundry/decor/`): bars 6 cast iron ingots (2 rows of 3) → 16; fence `ISI`/`ISI` (I ingot, S sheet) → 3; lamp post `L`/`I`/`I` (L `minecraft:lantern`) → 2; manhole cover 2x2 sheets → 1; radiator `SPS`/`SSS` (P `create:fluid_pipe`) → 2; skillet ` II`/` II`/`S  ` (S stick) → 1; `slag_wool`: `create:mixing` heated 4 `slag` + 1 `minecraft:string` → 2 `slag_wool`.

### F5 Blast Furnace (`foundry/blast_furnace/`, holder `BlastFurnaces`)
Blocks: `blast_furnace_controller`, `blast_furnace_tuyere`, `blast_furnace_tap`, `compressed_blast_furnace_controller` (tuyere and tap are shared by both sizes). Recipe type `createevenmorerecipes:blast_smelting` (dir `recipe/blast_smelting/`), JEI category `BlastSmeltingCategory`, Display Source `blast_furnace`, implements `TemperatureSource` (controller; tuyere and tap forward to it).
- **Structure** (copy `workshop/coke_oven/CokeOvenStructure`'s approach): normal = 3 wide x 3 deep x 4 tall shell of `#blast_furnace_shell` with a hollow 1x1x2 interior at layers 1-2; the controller is in the middle of the front face at layer 1 (FACING = where its door looks) and the shell extends behind it. Compressed = 5x5x6 of `#compressed_blast_furnace_shell` with a hollow 3x3x4 interior, controller at layer 1 front middle. Any shell position except edges/corners may instead be a Tuyere or a Tap (counted; tuyeres and taps only work when part of a formed furnace; each finds its controller through a cached position validated on use). Validated on lazy ticks (20) and neighbour changes.
- **Inventory** (controller): 3 input slots (ore? NO: whatever recipes take), 1 fuel slot (`#c:coal_coke`, coke block = 9), 4 output slots, a molten output tank (normal 2000 mB, compressed 16000) drained only through Taps (pipes on the Tap). Items in/out through the controller (and Taps for output items too). Empty-hand click takes outputs.
- **Temperature** target (°C), recomputed every update: no fuel burning → `AMBIENT`; coke burning → 950; Bellows: + 350 x min(sum of Bellows strengths on its Tuyeres, 2) / 2 (Bellows blow into Tuyeres; `BellowsTarget`); hot blast (a Stove blowing into a Tuyere; any grade) + 250 x strength; a HOT grade a further + 100 x strength; capped at `Temperature.MAX`. Fuel: 1 Coke per 1600 ticks while burning (burns while formed, has fuel and is not redstone-powered). **Insulation**: each block of `#furnace_insulation` touching the outside of the shell cuts fuel use by 3%, at most 45% (15 blocks); counted with the structure check, not per tick.
- **Recipes** (`BlastSmeltingRecipe`, Create processing JSON: 1-3 item ingredients, up to 4 item results with chances, at most 1 fluid result, `processing_time`, plus `min_temperature` (int, required)). Among matching recipes the HOTTEST one the furnace's temperature satisfies runs; else the first, which waits ("Too cold: needs 1400°C"). Progress only while temperature ≥ min. Compressed: speed x2 and up to 4 runs per cycle.
  - `cast_iron_ingot`: 3 `#c:ingots/iron` + 1 `#c:coal_coke` + 1 `#createevenmorerecipes:blast_flux` → 3 `cast_iron_ingot` + 50% 1 `slag`; min 1100; 400 ticks.
  - `cast_iron_from_blocks`: 1 `#c:storage_blocks/iron` + 3 `#c:coal_coke` + 3 flux → ... (3 ingredients max: use 1 iron block + 1 `coke_block` + 1 flux) → 9 `cast_iron_ingot` + 1 `slag`; min 1100; 2400 ticks. (Cost check: 9 iron + 9 coke + 1 flux; fine.)
  - `molten_cast_iron`: 3 `#c:ingots/iron` + 1 `#c:coal_coke` + 1 flux → 270 mB `molten_cast_iron` + 50% `slag`; min 1400 (needs a Stove); 400 ticks.
  - `cast_iron_remelt`: 1 `#c:ingots/cast_iron` → 90 mB `molten_cast_iron`; min 1250; 100 ticks.
  - `glass`: 4 `#c:sands` → 4 `minecraft:glass`; min 800; 80 ticks.
  - `firebrick`: 4 `fireclay_ball` → 4 `firebrick`; min 800; 80 ticks.
- Recipes: controller crafting `FFF`/`FTF`/`BUB`, F `firebricks`, T `createevenmorerecipes:thermal_mechanism`, B `#c:plates/bronze`, U `minecraft:blast_furnace` → 1; tuyere `FBF`/`P P`... use: shapeless 1 `firebricks` + 1 `#c:plates/bronze` + 1 `create:fluid_pipe` → 2 (fix to a shaped recipe if you prefer, same inputs); tap: shapeless 1 `firebricks` + 1 `#c:plates/bronze` + 1 `create:fluid_valve` → 1; compressed controller: `blast_furnace_controller` + 3 `#c:storage_blocks/steel_sheet`? (use whatever the Compressed Coke Oven controller uses for its 3 Steel Sheet Blocks) + `thermal_mechanism` + 2 `#c:gears/steel` + 2 `compressed_firebricks`.
- Goggles, Display Source (everything / temperature / status), comparator on the controller (output slots fill).

### F6 Hot Blast Stove (`foundry/stove/`, holder `HotBlastStoves`)
Block `hot_blast_stove` (a tall-looking 1-block stove; `FACING` = the side it blows out of, any of 6, placed facing away from the player's look like a Bellows target). Implements `BellowsTarget` (air in, any side but the front) and `TemperatureSource`. Fuel: 1 slot `#c:coal_coke` (WARM; 1 Coke per 800 ticks while blowing) and a 2000 mB fill-only tank: `coke_oven_gas` → WARM, `createevenmorerecipes:fuel_gas` → HOT, 10 mB per 20 ticks while blowing. Gas is used before Coke.
- Its own temperature: target 1200 while it burns, else ambient (`Temperature.step`). It blows only at ≥ 800: each tick, if Bellows air arrived within `AIR_TIMEOUT` and it has fuel, call `onHotBlast(min(air sum, 1), grade)` on the `HotBlastTarget` block entity in front (cached via the block in front; re-looked-up on neighbour change).
- Recipe: crafting `FSF`/`FTF`/`FPF`, F `firebricks`, S `#c:plates/cast_iron`, T `create:fluid_tank`, P `create:fluid_pipe` → 1.
- Goggles: temperature, fuel, grade, "Blowing into: <block>" or "Nothing to blow into".

### F7 Bessemer Converter (`foundry/bessemer/`, holder `BessemerConverters`)
Block `bessemer_converter` (a pear-shaped vessel on trunnions; renderer tips the vessel while pouring: a partial `bessemer_converter/vessel` rotated about the trunnion axis, Flywheel visual too). Recipe type `createevenmorerecipes:converting` (dir `recipe/converting/`), JEI `ConvertingCategory`. Implements `BellowsTarget`, `HotBlastTarget`, `TemperatureSource`.
- **Air**: Bellows on any of the 4 horizontal sides add their strength to `airThisTick`; a blow needs a summed air of at least 4.0 (four Bellows at 256 RPM) every tick. **Hot blast** from a Stove below (blowing up) within `AIR_TIMEOUT`, any grade. Temperature target: 1600 with both, 900 with air only, ambient otherwise; a blow needs ≥ 1500.
- **Tanks**: input 1800 mB fill-only (`molten_cast_iron` only), output 2160 mB drain-only. Pipes on top (input) and any face (output drain). 1 flux slot (`#blast_flux`), 2 output slots.
- **Lining**: durability 8 blows (NBT); at 0 it stops ("Needs relining"). Right-click with `refractory_lining` restores 8 and consumes 1 (only when below 8).
- **Recipe** `converting/steel`: 900 mB `molten_cast_iron` + 2 `#blast_flux` → 540 mB `createevenmorerecipes:molten_steel` + 1 `slag`; 600 ticks; progress only while air ≥ 4.0, hot blast present and ≥ 1500°C; when the air drops, progress decays 2 per tick. (2 Cast Iron per... 10 ingots of cast iron give 6 of steel: 0.6 Steel per iron, never better than the existing molten alloy route.)
- Recipe for the block: crafting `SLS`/`BTB`/`GHG`: S `cast_iron_sheet_block`, L `refractory_lining`, B `create:basin`, T `thermal_mechanism`, G `#c:gears/cast_iron`, H `create:fluid_tank` → 1.
- Goggles: temperature, air (x.x / 4.0), hot blast yes/no, lining n/8, tanks, progress.
- Molten Steel already casts into ingots/sheets with the ingot/sheet molds (`compacting/alloy/steel_cast_*`); nothing new needed there.

### F8 Sand Caster (`fabrication/sand_caster/`, holder `SandCasters`)
The Cast Iron tier of the Fabrication update (between the Extruder 2x and the Gear Hobber 2.25x): `sand_caster` on the Workshop machine base (like the Extruder), recipe type `createevenmorerecipes:sand_casting` (dir `recipe/sand_casting/`, owned by `tools/fabrication/gen_fabrication_recipes.py`: a new `Machine` table `SAND_CASTING` with ratio 2.1). Input: a 2000 mB fill-only molten tank + 1 slot of `casting_sand` (each cast uses 1) + item slots per the generator; needs Heated below (`implements HeatDemander`, so a Coke Firebox or Heat Exchanger burns for it). Casts `molten_cast_iron` into `cast_iron_gear` (the only source of Cast Iron Gears), `cast_iron_flange`, Create cogwheels and large cogwheels (with Andesite? follow the generator's Part model), `create:fluid_pipe`? NO (copper), `create:mechanical_pump`? no. Casts `molten_steel` into `steel_gear`, steel casings? Let the generator's Part model decide what is legal; rules: parts only, never an ingot/sheet/nugget/block at more than 1 per 90 mB, no Thermal-gated output, loop and 2.5x checks pass. JEI `SandCastingCategory`; Display Source `sand_caster`. Crafting: `thermal_mechanism` + `create:brass_casing` + 3 `cast_iron_sheet_block` + 2 `#c:gears/bronze` (the Extruder's layout).

### F9 Hardware, Casing, Dies (three branches)
- **F9a Hardware** (`hardware/`): Cast Iron is brittle: Trip Hammer hammering of `#c:ingots/cast_iron` and `#c:plates/cast_iron` gives `cast_iron_offcuts` (never a forged part); offcuts follow the Offcut pattern of the Fabrication generator (compacting back at a loss). New Machine Upgrade kind `FLYWHEEL`: item `flywheel_upgrade` (stack 16): when the machine's speed drops to 0 it keeps working at its last speed for 100 ticks, recharging after 200 ticks of running; recipe `create:flywheel` + 4 `#c:plates/cast_iron` + 2 `#c:bushings/bronze`? (use the real bushing tag) shaped. Cast iron parts in the hardware generator's tables (alternatives using `cast_iron_flange` for pipes/pumps if within the 1.5x cap). "Used in" tooltips pick the new parts up through `hardware_parts`.
- **F9b Casing** (`foundry/casing/`, holder `CastIronCasing`): `cast_iron_casing` (connected texture, like `steel_casing`; copy its whole pattern incl. encased variants and `EncasingRegistry`): `cast_iron_encased_shaft`, `cast_iron_encased_cogwheel`, `cast_iron_encased_large_cogwheel`, plus whatever else `steel_casing` has. Recipe: `create:item_application` of `#c:plates/cast_iron` on `#minecraft:logs`? mirror exactly how `steel_casing` is made, with cast iron sheets.
- **F9c Dies, Hob, Mesh**: Stamping Dies get a material: `cast_iron_plate_die`, `cast_iron_frame_die`, `cast_iron_shell_die`, `cast_iron_rail_die` (768 uses; the die's FAMILY decides the recipe, so a recipe naming `plate_die` also matches `cast_iron_plate_die`: change the matching to family, not item); `cast_iron_hob` (1280 uses, between Bronze 768 and Steel 2048); `cast_iron_mesh` for the Kinetic Sifter between `bronze_mesh` and `steel_mesh` (read the Sifter section of `workshop.md` and `tools/workshop/gen_sifter_recipes.py`; nugget-only rules hold).

### F10 Pyrometer (`foundry/pyrometer/`, holder `Pyrometers`)
`pyrometer`: a plate on any face of a block whose block entity implements `TemperatureSource` (pops off without one), like the Boiler Monitor (`thermal/monitor/`). Goggles (temperature, band, target), comparator = temperature x 15 / `Temperature.MAX`, Display Source `pyrometer` (temperature / band / both). Recipe: shapeless `#c:plates/cast_iron` + `create:electron_tube` + `minecraft:quartz` → 1.

### F11 Coke Oven Gas (`workshop/coke_oven/`, `tools/workshop/gen_coke_oven.py`)
`CokingRecipe` takes up to 2 fluid results; the Coke Oven gets a second drain-only output tank (tank 2; 2000 mB, Compressed 16000) for the second fluid. Coking `coal` → + 100 mB `coke_oven_gas`; `coal_block` → + 900; `charcoal`/`logs` unchanged. `coke_oven_gas` is a `BurnerFluidFuel` (100 mB = 300 ticks), in the fluid tag `createevenmorerecipes:flare_fuels`, and the Stove's WARM gas (F6 already accepts it by id).

### F12 Integration (after all merges)
Advancements `advancement/foundry/` (root "Foundry" = obtain any `#foundry_items`; Blast Furnace formed, Blasting, White-hot, first Cast Iron, Firebox Superheated, Bessemer blow, relining, Sand Caster, full Cast Iron tank set, Skillet kill), JEI info pages (`compat/jei/FoundryInfo`), Ponder scenes (Blast Furnace, Hot Blast Stove + Firebox, Bessemer Converter, Sand Caster, Pyrometer), `progression.md` (new Stage 2.5), `thermal.md` gate list, CLAUDE.md table + "What this is", `fluids-and-metals.md`, version 1.0.34.
