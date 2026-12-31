# Steel Variants

<!-- tldr -->
**TL;DR** Side-grades of Steel and Cast Iron (no new tier): Stainless (older), Electrical, Weathering and Armour Steel, White Iron, Silal. 60 features in 10 chats (plan memory `steel-variants-plan`); all 10 chats built (alloys, Alloy Annealer, signature parts, six casing + decor sets; Stainless fluid set, Pasteuriser, Hygienic Mixer, CIP Washer, Pickling Bath; Stainless transport tier, kitchen blocks, panels; Electrical Steel motor coil, separator, belt puller, crane, billet heater, pylon decor; Weathering Steel patina sheeting, facades, girder, truss, canopy, Rail Freight Buffer, garden pieces; White Iron ball mills, jaw crusher, shot blaster, bulk chute, cobbled and ribbed decor; Silal Forge Hearths, Ember Oven, Heat Recovery Grate, Hot Item Conveyor, stoves and panels; Armour Steel Drop Press, Armoured Vault, Bulkhead Door, package catcher, armour set; six upgrade kits, five belt sets, crate packagers, a Stainless frogport, Compressed benches, the Grand Alloy Works).
- **Code**: `steelvariants/` (`SteelVariants`, `AlloyAnnealerBlockEntity`, `AnnealingRecipe`, `AlloyEncased*Block`), client `steelvariants/client/SteelVariantsClient`, JEI `compat/jei/SteelVariantsJEI`.
- **Generated**: alloys by `tools/alloys/gen_alloy_{assets,recipes,polish}.py`; everything else by `tools/steelvariants/gen_steel_variants.py` (run after them), then `gen_stainless.py` (chat 2), `gen_stainless_logistics.py` (chat 3), `gen_electrical.py` (chat 4), `gen_weathering.py` (chat 5), `gen_white_iron.py` (chat 6, then `tools/decor/gen_decor.py`), `gen_silal.py` (chat 7, then `gen_decor.py`).
- **Rules**: never more ingots out than in; inputs use `gated/` tags; all Thermal gated; no part turns back into metal.
<!-- /tldr -->

## Alloys
`UtilityMetal` entries (full hardware set, storage blocks, `c:` and `gated/` tags), Alloy Hearth, superheated, 3 + 1 -> 4:

| Alloy | Recipe | Perk (for later chats) |
|---|---|---|
| Stainless Steel (older) | 2 Steel + Copper + Zinc | clean, acid-proof, food-grade |
| Electrical Steel | 3 Steel + Ferrosilicon | magnetic |
| Weathering Steel | 3 Steel + Copper | patina, outdoor |
| Armour Steel | 3 Steel + Nichrome | shock and blast |
| White Iron | 3 Cast Iron + Nichrome | abrasion, grinding |
| Silal | 3 Cast Iron + Ferrosilicon | holds heat |

The plan said Nickel for Armour Steel and White Iron; the mod has no Nickel Ingot of its own (only Immersive Engineering / Thermal), so Nichrome is used.

## Alloy Annealer and signature parts (chat 1)
Workshop-base bench (`TradeBlock` / `TradeBlockEntity`, shaft from below, 6 SU/RPM, 1 input slot, 3 outputs, 4000 mB water tank), type `annealing`, 80 ticks at 16 RPM, 100 mB water per run. Crafting: 4 Steel Sheets, 2 Shafts, Thermal Mechanism, Item Drain, Steel Casing.

| Input | Output |
|---|---|
| Stainless Sheet | Polished Stainless Sheet |
| Electrical Sheet | 2 Electrical Laminations |
| Weathering Sheet | Weathering Cladding Sheet |
| 2 Armour Sheets | Armour Plate |
| White Iron Ingot | 4 Grinding Balls |
| Silal Ingot | 2 Grate Bars |

Later chats should consume these parts (laminations: Motor Coil; armour plate: chat 8; balls: Ball Mill; grate bars: Silal machines).

