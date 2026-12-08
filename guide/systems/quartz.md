# Quartz update

Ten quartz types, each with an early, a mid and an end-game stage, plus the Crystal Growth Chamber, budding blocks, Tuning Crystals, decor and the Dispatch Core. Package `quartz/` (holder `Quartz`, client `quartz/client/QuartzClient`). Advancement root `quartz/root`. Keep this file up to date when changing the system. Status: Q0 (foundation) built and merged on `quartz-update`: items, budding blocks, fluids, `crystal_growing` type, 89 generated recipes, assets, lang, tags, advancements, CRYSTAL upgrade slot (effects are Q3) and fan boosters. Datapack load checked on the game-test server (all recipes, loot tables and advancements load; a budding block grows to clusters) and the client loads with no asset errors; not checked by eye. The fan booster +1 is untested in game. Q5 (Smoky) built (see its section below); Q1-Q4 and Q6-Q16 not started here.

## The quartz types (`QuartzType` enum)

Every type climbs the same ladder: **infused** (Mixer and friends, early) -> **polished** (Bulk Sanding or sandpaper) -> **tube** (component that gates its blocks) -> **grown** (Crystal Growth Chamber, mid) -> **flawless** (Ultra Growth Chamber, end) -> **budding** block (crafted from a flawless crystal, regrows the infused quartz).

All ids are `createevenmorerecipes:` unless they start with `create:`. `<p>` is the bud/cluster prefix.

| Type | Infused | Polished | Tube (lang name) | Grown | Flawless | Budding | `<p>` | Decor block (Q2) | Colour |
|---|---|---|---|---|---|---|---|---|---|
| ROSE | `create:rose_quartz` | `create:polished_rose_quartz` | `create:electron_tube` | `grown_rose_quartz` | `flawless_rose_quartz` | `budding_rose_quartz` | `rose_quartz` | `create:rose_quartz_block` | `0xE07A95` |
| SMOKY | `smoky_quartz` | `polished_smoky_quartz` | `smoky_tube` (Thermionic Tube) | `grown_smoky_quartz` | `flawless_smoky_quartz` | `budding_smoky_quartz` | `smoky_quartz` | `smoky_quartz_block` | `0x5E524B` |
| FROST | `frost_quartz` | `polished_frost_quartz` | `frost_tube` (Cryo Tube) | `grown_frost_quartz` | `flawless_frost_quartz` | `budding_frost_quartz` | `frost_quartz` | `frost_quartz_block` | `0x9FDDF0` |
| CITRINE | `citrine` | `polished_citrine` | `citrine_tube` (Light Tube) | `grown_citrine` | `flawless_citrine` | `budding_citrine` | `citrine` | `citrine_block` | `0xF0B83C` |
| STORM | `storm_quartz` | `polished_storm_quartz` | `storm_tube` (Spark Tube) | `grown_storm_quartz` | `flawless_storm_quartz` | `budding_storm_quartz` | `storm_quartz` | `storm_quartz_block` | `0x6C8FE0` |
| ENDER | `ender_quartz` | `polished_ender_quartz` | `ender_tube` (Resonant Tube) | `grown_ender_quartz` | `flawless_ender_quartz` | `budding_ender_quartz` | `ender_quartz` | `ender_quartz_block` | `0x2A9D86` |
| VERDANT | `verdant_quartz` | `polished_verdant_quartz` | `verdant_tube` (Growth Tube) | `grown_verdant_quartz` | `flawless_verdant_quartz` | `budding_verdant_quartz` | `verdant_quartz` | `verdant_quartz_block` | `0x6DBE45` |
| EMBER | `ember_quartz` (exists, Blazesteel) | `polished_ember_quartz` | `ember_tube` (Ember Tube) | `grown_ember_quartz` | `flawless_ember_quartz` | `budding_ember_quartz` | `ember_quartz` | `ember_quartz_block` | `0xE2622B` |
| ONYX | `black_onyx` | `polished_black_onyx` | `onyx_tube` (Damper Tube) | `grown_black_onyx` | `flawless_black_onyx` | `budding_black_onyx` | `black_onyx` | `black_onyx_block` | `0x2A2530` |
| PRISMATIC | `prismatic_quartz` | `polished_prismatic_quartz` | `prismatic_tube` (Prismatic Tube) | `grown_prismatic_quartz` | `flawless_prismatic_quartz` | `budding_prismatic_quartz` | `prismatic_quartz` | `prismatic_quartz_block` | rainbow (hue-cycled textures; tint `0xE8E0F0`) |

Plain Nether Quartz gets a budding block only: `budding_nether_quartz`, `<p>` = `nether_quartz`, drops `minecraft:quartz`.

Each `<p>` has four growth blocks: `small_<p>_bud`, `medium_<p>_bud`, `large_<p>_bud`, `<p>_cluster` (11 x 4 = 44 blocks, plus 11 budding blocks).

Other Q0 items and fluids:
- `cinder_quartz` (Cinder Quartz): the early Ember step.
- Fluid `quartz_solution` (Quartz Solution; `OreProcessing.slurry`, tint `0xFFE9E4F0`, not hot): the Growth Chamber's feed.
- Fluid `molten_quartz` (Molten Quartz; `OreProcessing.molten`, tint `0xFFFFF4E0`): for Fused Quartz (Q15).
- Fluid tag `createevenmorerecipes:crystal_growth_solutions`: `quartz_solution` and the gem line's `quartz_slurry`.

## Budding blocks and buds (Q0)

- `BuddingQuartzBlock`: copies vanilla budding amethyst's growth (on random tick, 1 in 5 chance, pick a random direction, grow small -> medium -> large -> cluster into air or water, keeping `facing` and `waterlogged`), using its own type's bud chain. Properties copied from `Blocks.BUDDING_AMETHYST` but **drops itself** (it is crafted) and `PushReaction.BLOCK`, map colour per type.
- Buds and clusters: vanilla `AmethystClusterBlock` with vanilla sizes (cluster 7/3, large 5/3, medium 4/3, small 3/4) and the vanilla amethyst properties (light 1/2/4/5), map colour per type.
- Loot: budding -> itself. Buds -> themselves with Silk Touch only. Cluster -> itself with Silk Touch; else 4 of its infused quartz with a `#minecraft:cluster_max_harvestables` tool (Fortune `ore_drops`), else 2 (explosion decay), like `minecraft:blocks/amethyst_cluster`.
- Render: buds and clusters use `minecraft:block/cross` with `"render_type": "minecraft:cutout"`; blockstate rotates on `facing` like vanilla `amethyst_cluster`.

## Recipe type `crystal_growing` (Q0)

`quartz/growth/CrystalGrowingRecipe` (Create processing recipe, own params like `AutoclaveParams`: optional `"ultra": true`). 1-2 item ingredients, exactly 1 fluid ingredient, 1-2 item results, `processing_time`, `heat_requirement`. The machine is Q1. Non-ultra recipes run in any Growth Chamber; ultra ones only on Ultra heat.

## Recipes (Q0, ALL generated by `tools/quartz/gen_quartz_recipes.py`, under `recipe/<type>/quartz/`)

