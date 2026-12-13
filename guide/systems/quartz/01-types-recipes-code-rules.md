# Quartz update: quartz types, recipes, assets, code, rules

Part of `guide/systems/quartz.md` (the hub holds the TL;DR and the part list).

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
- **Growing:** `crystal_growing/quartz/grown_<x>`: 1 polished + 250 mB `#crystal_growth_solutions`, heated, 200 ticks -> 2 grown. `flawless_<x>`: 1 grown + 500 mB, `ultra`, 400 ticks -> 1 flawless. All ten types. Rose also has `flawless_rose_quartz_from_lattice` (Redstone R14): 1 grown + 1 `charged_redstone_lattice` + 250 mB, heated, 400 ticks -> 2.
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
| `frost_tuning_crystal` | Coolant Tuning Crystal | every fluid buff on this machine lasts 2x: lubricant, Cooling and Cutting Fluid (Maintenance; `MachineBuffs.lasts`), stacking cap doubled too |
| `ender_tuning_crystal` | Ender Tuning Crystal | outputs go to a paired Ender Receptacle within 64 blocks (Q9) |
| `verdant_tuning_crystal` | Verdant Tuning Crystal | +25% chance on chanced outputs, only for recipes with no result in `createevenmorerecipes:no_chance_boost` (metal in every form, crushed ores, ores, gems, ore-line intermediates; shared with Maintenance's Byproduct Recovery) |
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


## Rules for quartz machine stages

Every quartz machine stage (Q1-Q16) has its own holder class, one-line hooks in shared files, its creative tab hook right after `Quartz.tabItems()`, one contiguous lang block, hand-written recipes in `recipe/<type>/quartz_machines/` (NEVER `recipe/<type>/quartz/`, which `gen_quartz_recipes.py` wipes), assets from a rerunnable `tools/quartz/gen_<stage>.py`. Recipes for Thermal-gated items contain a Thermal Mechanism (`createevenmorerecipes:thermal_mechanism`) or an already gated input. No per-tick world scans.
Each stage's ids, numbers and recipes are in its "built" section below; recipe patterns are in the JSON under `recipe/<type>/quartz_machines/`.
