# Redstone Synthesis update

A very long processing line that makes **renewable redstone** from red rock, spread over the whole progression (Frontier -> Thermal -> Foundry -> Industry -> Kinetic). It is a **ladder**: every intermediate on the ladder can be cashed out into redstone, and each step further up pays more per grit, so a player can stop at any tier. Package `redstone/` (holder `RedstoneSynthesis`, client `redstone/client/RedstoneSynthesisClient`). Advancement root `redstone/root`. Item tag `createevenmorerecipes:redstone_synthesis_items` (obtain any = root). Keep this file up to date when changing the system.

Status: spec written. R0 (foundation) built; R4 (Charge Infuser) built.

**R0a (built)**: `redstone/RedstoneSynthesis` registers the 19 items (static fields named like the ids, upper case; `FoilItem` for the three charged lattices), the 7 fluids (`CINNABAR_SLURRY`, `QUICKSILVER`, `REFINED_QUICKSILVER`, `SPENT_QUICKSILVER`, `MOLTEN_AMALGAM`, `CHARGE_DISTILLATE`, `RED_VAPOR`, each an `OreProcessing.Slurry`) and the five recipe types as `WorkshopRecipeType` fields `RETORTING`, `QUICKSILVER_REFINING`, `AMALGAMATING`, `CHARGE_INFUSING`, `STABILIZING` (`getType()` / `getSerializer()` / `getId()`). Recipe classes in `redstone/recipe/`: `RetortingRecipe` + `RetortingParams` (`minTemperature()`, `fluidResult()`, 1-9 item ingredients, 1-2 results total, at most 1 fluid), `QuicksilverRefiningRecipe` (`fluidInput()`, `fluidResult()`, `heat()`), `AmalgamatingRecipe` (1-4 item ingredients, `fluidInput()`), `ChargeInfusingRecipe` + `ChargeInfusingParams` (`minSpeed()`, default 128), `StabilizingRecipe` (1 item, 1-2 fluids, 1 item + at most 1 fluid result); each has `time()`. Red Vapor is a Blaze Burner fuel like Fuel Gas: 100 mB = 800 ticks (`RedstoneSynthesis.commonSetup`). `RedstoneSynthesisClient` tints the six slurries (the molten one is drawn by `OreProcessingClient`). Hooks: `CreateEvenMoreRecipes` (`init`, `commonSetup`, `tabItems`) and `CreateEvenMoreRecipesClient`. Items go in the Create base tab in ladder order.

R0b (built): `tools/redstone/gen_redstone_assets.py` writes the 19 item textures (`textures/item/redstone/`, recoloured vanilla / mod textures plus a few hand-drawn pixel maps) and `models/item/<id>.json`. Fluids need no textures: slurry / molten / gas fluids (including `red_vapor`, a slurry like `fuel_gas`) use the shared tinted textures.

R0d (built): lang block (37 keys: 19 items, 7 fluids, 9 cash-out tooltips, advancement title and description under `advancements.createevenmorerecipes.redstone.root.*`, matching the Foundry root), `redstone_synthesis_items` item tag, `c:dusts/sulfur`, `quicksilvers` fluid tag, Red Vapor in `flare_fuels`, advancement `redstone/root` (icon `red_rock_grit`).
R0c (built): `tools/redstone/gen_redstone_recipes.py` writes 38 recipes (jaw_crushing 3, kiln_firing 2, splashing 2, drying 1, milling 2, mixing 5, centrifuging 1, flotation 1, retorting 1, quicksilver_refining 2, amalgamating 1, distilling 1, chilling 1, autoclaving 1, cutting 1, charge_infusing 1, charging 1, stabilizing 1, crushing 1, compacting 8, crafting 1) plus the 7 wet `red_rock_grit` sifting recipes (one per mesh) from `tools/workshop/gen_sifter_recipes.py`. L11 is step 22; L1-L10 are `cash_out_l<n>_*`. It checks ge balance, ladder values, the 2.5 cap, no loops (Spent Quicksilver is the allowed wearing catalyst), no metal outputs and scans the datapack for unknown recipes using line ids (sifting `red_rock_grit_*` and `recipe/*/redstone_decor/` are allowed). Only `crafting/redstone/byproduct/` is owned in crafting; machine crafting recipes may go in `crafting/redstone/` but must be allow-listed in the script if they use line ids. Distilling uses `levels` [5, 8] (superheated, not ultra). Sifter wet time = 80 x mesh factor, 100 mB water.