Quartz below means `#c:gems/quartz`.
- **Infusion:**
  - Smoky: Mixer, heated, 2 quartz + `#minecraft:coals` -> 2; 2 quartz + `coke` -> 3.
  - Frost: Mixer, no heat, 2 quartz + 4 snowballs + 1 ice -> 2; Bulk Freezing (`createevenmorerecipes:freezing`) 1 quartz -> 1.
  - Citrine: Mixer, heated, 2 quartz + 2 glowstone dust -> 2.
  - Storm: Storm Collector `charging`, `minecraft:quartz_block`, charge 500 -> 4.
  - Ender: Mixer, superheated, 2 quartz + 1 ender pearl -> 2.
  - Verdant: Mixer, no heat, 2 quartz + 2 bone meal + 1 moss block + 250 mB water -> 2.
  - Cinder Quartz: Mixer, heated, 2 quartz + 1 `cinder_dust` -> 2. Ember Quartz (second route): compacting, heated, 2 `cinder_quartz` + 100 mB `molten_blaze` -> 2 `ember_quartz`.
  - Black Onyx: Create Bulk Haunting (`create:haunting`), 1 quartz -> 1.
  - Prismatic: Mechanical Crafter 3x3, one each of the nine other polished quartzes (rose, smoky, frost, citrine, storm, ender, verdant, ember, onyx) -> 3.
- **Polishing:** each of the nine non-rose infused -> its polished, both `create:sandpaper_polishing` and `createevenmorerecipes:sanding` (Bulk Sanding). Rose already has both.
- **Tubes:** shaped `P` over `S` -> 1 (P = polished, S = sheet: `#c:plates/iron` for smoky, frost, citrine, storm, verdant, onyx; `#c:plates/brass` ender; `#c:plates/steel` ember; `#c:plates/blazesteel` prismatic). Hardware alternative (`crafting/quartz/alt/`): shapeless S + 2 P + `copper_wire` + 2 `iron_nails` -> 2 (mirrors `crafting/hardware/alt/electron_tube`).
- **Quartz Solution:** Mixer, heated, 2 quartz + 1000 mB water -> 1000 mB `quartz_solution`.
- **Molten Quartz:** Steel Crucible (`crucible_smelting`), superheated, 100 ticks: `minecraft:quartz_block` -> 250 mB; 4 quartz -> 250 mB.
- **Growing:** `crystal_growing/quartz/grown_<x>`: 1 polished + 250 mB `#crystal_growth_solutions`, heated, 200 ticks -> 2 grown. `flawless_<x>`: 1 grown + 500 mB, `ultra`, 400 ticks -> 1 flawless. All ten types.
- **Budding:** shaped `QPQ`/`PFP`/`QPQ` (Q = `minecraft:quartz_block`, P = polished, F = flawless) -> 1. Nether: P = `minecraft:quartz`, F = `flawless_rough_quartz`.
- **Tuning Crystals:** shaped `SPS`/`PGP`/`SPS` (S = `#c:plates/brass`, P = polished, G = grown) -> 1.

### Recipes generator

