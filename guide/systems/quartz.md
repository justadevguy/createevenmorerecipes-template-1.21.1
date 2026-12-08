# Quartz update

Ten quartz types, each with an early, a mid and an end-game stage, plus the Crystal Growth Chamber, budding blocks, Tuning Crystals, decor and the Dispatch Core. Package `quartz/` (holder `Quartz`, client `quartz/client/QuartzClient`). Advancement root `quartz/root`. Keep this file up to date when changing the system. Status: Q0 (foundation) in progress.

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

## Code (Q0b)

- **Slot.** `MachineUpgradeItem.Kind.CRYSTAL`; `hardware/upgrade/CrystalEffect` (SIGNAL, HEAT_HOLD, COOLANT, ENDER, VERDANT, SILENT, PRISMATIC; `provides(other)`: PRISMATIC provides itself, SIGNAL, HEAT_HOLD, COOLANT and SILENT); `hardware/upgrade/TuningCrystalItem` (a `MachineUpgradeItem` with speed and stress 1, stack 16, `effect()`). Holder `quartz/tuning/TuningCrystals` (own `DeferredRegister.Items`; `init` / `register` / `tabItems` are hooked into `Hardware.init` / `register` / `tabItems`, right next to the Machine Upgrades, so `CreateEvenMoreRecipes.java` is untouched).
- **`MachineUpgradeState.check`.** Crystals count only against `crystalCapacity()` (1, or 2 if the machine `isCompressed()`) and are refused (DUPLICATE) only when the same crystal item is already fitted; every other kind counts only against `capacity()` with the old one-per-kind rule, ignoring crystals. The refusal messages are the existing `createevenmorerecipes.upgrade.full` / `.duplicate`. `removeLast`, `drops` and NBT (`Upgrades` list of item ids) take crystals along unchanged (removal is last-in-first-out across all kinds).
- **`MachineUpgradeState.hasEffect(CrystalEffect)`** loops over the stored list (at most 4 entries): a fitted Prismatic crystal answers true for SIGNAL, HEAT_HOLD, COOLANT and SILENT. Effects are Q3's; cache the result in a machine field until `onUpgradesChanged()` if you call it every tick.
- **Goggles:** `createevenmorerecipes.upgrade.goggles.crystal` with the crystal's item name as the argument. **JEI:** `HardwareJEI` adds an info page per crystal, key `createevenmorerecipes.info.hardware.upgrade.crystal`.
- **Not gated by tag.** Fitting is `instanceof MachineUpgradeItem`, so `#createevenmorerecipes:machine_upgrades` (listing the seven older upgrades) was left alone; the crystals are not in `HardwarePonderTags.HARDWARE_ITEMS` (no Ponder scene yet).
- **Fan boosters.** Tags `data/createevenmorerecipes/tags/block/fan_boosters/{freezing,growing}.json` (`required: false`). `mixin/AirCurrentBoosterMixin` (own mixin on `AirCurrent`, registered after `AirCurrentNozzleMixin`) keeps a `FanBoosters.Scan` per air current, rebuilt on `rebuild` RETURN: `quartz/boost/FanBoosters.scan` samples `getTypeAt` at every whole offset 0..limit, groups equal neighbours into segments, and for each Freezing / Growing segment looks at its catalyst blocks (`FanProcessingType.getAt == the segment's type`; block `i` is offset `i` when pushing and `i - 1` when pulling) for a tagged block on any of the six faces. The result is a `boolean[]` per offset (nothing allocated when no segment is boosted, `Scan.EMPTY`). Per tick, two `@WrapOperation`s only do an array read: `tickAffectedEntities` around `getTypeAt(F)` (entity offset: `ceil` when pushing, `floor` when pulling, which is what `getTypeAt` compares against) and `tickAffectedHandlers` around `handleProcessingOnAllItems` (belt / depot distance - 1, the offset Create uses for handlers). They set `FanBoosters.active` to the boosted type (or null); `FanProcessingMixin.steps` adds `FanBoosters.bonusFor(type)` (1 only when the type being processed is the selected one) to `FanBoost.current()` before Growing's half rule. `tick` HEAD and RETURN clear `active`. A booster placed or removed is picked up at the next rebuild (every `fanBlockCheckRate` ticks, or on a block update). Nozzle outlets (`NozzleAirCurrent extends AirCurrent`) get it for free.
- Not boosted: Growing's block growth (`GrowingBlocks`) and baby growth, Freezing's `affectEntity`, the Flotation Cell (they read `FanBoost.current()`).