**R4 (built)**: the Charge Infuser, see its section below.

The existing gem line (`redstone_ore_chunk` -> `rough_redstone`, see `ore-refining.md`) is untouched; this line is separate and starts from rock, not ore.

## Charge Infuser (R4)

Package `redstone/infuser/`: `ChargeInfusers` (holder: `INFUSER` machine = block, item, BE type through `WorkshopMachines.register`; `commonSetup` gives 32 SU/RPM and the Workshop Display Source (status / progress / contents); `registerCapabilities`; `tabItems`), `ChargeInfuserBlock` (extends `WorkshopMachineBlock`; horizontal `axis` property: the shaft runs through it sideways, placement lines up with a neighbouring shaft or runs left to right; `working` boolean for the glow; comparator = progress 0-15), `ChargeInfuserBlockEntity` (extends `WorkshopMachineBlockEntity<ChargeInfusingRecipe>`), `client/ChargeInfuserClient` (partials `armature`, `armature_x`, `armature_z`; a `KineticBlockEntityRenderer` picks the X or Z partial because Create's kinetic transform only spins a model about its axis, the Flywheel visual `SingleAxisRotatingVisual.of(ARMATURE)` turns the Y-authored partial itself). JEI `compat/jei/ChargeInfusingCategory` (arrow, machine, "Needs N RPM"; one line in `CreateEvenMoreRecipesJEI`).

Numbers: stress 32 SU/RPM; layout `MachineLayout.items(1, 1)` (one input slot of up to 64, one output slot, one run per cycle); a recipe's `processing_time` is its length in ticks at 128 RPM, so progress per tick is |RPM| / 128 x lubrication x upgrades x `speedFactor` (the base counts at 16 RPM, so `processingTime` is `time x 8`). Needs the recipe's `min_speed` (`requiredRpm()`, a new overridable on `WorkshopMachineBlockEntity` used by the state, tick, goggles and Display Source; default the layout's `minRpm`): below it the state is `TOO_SLOW` ("Too slow: needs N RPM") and nothing progresses. The line's only recipe (faceted -> charged lattice) is 200 ticks at 128 RPM, 100 at 256. Output full: stalls with the progress kept. Items go in from the top and the sides, out from below (`itemHandler(Direction)`: side `null` sees everything); belts and funnels work, a Mechanical Arm point was not registered (the sided handlers would not suit it).

Tiering (R11): the protected BE constructor takes `compressed`, a `MachineLayout` (slots, `maxRuns` = batch size) and `speedFactor`; the block has a protected `compressed` constructor. Stress comes from the block's registered impact (x8 when compressed).

Assets: `tools/redstone/gen_charge_infuser.py` (textures `textures/block/charge_infuser/{pole,winding,glow}.png`, models `block/charge_infuser/{block,block_working,armature,armature_x,armature_z,item}`, blockstate, item model, loot table; the casing is the Steel Casing texture). `block_working` has the emissive arc faces (`neoforge_data` light 15, cutout). Crafting recipe `recipe/crafting/redstone/machines/charge_infuser.json` (Steel Casing, Kinetic Mechanism, 2 Thermal Mechanisms, 2 Copper Wire, Redstone Block, 2 Shafts; Thermal-gated). Lang block at the end of `en_us.json` (name, description, speed line, JEI title and "Needs %s RPM").

Testing: a temporary game test (deleted again; 2 tests passed): a Creative Motor facing the infuser's shaft at 256 RPM turns 2 faceted lattices into charged ones (output below), at 64 RPM nothing is produced in 450 ticks, the state is `TOO_SLOW` and the progress 0; items go in from the top and are refused from below, nothing can be taken from the top. Not looked at in a client: the body, working glow and armature models, the rotor's alignment on a Z shaft without Flywheel, the sparks.

## Rules (every stage follows these)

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

### Hardware (R8)
`red_alloy_ingot` (Red Alloy Ingot; mixing heated 1 `#c:ingots/copper` + 4 `minecraft:redstone` -> 1; tags `c:ingots/red_alloy`), `red_alloy_sheet` (pressing), `red_alloy_wire` (Red Alloy Wire; through the Hardware / Fabrication generators: Trip Hammer and Coil Winder, like `copper_wire`). Nothing turns Red Alloy back into copper. Used in new hardware alternative recipes (1.5x cap, `tools/hardware/gen_hardware_recipes.py`) for Redstone Links, Logistics Node / Filter, Advanced Redstone Link and the Network tier's signal blocks.

### Gadgets (R9)
- `mercury_tilt_switch` (Mercury Tilt Switch): emits 0-15 from its tilt: the angle between the block's up vector and world up, 0-90 degrees -> 0-15. On a Sable sub-level the angle includes the sub-level's rotation through `SableCompat`; otherwise it comes from its `FACING` (UP 0, sideways 15, DOWN 15). Recipe uses Spent Quicksilver (Spout-filled glass vial, or crafting with a Refined Quicksilver filled item: the stage decides; keep it cheap).
- `capacitor_bank` (Capacitor Bank): counts rising edges at its back (max 64 stored); a signal on a side discharges one 2-tick pulse every 4 ticks out the front per stored charge; comparator = stored x 15 / 64. Uses `charged_redstone_lattice`.
- `signal_amplifier` (Signal Amplifier): a diode; an input >= its threshold (scroll value 1-15, default 1) outputs 15 at the front, no delay beyond 1 tick. Uses `supercharged_redstone_lattice`.

### Decor (R10, `tools/redstone/gen_redstone_decor.py`)
`cinnabar_block` (9 `purified_cinnabar`, and back: storage, no ge change), `polished_cinnabar` + `_stairs` / `_slab` / `_wall` (stonecutting from `cinnabar_block`), `vermilion_bricks` + `_stairs` / `_slab` / `_wall` (crafting 4 bricks + 1 `vermilion_powder` -> 4), `red_silt_bricks` + `_stairs` / `_slab` / `_wall` (4 `red_silt_brick`), `sulfur_block` (9 `sulfur` and back), and **Charged Redstone Lamps** `charged_redstone_lamp_<t>` for t in `andesite`, `copper`, `brass`, `bronze`, `cast_iron`, `steel` (a `RedstoneLampBlock`, light 15, frame of that material, crafted from 4 of its plate / alloy + 1 `charged_redstone_lattice` -> 4).

### Quartz tie-in (R14, after the Quartz update merges)
`charged_redstone_lattice` becomes an end-stage input of Rose Quartz, plus a cheaper `create:electron_tube` route. Spec written when Quartz is on main.

## Stages

- **R0 foundation** (parallel): R0a Java (items, fluids, recipe types, holder, tags in code), R0b assets (`tools/redstone/gen_redstone_assets.py`: item textures and models), R0c recipes (`tools/redstone/gen_redstone_recipes.py` + the sifter generator entry + checks), R0d lang, tags, item tag, advancement root.
- **R1-R5** the machines (each with its JEI category, goggles, assets script, lang block); **R8** Red Alloy; **R9** gadgets; **R10** decor; **R13** advancements (parallel after R0).
- **R11** Compressed / Parallel / Routed tiers; **R12** Ponder (after R1-R5).
- **R14** Quartz tie-in; final integration (CLAUDE.md row, progression.md, version).