`python3 tools/quartz/gen_quartz_recipes.py` owns `recipe/{mixing,compacting,charging,freezing,haunting,sanding,sandpaper_polishing,mechanical_crafting,crafting,crucible_smelting,crystal_growing}/quartz/` (tubes and budding blocks in `crafting/quartz/`, hardware tubes in `crafting/quartz/alt/`, Tuning Crystals in `crafting/quartz/tuning/`) and `tags/fluid/crystal_growth_solutions.json`. It deletes those dirs and rewrites them (a rerun leaves `git status` clean), then checks the Rules below over every `recipe/**/*.json` in the repo and exits 1 on a violation. 89 recipes: mixing 8, crafting 36, crystal_growing 20, sanding 9, sandpaper_polishing 9, crucible_smelting 2, and one each of charging, compacting, freezing, haunting, mechanical_crafting. The fluid-tag ingredient is `{"type": "neoforge:tag", "tag": "createevenmorerecipes:crystal_growth_solutions", "amount": N}` (same shape as Create's `data/create/recipe/mixing/tea.json`). Growth recipes: grown has `heat_requirement: heated`, flawless has only `"ultra": true`. The second Ember Quartz route is `compacting/quartz/ember_quartz`; the Blazesteel update's `compacting/blazesteel/ember_quartz` stays. Rule (b) treats the ladder as infused < polished < grown < flawless of one type (`flawless_rough_quartz` is the gem line's, not a rung).

## Tuning Crystals (Q0 items and slot, Q3 effects)

New `MachineUpgradeItem.Kind.CRYSTAL` with its **own slots**: 1, 2 on a Compressed machine, never shared with the other kinds; two copies of the same crystal are refused. Items (stack 16), with `CrystalEffect`:

| Item | Lang | Effect (Q3) |
|---|---|---|
| `rose_tuning_crystal` | Signal Tuning Crystal | a redstone signal pauses the machine; comparator reads progress 0-15 |
| `smoky_tuning_crystal` | Heat-Hold Tuning Crystal | keeps the last heat level for 10 s after the heater drops |
| `frost_tuning_crystal` | Coolant Tuning Crystal | lubricant on this machine lasts 2x |
| `ender_tuning_crystal` | Ender Tuning Crystal | outputs go to a paired Ender Receptacle within 64 blocks (Q9) |
| `verdant_tuning_crystal` | Verdant Tuning Crystal | +25% chance on chanced outputs, only for recipes with no metal output |
| `onyx_tuning_crystal` | Silent Tuning Crystal | no sound, no particles |
| `prismatic_tuning_crystal` | Prismatic Tuning Crystal | Signal + Heat-Hold + Coolant + Silent |

## Fan boosters (Q0)

Block tags `createevenmorerecipes:fan_boosters/freezing` (`frost_quartz_block`) and `fan_boosters/growing` (`verdant_quartz_block`), entries `"required": false` until Q2 adds the blocks. A booster touching any catalyst block of a segment of that type adds +1 to that segment's processing multiplier (Growing keeps its half rule on the total). Worked out when the air current is rebuilt, not every tick.

## Rules (checked by `gen_quartz_recipes.py`, exit 1)

- No quartz ever gives metal: no recipe under `recipe/**/quartz/` has an ingot, nugget, raw, crushed, dust, ore, concentrate or slurry-of-metal result.
- Nothing turns an infused, polished, grown or flawless quartz back into Nether Quartz (`minecraft:quartz`, `#c:gems/quartz`) or into a lower step of its ladder.
- No bud or cluster id appears in any recipe (they are loot-only); in particular none goes into `recipe/cutting/gem/` (the gem line's saw).
- Ultra stays Extreme-Blaze-Burner-only; nothing here makes heat.

## Assets (Q0, generated by `tools/quartz/gen_quartz_assets.py`)

Never hand-edit; edit the script and rerun (a rerun leaves `git status` clean). 383 files:
- **Item textures** in `textures/item/quartz/<id>.png` plus `models/item/<id>.json` (`item/generated`): 8 infused (vanilla `item/quartz` recoloured), `cinder_quartz` (quartz with dark red / orange cinder flecks), 9 polished (Create's `polished_rose_quartz` recoloured), 9 tubes (Create's `electron_tube`, only the rose-coloured bulb pixels recoloured), 10 grown (recoloured amethyst shard), 10 flawless (brighter, brightest pixels white, a star sparkle top-left) and the 7 Tuning Crystals (a drawn brass frame holding a crystal in the type colour). The existing `ember_quartz` texture and Create's Rose items are not touched.
- **Blocks** in `textures/block/quartz/<id>.png`: 11 budding blocks (vanilla `budding_amethyst`; model `cube_all`, blockstate `""`, item model parents the block model) and 44 buds / clusters (vanilla amethyst textures; model `minecraft:block/cross` with `cutout`; blockstate keyed on `facing` only with vanilla `amethyst_cluster`'s x/y rotations; item model copied from the vanilla bud / cluster item model with `layer0` = the block texture).
- **Loot** in `loot_table/blocks/<id>.json`: budding drops itself (`survives_explosion`); buds and clusters are the vanilla amethyst loot tables with our ids (buds Silk Touch only, cluster as in the Budding blocks section), the shard replaced by the type's infused item (Rose `create:rose_quartz`, Nether `minecraft:quartz`).
- **Look**: luminance of the source (stretched to its own min/max) mapped onto a ramp (dark -> type colour at 0.72 -> near-white). Onyx stays dark with a faint purple sheen, Prismatic hue-cycles along the image diagonal, Nether Quartz uses the vanilla quartz palette. Pixels picked for flecks / sparkles come from a hash, never random.

## Code (Q0a)

Package `quartz/`:
- `QuartzType`: the enum (ROSE ... PRISMATIC, NETHER) with the ids of the table, colour (`colour()` / `argb()`), vanilla `MapColor`, and `registersInfused()` / `registersPolished()` / `registersTube()` (false for Create's Rose items and `Blazesteel.EMBER_QUARTZ`). NETHER has no ladder (`hasLadder()` false): its infused and polished are `minecraft:quartz`, its flawless is `flawless_rough_quartz`, no tube / grown.
- `BudStage`: SMALL / MEDIUM / LARGE / CLUSTER with vanilla height, offset and light, and `blockId(type)`.
- `Quartz`: the holder, loaded by `Quartz.init()` (one line in the mod constructor). Registers `cinder_quartz`, the new infused / polished / tube / grown / flawless items, 11 `BuddingQuartzBlock`s and 44 vanilla `AmethystClusterBlock` buds (all with block items), the fluids `quartz_solution` (`OreProcessing.slurry`) and `molten_quartz` (`OreProcessing.molten`). Lookups: `infused(type)` / `polished(type)` / `tube(type)` return the `Item` (Create's and Ember's included), `grown`, `flawless`, `budding`, `bud(type, stage)` and their `*Item` variants, `allBlocks()`, `tabItems()` (hooked into Create's base tab).
- `BuddingQuartzBlock`: extends `AmethystBlock`; vanilla growth on its type's chain; `PushReaction.BLOCK`; drops itself through its loot table.
- `growth/CrystalGrowing` (the `WorkshopRecipeType` `crystal_growing`), `CrystalGrowingRecipe` (1-2 items in, 1 fluid in, 1-2 items out, `heat()`, `heatSatisfied(AutoclaveHeat)`, `matches(IItemHandler, FluidStack)`, `consume`), `CrystalGrowingParams` (the `"ultra"` flag). The Autoclave's `AutoclaveHeat` is reused for heat.
- `client/QuartzClient` (one line in `CreateEvenMoreRecipesClient`): tints Quartz Solution with the slurry textures. Molten Quartz is drawn by `OreProcessingClient` through `OreProcessing.allMolten()`.

Block ids use the `<p>` prefix of the table: `small_<p>_bud`, `medium_<p>_bud`, `large_<p>_bud`, `<p>_cluster`, `budding_*`.

## Code (Q0b)

- **Slot.** `MachineUpgradeItem.Kind.CRYSTAL`; `hardware/upgrade/CrystalEffect` (SIGNAL, HEAT_HOLD, COOLANT, ENDER, VERDANT, SILENT, PRISMATIC; `provides(other)`: PRISMATIC provides itself, SIGNAL, HEAT_HOLD, COOLANT and SILENT); `hardware/upgrade/TuningCrystalItem` (a `MachineUpgradeItem` with speed and stress 1, stack 16, `effect()`). Holder `quartz/tuning/TuningCrystals` (own `DeferredRegister.Items`; `init` / `register` / `tabItems` are hooked into `Hardware.init` / `register` / `tabItems`, right next to the Machine Upgrades, so `CreateEvenMoreRecipes.java` is untouched).
- **`MachineUpgradeState.check`.** Crystals count only against `crystalCapacity()` (1, or 2 if the machine `isCompressed()`) and are refused (DUPLICATE) only when the same crystal item is already fitted; every other kind counts only against `capacity()` with the old one-per-kind rule, ignoring crystals. The refusal messages are the existing `createevenmorerecipes.upgrade.full` / `.duplicate`. `removeLast`, `drops` and NBT (`Upgrades` list of item ids) take crystals along unchanged (removal is last-in-first-out across all kinds).
- **`MachineUpgradeState.hasEffect(CrystalEffect)`** loops over the stored list (at most 4 entries): a fitted Prismatic crystal answers true for SIGNAL, HEAT_HOLD, COOLANT and SILENT. Effects are Q3's; cache the result in a machine field until `onUpgradesChanged()` if you call it every tick.
- **Goggles:** `createevenmorerecipes.upgrade.goggles.crystal` with the crystal's item name as the argument. **JEI:** `HardwareJEI` adds an info page per crystal, key `createevenmorerecipes.info.hardware.upgrade.crystal`.
- **Not gated by tag.** Fitting is `instanceof MachineUpgradeItem`, so `#createevenmorerecipes:machine_upgrades` (listing the seven older upgrades) was left alone; the crystals are not in `HardwarePonderTags.HARDWARE_ITEMS` (no Ponder scene yet).
- **Fan boosters.** Tags `data/createevenmorerecipes/tags/block/fan_boosters/{freezing,growing}.json` (`required: false`). `mixin/AirCurrentBoosterMixin` (own mixin on `AirCurrent`, registered after `AirCurrentNozzleMixin`) keeps a `FanBoosters.Scan` per air current, rebuilt on `rebuild` RETURN: `quartz/boost/FanBoosters.scan` samples `getTypeAt` at every whole offset 0..limit, groups equal neighbours into segments, and for each Freezing / Growing segment looks at its catalyst blocks (`FanProcessingType.getAt == the segment's type`; block `i` is offset `i` when pushing and `i - 1` when pulling) for a tagged block on any of the six faces. The result is a `boolean[]` per offset (nothing allocated when no segment is boosted, `Scan.EMPTY`). Per tick, two `@WrapOperation`s only do an array read: `tickAffectedEntities` around `getTypeAt(F)` (entity offset: `ceil` when pushing, `floor` when pulling, which is what `getTypeAt` compares against) and `tickAffectedHandlers` around `handleProcessingOnAllItems` (belt / depot distance - 1, the offset Create uses for handlers). They set `FanBoosters.active` to the boosted type (or null); `FanProcessingMixin.steps` adds `FanBoosters.bonusFor(type)` (1 only when the type being processed is the selected one) to `FanBoost.current()` before Growing's half rule. `tick` HEAD and RETURN clear `active`. A booster placed or removed is picked up at the next rebuild (every `fanBlockCheckRate` ticks, or on a block update). Nozzle outlets (`NozzleAirCurrent extends AirCurrent`) get it for free.
- Not boosted: Growing's block growth (`GrowingBlocks`) and baby growth, Freezing's `affectEntity`, the Flotation Cell (they read `FanBoost.current()`).


## Stage spec Q1-Q15 (fixed ids and numbers; each stage appends its own "built" section below when done)

Common to every stage: own holder class, one-line hooks in shared files, its creative tab hook right after `Quartz.tabItems()`, one contiguous lang block, hand-written recipes in `recipe/<type>/quartz_machines/` (NEVER `recipe/<type>/quartz/`, which `gen_quartz_recipes.py` wipes), assets from a rerunnable `tools/quartz/gen_<stage>.py`. Recipes for Thermal-gated items contain a Thermal Mechanism (`createevenmorerecipes:thermal_mechanism`) or an already gated input. No per-tick world scans.

### Q1 Crystal Growth Chamber
- Blocks `crystal_growth_chamber`, `compressed_crystal_growth_chamber`, `parallel_crystal_growth_chamber`. Workshop machine base (so Machine Upgrades, Tuning Crystals and Lubrication apply), runs `crystal_growing` recipes, sits on a heater and reads heat like the Autoclave (`AutoclaveHeat`); `ultra` recipes only on Ultra heat.
- Base: 4 SU/RPM, 1 seed slot, 4 output slots, 2000 mB fill-only tank (`#crystal_growth_solutions` fluids only). Compressed: x2 speed, 8000 mB, follows the Compressed rule of `guide/systems/compressed.md` (Steel-graded, Thermal-gated). Parallel: three lanes, follows the Parallel Coil Winder pattern (`guide/systems/parallel.md`, `guide/systems/hardware.md`).
- Renderer: fluid box + the seed item scaling up with progress (base on `GalvanizingVatClient.VatRenderer`). JEI category `crystal_growing` (title key exists), catalysts the three chambers.
- Base recipe: shaped ` T `/`GMG`/`BCB` (T `create:electron_tube`, G `#c:glass_blocks`, M `create:precision_mechanism`, B `#c:plates/brass`, C `create:fluid_tank`).

### Q2 Decor (`tools/quartz/gen_quartz_decor.py` + holder `quartz/decor/QuartzDecor`)
For each base B in smoky_quartz, frost_quartz, citrine, storm_quartz, ender_quartz, verdant_quartz, ember_quartz, black_onyx, prismatic_quartz: `B_block`, `B_bricks`, `B_tiles`, `small_B_tiles`, `B_pillar` (rotated pillar), `B_lamp` (redstone lamp, light 15 when lit), `B_stairs`, `B_slab`, `B_wall` (of the block), `B_brick_stairs`, `B_brick_slab`, `B_brick_wall`, `B_tile_stairs`, `B_tile_slab` (14 x 9 = 126). Rose (Create's block exists): `rose_quartz_bricks`, `rose_quartz_pillar`, `rose_quartz_stairs`, `rose_quartz_slab`, `rose_quartz_wall`, `rose_quartz_brick_stairs`, `rose_quartz_brick_slab`, `rose_quartz_brick_wall` (8). Recipes in `recipe/{crafting,stonecutting}/quartz_decor/`: 4 infused -> 1 block, block -> 4 infused (shapeless), 2x2 blocks -> 4 bricks, 2x2 polished -> 4 tiles, stonecut block -> bricks / pillar, tiles -> small tiles, 2 blocks stacked -> 2 pillars, lamp ` P `/`PGP`/` P ` (P polished, G glowstone dust) -> 1, vanilla stair/slab/wall shapes + stonecutting. Prismatic textures hue-cycle. `frost_quartz_block` and `verdant_quartz_block` are the fan boosters (tags exist).

### Q3 Tuning Crystal effects (in the Workshop machine base)
SIGNAL: a redstone signal at the machine pauses progress; comparator output = progress x 15. HEAT_HOLD: the machine keeps its last satisfied heat level for 200 ticks after the heater drops. COOLANT: lubricant applied to the machine lasts 2x. VERDANT: x1.25 chance (cap 1.0) on chanced outputs, only on organic machines (Composter Drum, Honey Extractor, Seed Oil Press, Mechanical Loom, Debarker, Tanning Vat) and never when any output is in `c:ingots`, `c:nuggets`, `c:raw_materials`, `c:dusts` or `c:plates`. SILENT: the machine plays no sounds and spawns no particles. ENDER is Q9.

### Q4 Rose
- `quartz_oscillator` (early): redstone clock whose period (2-1200 ticks, Create scroll value) is locked to world time: it pulses for 1 tick when `gameTime % period == 0`, so every oscillator with the same period stays in sync. Recipe ` T `/`RQR`/`SSS` (T electron tube, R redstone, Q polished rose quartz, S smooth stone).
- `quartz_sequencer` (end): 16 steps, each with an output strength 0-15 set in a GUI; a rising redstone edge on its back advances one step; outputs the current step's strength on its front; comparator reads the step index. Recipe `TFT`/`TMT`/`BCB` (F `flawless_rose_quartz`, T electron tube, M `create:precision_mechanism`, B `#c:plates/brass`, C `create:brass_casing`).

### Q5 Smoky
- `heat_sight_glass` (early): a thin plate placed on a Blaze Burner, any heater of this mod, or a Basin (reads the heater under it); blockstate `heat` none/smouldering/kindled/seething/ultra, comparator 0/4/8/12/15, refresh every 10 ticks (copy the Pyrometer's stateless pattern). Recipe shapeless `polished_smoky_quartz` + `#c:glass_panes` + `#c:nuggets/iron`.
- `thermocouple` (mid, Foundry): placed against any `TemperatureSource`, shaft out of its back; generates 32 RPM with capacity `temperature / 1700 x 128` SU per RPM (max 4096 SU), 0 when cold; reads the host every 20 ticks. Recipe `PTP`/`CMC`/`PSP` (P `#c:plates/cast_iron`, T `smoky_tube`, M thermal mechanism, C `createevenmorerecipes:cast_iron_casing`, S `create:shaft`).
- `quartz_refractory_lining` (end): a Bessemer Refractory Lining that lasts 4x the existing one. Recipe `FSF`/`GLG`/`FGF` (F `createevenmorerecipes:firebrick`, S `flawless_smoky_quartz`, G `grown_smoky_quartz`, L the existing Refractory Lining) -> 1.

### Q6 Frost
- `compressed_cryo_chiller` (end): the Compressed tier of the Cryo Chiller per `guide/systems/compressed.md` (Steel-graded, Thermal-gated), plus a `flawless_frost_quartz` in its recipe. Early is the booster block (Q2), mid the Coolant crystal (Q3).

### Q7a Citrine
- `photocell` (early): outputs the light level (max of block and sky light, sky darkened at night) at its front face as redstone 0-15; a scroll value threshold (0-15): below it, output 0. Updated every 20 ticks. Recipe shapeless `polished_citrine` + `minecraft:daylight_detector` + `create:electron_tube`.
- `solar_concentrator` (mid, Thermal-gated): a heater like the Lava Heater (Create `HEAT_LEVEL` on itself, Boiler heat 1). Kindled while it is day, not raining, and at least 2 of the 4 blocks beside it have sky light 15; checked every 40 ticks. Recipe `CTC`/`PMP`/`PBP` (C `polished_citrine`, T `citrine_tube`, P `#c:plates/bronze`, M thermal mechanism, B `minecraft:blast_furnace`).
- `citrine_lens` item: right-click an Infrastructure Floodlight to fit it (stored on the block entity, dropped when broken); while lit, the floodlight places `minecraft:light` (level 15) in air every 4 blocks along its facing up to 32 blocks, and removes them when it goes off or is broken (update only on state change). Recipe ` P `/`PGP`/` P ` (P `polished_citrine`, G `#c:glass_panes`).

### Q7b Solar Tower (end)
- `solar_receiver`: a heater block (Create `HEAT_LEVEL`) for the basin or boiler on top of it. `heliostat`: a mirror within 16 blocks horizontally, lower than the receiver, with open sky; it links to the nearest receiver and reports every 40 ticks. Receiver: day and no rain; 4+ heliostats -> Kindled (Boiler heat 1), 8+ -> Seething (Boiler heat 2). Never Ultra. Heliostat renderer turns the mirror toward the sun and the receiver.
- Recipes: heliostat `GGG`/`PCP`/` S ` (G `#c:glass_panes`, P `polished_citrine`, C `citrine_tube`, S `#c:plates/steel`) -> 2; receiver `CFC`/`TMT`/`SKS` (F `flawless_citrine`, C `citrine_tube`, T `#c:plates/steel`, M thermal mechanism, S `#c:plates/steel`, K `createevenmorerecipes:steel_casing`).

### Q8 Storm
- `piezo_generator` (early): sits under the block a Mechanical Press works on (press two blocks above). Each completed press strike makes it generate 32 RPM at 8 SU/RPM (256 SU) for 60 ticks (copy the Treadwheel's grace window; read the press BE, no mixin). Recipe `PSP`/`QCQ`/`PSP` (P `#c:plates/copper`, S `polished_storm_quartz`, Q `#c:plates/iron`, C `create:andesite_casing`).
- `tesla_coil` (mid, Kinetic tier): kinetic, 8 SU/RPM, needs 64 RPM; every 20 ticks zaps up to 3 hostile mobs within 8 blocks for 4 damage (lightning particles + sound). Recipe ` T `/`WTW`/`SKS` (T `storm_tube`, W `createevenmorerecipes:copper_wire`, S `#c:plates/steel`, K the Kinetic Mechanism).
- `storm_engine` (end): draws 1 charge every 10 ticks from Storm Collectors touching it and generates 64 RPM at 256 SU/RPM (16384 SU) while it has charge. Recipe `SFS`/`TMT`/`SCS` (F `flawless_storm_quartz`, T `storm_tube`, M Kinetic Mechanism, S `#c:plates/steel`, C `createevenmorerecipes:steel_casing`).

### Q9 Ender (after Q3)
- `ender_lens` (early): right-click an Item Vacuum to fit (+2 range, dropped when broken). Recipe ` P `/`PGP`/` P ` (P `polished_ender_quartz`, G `#c:glass_panes`).
- `ender_amplifier` (mid): right-click a Kinetic tier wireless receiver to fit: its range becomes 1024 (from `WirelessNetwork.RANGE` 256). Recipe `ETE` (E `polished_ender_quartz`, T `ender_tube`).
- `ender_receptacle` (mid): 9-slot output-only inventory. The ENDER crystal: right-click a receptacle with an `ender_tuning_crystal` to bind it (data component with the position and dimension); a machine with it fitted sends its outputs to that receptacle if within 64 blocks and loaded, else keeps them. Recipe `PEP`/`ECE`/`PEP` (P `polished_ender_quartz`, E `ender_tube`, C `minecraft:ender_chest`) -> 1.
- `ender_relay` (end): Redstone-Link-style two ghost frequency slots; a relay facing an inventory or tank is a sender if powered by redstone, else a receiver; senders move up to 16 items and 1000 mB per 10 ticks to receivers on the same frequency in the same dimension (any distance, loaded). Kinetic, 16 SU/RPM, needs 32 RPM. Recipe `PFP`/`TMT`/`PCP` (F `flawless_ender_quartz`, T `ender_tube`, M `createevenmorerecipes:prismatic_mechanism`, P `#c:plates/blazesteel`, C `create:brass_casing`).

### Q10 Verdant
- `growth_crystal` (early): every 40 ticks gives 4 random ticks to random crops, saplings, stems or budding quartz blocks within 3 blocks horizontally and 1 vertically. Recipe ` P `/`PVP`/`BBB` (P `polished_verdant_quartz`, V `verdant_tube`, B `minecraft:bone_block`).
- `verdant_nozzle` (mid): right-click an Irrigation Sprinkler to fit: radius cap 7 -> 9, +4 random ticks per pass. Recipe shapeless `verdant_tube` + `polished_verdant_quartz` + `#c:plates/copper`.
- Greenhouse (end): `greenhouse_controller` scans every 100 ticks an enclosed room in front of it, up to 9x9 floor and 6 high, walled by solid blocks and roofed by `#c:glass_blocks`. Valid, powered (16 SU/RPM, needs 64 RPM) and fed water (1000 mB tank, 10 mB per pass): every 20 ticks it gives 16 random ticks to plants inside and harvests crops at max age into its 27-slot inventory (drops via loot, replant by setting age 0). Trees only grow faster. Recipe `GFG`/`TMT`/`CKC` (F `flawless_verdant_quartz`, G `#c:glass_blocks`, T `verdant_tube`, M thermal mechanism, C `#c:plates/brass`, K `create:brass_casing`).

### Q11 Ember (after Q3; the Blaze Burner mixin is written by Opus)
- `ember_lining` (mid): right-click a Create Blaze Burner to fit (data attachment, dropped when broken): its solid fuel lasts 2x. The stage exposes `EmberLining.isLined(BlazeBurnerBlockEntity)`; Opus adds the mixin. Recipe `PFP` (P `polished_ember_quartz`, F `createevenmorerecipes:firebrick`).
- `ember_core` (end): right-click an Extreme Blaze Burner to fit: its fuel use while Ultra is halved. It is still the only Ultra source. Recipe `TFT`/`FBF`/`TFT` (F `flawless_ember_quartz`, T `ember_tube`, B `createevenmorerecipes:blazesteel_sheet_block`) -> 1.

### Q12 Onyx
- `sound_dampener` (early): client side, sounds in `SoundSource.BLOCKS` within 8 blocks of a loaded dampener play at 10% volume. Recipe `WWW`/`WOW`/`WCW` (W `#minecraft:wool`, O `polished_black_onyx`, C `create:andesite_casing`) -> 2.
- `onyx_ward` (mid): no natural or spawner-free hostile (`MobCategory.MONSTER`) spawns within 16 blocks of a loaded ward (server-side registry per level; spawners and spawn eggs still work). Recipe ` O `/`OTO`/`SSS` (O `polished_black_onyx`, T `onyx_tube`, S `minecraft:polished_blackstone`).
- `null_field_generator` (end): kinetic, 32 SU/RPM, needs 64 RPM; explosions centred within 24 blocks break no blocks (entities still take damage). Positions through `SableCompat`. Recipe `OFO`/`TMT`/`OCO` (F `flawless_black_onyx`, O `minecraft:crying_obsidian`, T `onyx_tube`, M thermal mechanism, C `createevenmorerecipes:steel_casing`).

### Q13 Prismatic
- `prism` (early, item): Glassworks recipe 4 glass + 1 quartz -> 1 (add to `tools/frontier/gen_glassworks_recipes.py`, exempt from the 1.5x check as it has no vanilla equivalent). `prism_lamp` (block): lit when powered (light 15); while lit it cycles 7 colours, one per second (blockstate `color` 0-6, tinted). Recipe ` P `/`PGP`/` P ` (P `prism`, G `minecraft:glowstone`).
- `prismatic_mechanism` (end, item + `incomplete_prismatic_mechanism`): sequenced assembly on `createevenmorerecipes:network_mechanism`: deploy `flawless_prismatic_quartz`, deploy `prismatic_tube`, fill 250 mB `molten_quartz`, press; 2 loops.

### Q14 Dispatch Core (Network tier)
`dispatch_core`, tuned to a logistics network like the Production Port. Up to 18 stock goals (item + target count) in a GUI. Every 100 ticks: for each goal below target, pick an idle Production Port on the network whose product is that item (fewest open orders first) and let it run; if an ingredient is short and another port makes it, plan that first (up to 3 levels); never order an ingredient not in stock ("Missing: X"); a port whose goal is met is paused. Display Source `dispatch_core` (each goal's status). Uses `network/port/ProductionPorts`. Recipe `BMB`/`PNP`/`BCB` (B `#c:plates/blazesteel`, M `prismatic_mechanism`, P `create:precision_mechanism`, N `createevenmorerecipes:network_monitor`, C `create:brass_casing`).

### Q15 Fused Quartz and extras
- `fused_quartz_glass` and `fused_quartz_glass_pane`: clear glass, blast resistance 600. Glassworks recipes (in `gen_glassworks_recipes.py`, exempt): 250 mB `molten_quartz` + 1 `#c:sands` -> 2 glass; panes by vanilla crafting (6 -> 16).
- Armor trim materials for all ten quartz types (`trim_material/<type>.json`, `minecraft:trim_materials` item tag, colour palettes and the armor trim atlas permutations), using each type's infused item.
- `quartz_sandpaper`: a Create sandpaper with 4x durability. Recipe shapeless `create:sand_paper` + `minecraft:paper` + 2 `#c:gems/quartz` -> 1.
- `crystal_chimes`: hanging block; rings (amethyst chime sound) when an Encased Fan's air current passes through it (checked every 20 ticks against fans within 12 blocks); comparator 15 while ringing. Recipe `S`/`Q`/`Q` (S `minecraft:chain`, Q `#createevenmorerecipes:quartz/polished`).

## Q2 Decor assets (built)

`python3 tools/quartz/gen_quartz_decor.py` (Pillow; imports the ramps and `recolour` of `gen_quartz_assets.py`) writes everything but Java, lang and tags for the 126 + 8 decor blocks of "Q2 Decor": 84 textures in `textures/block/quartz_decor/` (that dir and both recipe dirs are wiped on each run; models, blockstates and loot tables are rewritten in place), models, blockstates, item models and loot tables. A rerun leaves `git status` clean.
- Textures per base `B`: `B_side` / `B_top` (Create's `palettes/rose_quartz_side` / `_top`), `B_bricks`, `B_pillar`, `B_pillar_top` (vanilla `quartz_bricks` / `quartz_pillar` / `_top`), `B_tiles`, `small_B_tiles` (Create's tile textures), `B_lamp`, `B_lamp_on` (Create's `rose_quartz_lamp` / `_powered`, the lit one lifted 0.35 brighter). All recoloured onto the type ramp (Onyx dark purple, Prismatic hue-cycled). Rose only has bricks and pillar (recoloured onto the palette of Create's rose block); its stairs / slab / wall use Create's own side / top textures and its double slab shows `create:block/rose_quartz_block`.
- Models: `B_block` is a `cube_column` (blockstate `""`, so it works whether the Java block is plain or an axis block), `B_pillar` has `axis` variants plus a `_horizontal` model, `B_lamp` has `lit` false / true (`B_lamp` / `B_lamp_on`), stairs / slab / wall use the vanilla parents; the double slab shows the cube of its base; double-slab loot drops 2.
- Recipes (`recipe/crafting/quartz_decor/`): 4 infused -> block, block -> 4 infused (shapeless, `<infused>_from_<B>_block`), 2x2 block -> 4 bricks, 2x2 polished -> 4 tiles, 2 stacked blocks -> 2 pillars, lamp ` P `/`PGP`/` P ` (G glowstone dust), vanilla stair (6 -> 4), slab (3 -> 6) and wall (6 -> 6) shapes for block, bricks and tiles (no tile wall). Rose has none of the block, tile or lamp recipes (Create's) and no block -> 4 rose quartz; its bricks, pillar and stairs set are crafted from `create:rose_quartz_block`.
- Stonecutting (`recipe/stonecutting/quartz_decor/`): block -> stairs 1, slab 2, wall 1, bricks 1, pillar 1, brick stairs 1 / slab 2 / wall 1; bricks -> brick stairs / slab / wall; tiles -> small tiles 1, tile stairs 1, tile slab 2; polished -> tiles 1, small tiles 1, tile stairs 1, tile slab 2 (the last two groups are additions to the spec).
- Checked: `gen_quartz_recipes.py` passes (0 violations), `check_assets.py` 0 errors (134 lang warnings until the Java / lang stage merges). Not checked in game.
## Q6 Frost (built)

`compressed_cryo_chiller`: the Compressed tier of the Cryo Chiller (`industry/chiller/`, see `guide/systems/industry.md`). It is the Chiller's own classes with the Compressed flag, so nothing is duplicated: `ChillerBlock(props, compressed)` picks the block entity type from `isCompressed()`, `ChillerBlockEntity(type, pos, state, compressed)` uses `COMPRESSED_LAYOUT = LAYOUT.compressed()` (2 inputs, 18 outputs, 32000 mB input and output tanks, 16 runs per cycle; 2x speed and 8x stress = 32 SU/RPM from the flag; 2 Machine Upgrade / Tuning Crystal slots from `MachineUpgradeState`). Same `chilling` recipes as the Chiller.
- Holder `quartz/frost/FrostMachines` (`COMPRESSED_CHILLER` Machine on `WorkshopMachines.register`, Mechanical Arm point, `init`, `commonSetup` = stress + `Workshop.MACHINE_DISPLAY_SOURCE`, `registerCapabilities`, `tabItems`) and `quartz/frost/client/FrostClient` (its own `SpinningPartRenderer` partial `compressed_cryo_chiller/impeller`, renderer + Flywheel visual). One-line `// Q6 Frost` hooks in `CreateEvenMoreRecipes` (init, commonSetup, registerCapabilities, creative tab right after `Quartz.tabItems()`) and `CreateEvenMoreRecipesClient`.
- Recipe `recipe/crafting/quartz_machines/compressed_cryo_chiller.json`: `GMG`/`SXS`/`SQS` (G `#c:gears/steel`, M `thermal_mechanism`, S `steel_sheet_block`, X `cryo_chiller`, Q `flawless_frost_quartz`): Steel-graded and Thermal-gated per the Compressed rule.
- Listed wherever the Cryo Chiller is: a catalyst of `ChillingCategory`, a JEI info page (`IndustryInfo`, `createevenmorerecipes.info.industry.compressed_cryo_chiller`), the Industry Ponder scene `hardened_steel` and its tag, `tags/item/industry_items`, `mineable/pickaxe`, the `industry/cryo_chiller` advancement (either block satisfies it), the Hold-Shift tooltip keys `block.createevenmorerecipes.compressed_cryo_chiller.tooltip.*`. Lang is one block at the end of `en_us.json`.
- Assets: `tools/quartz/gen_compressed_chiller.py` (textures `textures/block/compressed_cryo_chiller/{casing,vessel,blade}` as recolours of the Cryo Chiller's: dark copper frame like the other Compressed machines, deeper frost-tinted ice; child models of `block/cryo_chiller/{block,impeller,item}`, blockstate, item model, loot table); a rerun leaves `git status` clean.
- Not checked in game (look of the recolour, the spinning impeller).
## Q13 Prismatic (built)

Package `quartz/prismatic/` (holder `Prismatic`, client `client/PrismaticClient`); hooks: `Prismatic.init()` after `QuartzDecor.init()` and `Prismatic.tabItems()` right after `Quartz.tabItems()` in `CreateEvenMoreRecipes`, `PrismaticClient.init` in `CreateEvenMoreRecipesClient`. Not checked in game.
- **`prism`** (item): Glassworks recipe `recipe/glassblowing/glass_quartz_to_prism.json` (4 glass + 1 `minecraft:quartz` -> 1, heated, 80 ticks), written by `tools/frontier/gen_glassworks_recipes.py`; it sits in that script's `EXEMPT` dict (no vanilla equivalent), the 1.5x check is unchanged. See `guide/systems/frontier.md`.
- **`prism_lamp`** (`PrismLampBlock`, properties `lit` and `color` 0-6, light 15 when lit, copy of the redstone lamp). Powered: `lit` on and one scheduled tick; each tick (every 20) while still powered the colour advances `(color + 1) % 7` and the next tick is scheduled; if the power is gone the tick turns it off. `neighborChanged` also switches it off at once (no 4-tick delay: a pending tick would be deduplicated anyway). An unlit lamp has no scheduled tick of its own (at most one stale tick fires and returns). `onPlace` schedules the tick when placed lit.
- **Tint: one block colour handler, not seven models.** `PrismaticClient` answers tint index 0 with `Prismatic.TINTS[color]` (red, orange, yellow, green, cyan, blue, violet). The blockstate is multipart on `lit` only: `lit=false` -> `block/prism_lamp` (dim, untinted), `lit=true` -> `block/prism_lamp_on` (near-white texture, `tintindex 0` on every face). The item shows the unlit model. Recipe `recipe/crafting/quartz_machines/prism_lamp.json` (` P `/`PGP`/` P `, P `prism`, G `minecraft:glowstone`). Tag `mineable/pickaxe`.
- **`prismatic_mechanism`** + `incomplete_prismatic_mechanism` (`SequencedAssemblyItem`, stack 1, not in the creative tab): `recipe/sequenced_assembly/quartz_machines/prismatic_mechanism.json`, base `createevenmorerecipes:network_mechanism`, 2 loops of deploy `flawless_prismatic_quartz`, deploy `prismatic_tube`, fill 250 mB `molten_quartz`, press. Leftover chances as the Network Mechanism's: 8% Network Mechanism, 5% Prismatic Tube, 4% Flawless Prismatic Quartz.
- **Assets**: `python3 tools/quartz/gen_prismatic.py` writes the Prism (drawn), the lamp textures (vanilla redstone lamp as greyscale), the two mechanism textures (the Network Mechanism's with the hue cycled along the diagonal), the models, the blockstate and the loot table; a rerun leaves `git status` clean. Lang: one block at the end of `en_us.json`.
- **Numbers quoted in lang**: 7 colours, one per second (`PrismLampBlock.STEP_TICKS` = 20, `Prismatic.COLORS` = 7).
## Q7b Solar Tower (built)

Package `quartz/citrine/tower/` (holder `SolarTower`, hooks: `SolarTower.init()` / `register(modEventBus)` after `Quartz.init()`, `SolarTower.tabItems()` after `Quartz.tabItems()`, `SolarTowerClient.init(modEventBus)` after `QuartzClient.init`). Blocks and BE types go into the shared registers (`CreateEvenMoreRecipes.BLOCKS` / `ITEMS` / `BLOCK_ENTITY_TYPES`) like the Lava Heater.
- **`solar_receiver`** (`SolarReceiverBlock` + `SolarReceiverBlockEntity`, a `SmartBlockEntity`, lazy tick 20): Create's `BlazeBurnerBlock.HEAT_LEVEL` is NONE / KINDLED / SEETHING, never Ultra, set only on a change. `keeps a Long2LongOpenHashMap` heliostat position -> last report time; heliostats reported in the last 100 ticks count. Day (`isDay`, sky-light dimension) and not raining: 4+ Kindled, 8+ Seething. After a load it waits 60 ticks (`gracePassed`, set before `super.initialize()`, whose last act is a lazyTick) so heliostats can report before the heat drops. `BoilerHeater.REGISTRY` (registered in a `FMLCommonSetupEvent` listener added by `SolarTower.register`): Kindled 1, Seething 2, else `NO_HEAT`. Light 9 / 13. Goggles: heliostat count (with the 4 / 8 thresholds), heat, a hint when 4+ heliostats but no sun.
- **Registry, no block scans:** a static `WeakHashMap<Level, Long2ObjectOpenHashMap<SolarReceiverBlockEntity>>` of loaded receivers (server side, filled in `initialize`, emptied in `onChunkUnloaded`, removed ones purged lazily). `SolarReceiverBlockEntity.at(level, pos)` is the cached-link check; `find(level, from)` is the search: nearest receiver with `y` above the heliostat and horizontal distance <= 16 (squared compare, ties no problem).
- **`heliostat`** (`HeliostatBlock` + `HeliostatBlockEntity`, lazy tick 40, shape 12x13x12 px): `canSeeSky(pos.above())`; keeps `receiver` (persisted) and only searches again when `at()` no longer finds it; if the sky is open and a receiver exists it reports and is `working`. `receiver` and `working` are synced (`notifyUpdate` only on a change). Goggles: working / no receiver / sky blocked.
- **Renderer** (`client/HeliostatRenderer`, a plain BER on `SafeBlockEntityRenderer`, no Flywheel visual; render box inflated by 0.5): the mirror partial (`models/block/heliostat/mirror.json`, `SolarTowerClient.MIRROR`, a `PartialModel` created in the static holder initialised from the client constructor) is turned about (0.5, 11.5/16, 0.5) with `Quaternionf.rotationTo(up, n)`, `n` = normalised sum of the sun direction `(-sin a, cos a, 0)`, `a = getTimeOfDay * 2 pi`, and the direction to the receiver's top. Flat when idle, with no receiver, or with the sun under the horizon (`sun.y < 0.05`).
- **Sable:** receiver and heliostat positions are only compared with each other in the same frame (a heliostat on a plot cannot see a receiver in the world: the coordinates are millions of blocks apart), so `SableCompat` is not used. Not handled: the sun direction on a rotated sub-level (the mirror aims in the unrotated frame).
- **Recipes** (`recipe/crafting/quartz_machines/`, hand-written): `heliostat.json` (2), `solar_receiver.json` (Thermal-gated through the Thermal Mechanism). **Assets:** `python3 tools/quartz/gen_solar_tower.py` writes the mirror (vanilla iron + glass rim, silver-blue), receiver tops (vanilla daylight detector top recoloured off / kindled / seething), receiver sides (this mod's `steel_casing` with three vent slits), models, blockstates (`blaze=` keys: smouldering shows off, fading shows kindled, as the Lava Heater) and loot; a rerun leaves `git status` clean. Lang: one contiguous block at the end of `en_us.json`; both blocks are in `mineable/pickaxe`.
- Not checked by eye: the mirror's tilt direction and the textures.
## Q5 Smoky (built)

Package `quartz/smoky/`, holder `SmokyQuartz` (one-line hooks: `init` after `Quartz.init()`, `commonSetup` after `Lubrication.commonSetup()`, `tabItems` right after `Quartz.tabItems()` in `CreateEvenMoreRecipes`; `SmokyClient.init(modEventBus)` after `QuartzClient.init` in `CreateEvenMoreRecipesClient`). Not run in a client; compile, `check_assets.py` (0 errors) and `gen_quartz_recipes.py` pass.

- **`heat_sight_glass`** (`HeatSightGlassBlock` is a `DirectionalBlock` + `IBE`, BE `HeatSightGlassBlockEntity` is a `SmartBlockEntity`, copy of the Pyrometer's pattern): FACING is the way it sticks out. Placement needs the block behind to have Create's `BlazeBurnerBlock.HEAT_LEVEL` (Blaze Burner, Extreme Blaze Burner, Lava Heater, Coke Firebox, Friction Heater, ...) or to be a Basin (then the block under the Basin is read); it pops off through `updateShape` when that stops being true. Heat is read through `AutoclaveHeat.of` (so the Extreme Blaze Burner's `ULTRA` flag counts). Blockstate `heat` IntegerProperty 0-4 = none, smouldering (Create's SMOULDERING and FADING), kindled, seething, ultra. Every 10 ticks (server) it sets `heat` (`UPDATE_CLIENTS`) when it changed and updates comparators; comparator reads the state: 0 / 4 / 8 / 12 / 15 (`HeatSightGlassBlock.SIGNAL`); light 0 / 1 / 3 / 6 / 9 (`LIGHT`); faces of levels 1-4 are emissive in the models. Goggles show "Heat: Kindled" etc. No renderer.
- **`thermocouple`** (`ThermocoupleBlock` extends `DirectionalKineticBlock`, BE `ThermocoupleBlockEntity` extends `GeneratingKineticBlockEntity`; registered with `WorkshopMachines.register`): FACING is the way it looks (towards the host), the shaft is on the opposite face (`hasShaftTowards`). Placement needs a `TemperatureSource` block entity at the clicked block or any adjacent side (like the Pyrometer); it does NOT pop off when the host goes (it just generates 0). Generates `RPM` 32 with capacity `capacityFor(temperature)` SU per RPM = `temperature x 128 / 1700` rounded (1 to 128; 4096 SU max), and 0 while the source's band is Cold (below `Temperature.WARM`). Re-reads the host every 20 ticks and calls `updateGeneratedRotation` + `sendData` only when the capacity changed (NBT `Capacity`, `Temperature`). `BlockStressValues.CAPACITIES` is registered at 128 (its maximum) and `RPM` as `GeneratedRpm(32, true)` in `SmokyQuartz.commonSetup`. Client: `SmokyClient` registers `BackShaftRenderer` (fallback) and `BackShaftRenderer.visual()` (Flywheel) for its BE type.
- **`quartz_refractory_lining`**: a `foundry/bessemer/RefractoryLiningItem` with 32 blows (4x). The Refractory Lining itself became a `RefractoryLiningItem` with 8 blows (`FoundryMaterials.REFRACTORY_LINING`); the Bessemer Converter takes any of them (see `guide/systems/foundry.md`, Lining). `BessemerConverters.LINING_ITEM` is now unused.
- **Recipes** (hand-written, `recipe/crafting/quartz_machines/`): `heat_sight_glass` shapeless polished smoky + `#c:glass_panes` + `#c:nuggets/iron`; `thermocouple` `PTP`/`CMC`/`PSP` (Thermal Mechanism inside, so Thermal-gated like the other Cast Iron machines); `quartz_refractory_lining` `FSF`/`GLG`/`FGF`.
- **Assets**: `python3 tools/quartz/gen_smoky_blocks.py` (Heat Sight Glass: 5 front textures, `heat_sight_glass_<level>` models, blockstate, item model and texture; Thermocouple: front and side textures built on the Cast Iron casing, back is `cast_iron_casing_opening`, one model rotated by the blockstate; Quartz Refractory Lining: the Refractory Lining recoloured with the smoky ramp). Lang block at the end of `en_us.json` (names, tooltips, goggle keys `createevenmorerecipes.heat_sight_glass.*` and `createevenmorerecipes.thermocouple.*`); `mineable/pickaxe` entries for both blocks.
- **Unchecked**: how the textures and the emissive faces look in game, the Thermocouple's shaft in game, stress numbers on a real Blast Furnace, a Heat Sight Glass on a Basin over a heater.