## Casing and decor (chat 1)
`SteelVariants.SETS` (order = `PARTS` = `SteelVariantsClient.IDS`): a `util/MetalDecorSet` per metal (casing, encased shaft / cogwheels, plating + slab / stairs / wall, grating, catwalk + stairs, bars, door, lamp). Casing = Andesite Casing + the metal's part (item application). Decor recipes mirror Fortified Steel's.

## Advancements, JEI
`advancement/steel_variants/` (root, one per new alloy, Annealer, casing). JEI: Annealing category, info pages for the Annealer and casings; per-alloy pages come from `UtilityAlloysJEI`. Numbers are copied in lang: change the generator constants and this guide together.

## Stainless process (chat 2)
- **Fluid set**: `FluidTier.STAINLESS` (`stainless_steel_`, `Material.STAINLESS`: grade 4, corrosion 2, Steel's numbers; no steam engine, no Compressed), `FluidSet` in `SteelVariants.FLUIDS`, plus the smart pump every tier gets. Crafted from the Steel block + stainless plate (tank / valve / pump also a Thermal Mechanism and 2 bolts; 8 pipes around 1 plate). Steel already resists the same acids (only PTFE holds superacids), so the perk is **food only**: `FluidViscosity` ignores viscosity for `#createevenmorerecipes:food_grade` when the network's start block is Stainless.
- **Machines** (Annealer pattern: `TradeBlock`, shaft from below; classes in `steelvariants/`), crafted `PMP/SRS/PCP` (stainless plates, Thermal Mechanism, shafts, Stainless Casing, a centre part):

| Machine | Type | SU/RPM | Does (16 RPM ticks) |
|---|---|---|---|
| Pasteuriser | `pasteurising` | 6 | 1000 mB milk -> 1000 mB Pasteurised Milk (200); no item (`TradeRecipe.needsItems`) |
| Hygienic Mixer | `hygienic_mixing` | 8 | Pasteurised Milk dairy (120): 1000 mB + Salt -> 3 Cheese, + Paper -> 3 Churned Butter + Whey; 500 + Sugar -> 2 Khoa; 250 + bar / ice cream -> 400 mB chocolate milk / milkshake |
| CIP Washer | `cip_washing` | 6 | 100 mB Lye: dyed wool / carpet -> white, terracotta plain, mossy cobble / bricks clean (60) |
| Pickling Bath | `acid_pickling` | 4 | 50 mB Sulfuric Acid: patina off Copper Block / Cut Copper / slab / stairs (80) |

Two recipes of one machine must differ in items (the first match wins: cheese and butter once both took Salt).

## Stainless logistics and decor (chat 3)
- **Transport tier**: `TransportTier.STAINLESS` (ids `stainless_steel_*`): Steel's numbers, chute, filtered chute, funnel, tunnel, belt connector, vault, depot (`guide/systems/transport.md`). It must stay the **last** enum entry, since belts save the ordinal. Its lang is copied from the Steel tier by `gen_stainless_logistics.py`.
- **Kitchen** (`KitchenBlock`, `gen_stainless_logistics.py`): Stainless Steel Counter, Shelving (decor, no inventory) and the **Food Conveyor Cover**, a glazed hood placed in the block above a belt. The mod has no food freshness, so the cover only keeps hands and dropped items off the belt (by its shape, no code).
- **Panels**: Brushed and Mirror Stainless Panel + slab / stairs / wall, lines in `tools/decor/gen_decor.py`, stonecut from Stainless plating.

## Electrical Steel (chat 4)
Generator `gen_electrical.py` (uses `genlib`). All crafting is in `recipe/crafting/steel_variants/`.

| Block / item | What it does |
|---|---|
| Electrical Steel Motor Coil | Machine Upgrade, `Kind.MOTOR` (`hardware/upgrade/`): speed x1.75, stress x0.90, minimum RPM x2 |
| Magnetic Separator | Workshop bench (8 SU/RPM), type `magnetic_separating`: motors, coils, relays back into some parts, always less than their cost |
| Magnetic Belt Puller | No power. Two blocks above a belt / depot (`BeltProcessingBehaviour`); moves whole magnetic stacks into the faced inventory; redstone pauses |
| Electromagnet Crane | 8 SU/RPM, shaft from above; up to 64 magnetic items from the first inventory within 8 below into the faced one, every `max(10, 1280/RPM)` ticks; redstone pauses |
| Induction Billet Heater | 16 SU/RPM, 64+ RPM, placed like a press; blasting / smelting recipes on magnetic items, one per `max(5, 1280/RPM)` ticks. Not the Kinetic Induction Heater (Basin heat) |
| Transformer, Pylon Mast, Pylon Crossarm | decor (`ElectricalDecorBlock`) |

`#createevenmorerecipes:magnetic` = iron, common iron goods and the `gated/` forms of the magnetic steels and irons (not Stainless). Keep Blazesteel and Cryosteel out of it: the heater smelts whatever it holds.

## Weathering Steel (chat 5)
Java `WeatheringSteel` (registration), `PlanterBlock`, `FreightBufferBlock(Entity)`; generator `gen_weathering.py`.
- **Patina sheeting**: 4 Weathering Cladding Sheets -> 8 `weathering_steel_sheeting` (+ slab, stairs). Four stages (`exposed_`, `weathered_`, `oxidized_`), each with a `waxed_` twin: 24 blocks. Vanilla weathering block classes; aging, honeycomb, axe and lightning come from NeoForge's `oxidizables` / `waxables` data maps. Aged stages are listed in `check_progression.py`.
- **Facades**: Corrugated and Riveted Weathering Facade + slab / stairs / wall (`gen_decor.py`, stonecut from Weathering plating).
- **Bridge and belt**: girder (I-beam, keeps its axis), truss (open cube), Weathering Belt Canopy (`KitchenBlock` `COVER`: shape only).
- **Rail Freight Buffer**: 54 slots; every 8 ticks takes one stack from a chest / hopper minecart in the block it faces (through `SableCompat`); redstone pauses; comparator and item capability.
- **Garden**: Monolith and Ring sculptures; Planter and Trough Planter (`canSustainPlant` on top).

## White Iron (chat 6)
Java `WhiteIron` (registration), generator `gen_white_iron.py` (textures are whitened copies of the Ball Mill and Steel Chute art).

| Block | What it does |
|---|---|
| White Iron Ball Mill | `BallMillBlockEntity` subclass (8 SU/RPM). White Iron Grinding Balls: 2.5x, one ball lost per 64 items on average; Cast Iron / Steel balls work too |
| Compressed White Iron Ball Mill | same, up to 16 items per cycle, 8x stress |
| White Iron Jaw Crusher | Jaw Crusher recipes at 2x speed, 8 SU/RPM |
| Shot Blaster | `TradeBlock` bench, 6 SU/RPM, type `shot_blasting` (60 ticks): rock to smooth / polished, aged Weathering Sheeting bright |
| White Iron Bulk Chute | a Steel-tier `TierChuteBlock` (joins Steel Chutes) taking 64 items per extraction |

Decor: Cobbled White Iron and Ribbed White Iron Panel + slab / stairs / wall (`gen_decor.py`, stonecut from White Iron plating). `BallMillBlockEntity` has `isMedia` / `mediaMultiplier` / `batch` / `wear` hooks for subclasses.

## Silal (chat 7)
Java `Silal` (registration), generator `gen_silal.py`. The mod already had an Industry IV `soaking_pit`, so the plan's Soaking Pit is the **Ember Oven**.

| Block / item | What it does |
|---|---|
| Forge Hearth | Between a heat source and a Basin / `HeatDemander` / boiler. Passes heat up and stores 2400 ticks of heat + 1200 of superheat (1 per tick). Without a source it emits and drains only while the work above asks; idle stores nothing lost. A Hearth below is never a source |
| Compressed Forge Hearth | 8x capacity and charge rate |
| Ember Oven | No shaft. 600 ticks over a heat source: Heat Brick -> Glowing (White-Hot if Superheated the whole time). `HeatDemander` (asks Heated) |
| Heat Recovery Grate | 100 ticks, needs a Hearth on any side: +400 ticks heat (White-Hot: superheat), returns the cold brick |
| Hot Item Conveyor | 2 SU/RPM, shaft from below. `entityInside` drags `ItemEntity`s (rpm/640 blocks per tick, 0.025-0.2, turned through `SableCompat`); last segment inserts into the inventory ahead |
| Pot-Belly Stove, Range Stove | decor, empty hand toggles `lit` |

A brick costs 600 ticks of heat and returns 400, so Hearth -> Oven -> Grate -> Hearth always loses; keep it that way. Decor: Silal Stovework and Silal Grille Panel + slab / stairs / wall (`gen_decor.py`, stonecut from Silal plating). Tested by a temporary game test (deleted): oven, grate, no idle drain, charging, conveyor into a barrel.

## Armour Steel (chat 8)
Java `Armour` (with `BulkheadDoorBlock`, `PackageCatcherBlock(Entity)`), generator `gen_armour.py`; the rest is table entries.

| Block / item | What it is | Made by |
|---|---|---|
| Drop Press (+ Compressed, Supercompressed) | `drop_pressing`, 16 SU/RPM: 2 Armour Plates -> Ballistic Plate; Armour ingot + 2 Armour bolts -> Blast Hinge | `machines_table.py` |
| Armoured Vault | connected store, 27 slots a block, up to 3x3x6, blast resistance 1200 (`resistance` option of `towers_table.py`) | `towers_table.py` |
| Bulkhead Door | redstone plate door; touching doors with one facing open together (max 64); blast proof. The older Blast Door (`HeavySteel`) is a different block | `Armour` |
| Impact Package Catcher | cushion; flying or falling `PackageEntity`s go into 9 take-out slots (`SmartDevice`), no fall damage | `Armour` |
| Riveted Armour Plate, Blast Tile | decor sets from Armour plating | `gen_decor.py` |
| Armour Steel armour | 3/8/6/3, toughness 2.5, 60% less explosion and 30% less projectile damage with all four | `armor_sets_table.py` |

## Cross-alloy (chat 9)
- **Upgrade kits** (`upgrades_table.py`): Stainless (by-products +15%), Electrical lens (half minimum RPM), Weathering seal, Armour flywheel, White Iron gears (speed 1.3, stress 1.2), Silal bearings (stress 0.8).
- **Belt sets** (`transport_sets_table.py`): Electrical, Weathering, Armour, White Iron, Silal, each with chute, filtered chute, funnel, tunnel, belt, vault, depot; Steel's numbers except Electrical (belt 1.15x, funnel cooldown 6), Armour (40 vault stacks a block), White Iron (80 items a chute pull). Stainless is the hand-built `TransportTier`.
- **Freight** (`freight_table.py`): Armoured Crate (54 stacks, three packager tiers) and Hygienic Crate (one item type). **Frogport**: Stainless Long-Tongue, reach 56 (`PostalFrogs`, `gen_postal_chat3.py`).
- **Metallurgy Monitor**: Display Link source on a Forge Hearth (stored heat / superheat), `Silal`.
- **Compressed benches**: Annealer, Pasteuriser, Hygienic Mixer, CIP Washer, Pickling Bath, Magnetic Separator (+ Supercompressed) through `TradeTiers` and `gen_trades_tiers.py`.
- **Grand Alloy Works** (`multiblocks_table.py`, 5x4x5, Steel tier): the six alloys (2x batch) and six signature parts (4x batch) at the single machines' ratios.

## Ponder and advancements (chat 10)
Bench scenes in `ponder_table.py`, the rest in `scenes_table.py`; extra advancements in `advancements_table.py`.

## Not done
No Compressed Jaw Crusher or Shot Blaster; the Stainless belt set stays hand-built. Running machines, multiblock, belts, packagers and Ponder scenes not tried in play; Sable not run (no mixins).
