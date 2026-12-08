# Fluid Expansion update

About 60 new fluids, about 45 Bronze / Cast Iron / Steel / PVC machines and blocks, about 80 recipes on existing machines, four fluid mechanics (Corrosion, Viscosity, Gases, Cold) and a fluid Ultra heat source (Oxy-Hydrogen). Package `fluids/` (holder `FluidExpansion`, client `fluids/client/FluidExpansionClient`). Advancement root `fluids/root`. Version 1.0.41 (after the Smart Pump, 1.0.40). Keep this file up to date when changing the system.

Status: spec written; F0 (foundation) and F1, F1b, F2, F4a, F4b, F5a, F5c built.
F1 (built, Opus): corrosion / gas leaks / melting (`fluids/mechanics/FluidDecay`, `CorrosionData`, `FluidMechanics`; mixins `FluidDecayTickingMixin`, `FluidDecayRandomTickMixin`), viscosity (`FluidViscosity`, mixin `FluidNetworkViscosityMixin`), Pipe Patch + Corroded Pipe / Tank Plate, toxic open-pipe effects, `FluidTier.Material.corrosionResistant` / `maxFluidTemperature`, `FluidTier.gasRated()`. A temporary game test passed 4/4 (acid bursts a copper tank in 3 ticks and drops the plate; a Steel tank resists; chlorine leaks 10% from copper, not from bronze; Bitumen flows at 13/100, Crude 50/100).
F5c (built): S8 Fluid Loading Arm (`fluids/loading/`) and S9 Rail Tank / Compressed Rail Tank (`fluids/railtank/`), assets `tools/fluids/gen_steel_c.py`, JEI `compat/jei/fluids/SteelCJEI`, crafting in `recipe/crafting/fluids/`. Details under "Steel (F5)" rows S8 and S9. Tested with a temporary game test (deleted; 3 tests passed): the arm's tank takes pipe fill, the comparator reads it, `transferWith` loads 1000 / partial 300 mB, refuses another fluid both ways, a wrench flips MODE on both parts, UNLOAD pulls 1000 mB (and takes lava into an emptied tank, refuses when full); a Rail Tank filled to its 64000 cap, broken and placed again from the dropped item keeps 30000 mB, the Compressed one caps at 512000 and refuses a second fluid; a Compressed Rail Tank on a Mechanical Bearing (creative motor below) with 123456 mB mounts, takes +1000 / -500 mB through the contraption's fluid storage and gives 123956 mB back on disassembly. NOT tested: the arm against a real train carriage (`pulse()` / `RailUtil.carriages`; only `transferWith` against stand-in tanks), and nothing was looked at in a client (the models, the boom swing direction and pitch, the textures).
F4a (built): `fluids/pyrolysis/` (Pyrolysis Retort: Crucible-sibling own BE, 4 input slots, no fluid in, a 4000 mB liquid tank and a 4000 mB gas tank (drain only; a gas goes to the gas tank, anything else to the liquid tank), 9 output slots, heat from below via `AutoclaveHeat`, `HeatDemander`, stall rule, `compressed` flag designed in (2x speed, 16 runs, 8x tanks, 8 / 18 slots; F10 registers the Compressed block and BE type and returns it from `PyrolysisRetortBlock.getBlockEntityType`); recipe type `pyrolysis` in `recipe/pyrolysis/` (logs, coal, oil shale, bark mulch) and `PyrolysisRecipe`), `fluids/sulfur/` (Sulfur Burner: 2000 mB Molten Sulfur and 2000 mB Oxygen fill-only tanks, 1 slot for `#createevenmorerecipes:sulfur`, 8000 mB Sulfur Dioxide drain-only tank; a burn is paid when it starts (100 mB sulfur or 1 item, 50 mB Oxygen for the fast 20 tick burn instead of 40) and makes 400 mB SO2; `BlazeBurnerBlock.HEAT_LEVEL` is KINDLED while a burn runs, light 10, `BoilerHeater` 1), `fluids/scrubber/` (Flue Gas Scrubber: `ScrubberHosts` walks down through Smokestacks from the scrubber and reads Crucible / Retort `isRunning()`, Coke Oven valve or any shell block of a formed oven (controller BAKING), Blast Furnace Tuyere / Tap or any block of a formed furnace box (`isBurning()`); the controller found for a shell block is cached and searched again once a second; lazy tick 10, every 100 working ticks +50 mB CO2 and +10 mB SO2). Deviation: the scrubber has TWO 4000 mB gas tanks (CO2 and SO2), because one tank cannot hold two gases. `SmokestackDraft.of` treats a Scrubber at the bottom of a column as transparent (counts from the block above it), so the draft is unchanged whether the scrubber sits on the host or on top of the column. `tools/fluids/gen_cast_iron_a.py` writes the textures (from Cast Iron Sheet Block), models, blockstates (the burner's key is `blaze=...`) and loot tables; JEI `compat/jei/fluids/CastIronAJEI` (Pyrolysis category, three info pages), `FlotationCategory.merged` is now public. No Display Source, no renderer, no Ponder. Game tests (temporary, deleted; 5 passed): coal on a creative Blaze Burner gives Coke + 200 mB Coal Tar + 300 mB Coal Gas; on a Heated Sulfur Burner the retort makes Charcoal from logs but no Coke (needs heat) and the burner makes SO2; a Sulfur Burner under a Basin is KINDLED (Basin reads Kindled), light 10, 800 mB SO2 after 50 ticks, 1200 mB with Oxygen (150 mB used); scrubber on a Smokestack column over a working Retort collects 50 mB CO2 and 10 mB SO2; with Lye the SO2 is scrubbed into Gypsum, and a scrubber between host and column still counts 3 segments. Not tested: a real Coke Oven / Blast Furnace host, visuals.
F0d (built, Java): `fluids/ExpansionItems` registers the 35 plain/fuel/sequenced/durability/food items and the Salt Crust block (`ExpansionItems.tabItems()` is first in the creative tab); `fluids/DrinkItem` (32-tick drink, returns a glass bottle); tags `c:dusts/salt`, `c:gaskets/rubber`, `c:plates/plastic`, `fluid_expansion_items`, Salt Crust in `mineable/shovel`; lang block. Soap is not new (Millworks), so it is not registered again.
F1b (built): Pipe Heater (`fluids/mechanics/heater/`), Cold (`fluids/cold/`: `ColdLevel`, `ColdDemander`, Cold Plate), Distilling and Chilling `cold` fields, `tools/fluids/gen_f1_blocks.py`. Not checked in game by eye. The viscosity mixin (reads `HeatedPipe`) is F1a's.
F2 (built): oil deposits, oil seeps, Seismic Charge / Surveyor, Wellhead, Pumpjack / Steel Pumpjack, Mud Pump (section "Oil deposits (F2)"). Tested with temporary game tests (deleted, 9 passed): Cast Iron 64 RPM gives 1250 mB per 10 s at richness 1.0; Steel 32 RPM at richness 1.5 gives 1875 mB per 10 s of Sour Crude; 8 RPM gives nothing; a 3000 mB deposit drains to 0 and then trickles 250 mB per 20 s (10% of 125 mB/s); Drilling Mud in the Wellhead gives 1875 mB per 10 s and uses 94 mB; a running Mud Pump gives the same oil for 47 mB and leaves the Wellhead's tank alone; two Wellheads in one chunk: one pumps, the other reports Another well drains this chunk; the Surveyor reports after 100 ticks (not at 60) with the right grid and own-chunk numbers, and `peek` equals a later `get`; over 20000 chunk rolls: 16.9% deposits (plains), 33.4% (desert), 35.5% sour, capacity 50-500, richness 0.50-1.50. Not checked by eye: models, textures, beam animation, world gen in a real world.
F0b (built): `tools/fluids/gen_fluid_textures.py` writes the oily / gas / cryo fluid textures, 45 bucket textures + item models, and the 8 placeable fluids' blockstates + particle-only models; `check_assets.py` skips item/loot for the 8 fluid blocks (`FLUID_BLOCKS`).

F0d (built, textures): `tools/fluids/gen_item_textures.py` writes 39 shared item textures (`textures/item/fluid_expansion/<id>.png`) + item models, and the `salt_crust` block's texture, model, blockstate, item model and loot table (2-4 Salt, Silk Touch drops the block). Items are registered by the Java stage.

F5a (built): Chemical Mechanism (`sequenced_assembly/fluids/chemical_mechanism.json`), Chemical Reactor (`fluids/reactor/`, recipe type `reacting`, 12 recipes) and Electrolyzer (`fluids/electrolyzer/`, `electrolyzing`, 2 recipes), JEI `compat/jei/fluids/SteelAJEI`, assets `tools/fluids/gen_steel_a.py`; see "Steel F5a as built". Not checked by eye.
F0c (built): lang block (177 keys) for fluids, buckets, fluid blocks, acid death message and JEI info.
F0a (built): package `fluids/`: `FluidExpansion` (holder, hooked in the mod constructor, commonSetup, capabilities, creative tab), `ExpansionFluids` (61 fluids from spec strings; `ExpansionFluid` record with Kind/Flag), `SealedBucketItem` (tank-only buckets; plain `BucketItem` for the 8 placeable ones), `ExpansionLiquidBlock` (placeable effects, scheduled setting/boil-off, fluid interactions), `mechanics/FluidHazards`, `client/FluidExpansionClient`, `compat/jei/FluidExpansionJEI`; fluid tags, `fluid_expansion_buckets` item tag, `acid` damage type. NeoForge only auto-registers `FluidBucketWrapper` for exact `BucketItem`, so we register it for the sealed buckets.

F4b (built): C6 Glass Tank Furnace, C7 Concrete Mixer, C8 Formwork, C11 Molten Salt Thermal Store; see "As built (F4b)" under the Cast Iron table. Game-tested (7 temporary tests, deleted), visuals and Display Source / goggle text not checked by eye.

## Rules (on top of CLAUDE.md "Rules that cross systems")

- **Existing fluids are untouched**, with two exceptions the user asked for: Tar becomes **viscous** (÷4), and Etching Acid gets a cheaper source (Sulfuric Acid + Water, see Recipes). Nothing existing becomes corrosive.
- **No metal.** No machine or recipe of this update outputs a metal ingot, nugget, dust, crystal or slurry, and nothing here feeds the ore line except reagents (Etching Acid, Frothing Agent). The recipe generator checks it.
- **Blazesteel gate, reworded**: only **Ultra heat** may consume a Blazesteel Blend or Blazesteel Crystal (Bulk Fluxing). Ultra heat now comes from the Ultra Extreme Blaze Burner **or the Oxy-Hydrogen Burner**. Update the CLAUDE.md bullet and `thermal.md` in F7.
- **Thermal gate**: every Bronze machine recipe contains a Thermal Mechanism; Cast Iron and Steel are already gated. Steel chemistry machines also need the new **Chemical Mechanism** (F5).
- **Oxy-Hydrogen gate**: Dry Hydrogen and Liquid Oxygen come only from the recipes listed in "Oxy-Hydrogen line". The generator fails if anything else produces them.
- **Hand-copied numbers**: every rate, capacity and drain below is quoted in lang tooltips and JEI info pages. Change both.

## Shared infrastructure (F0)

### Fluid registration

`fluids/ExpansionFluids` registers every fluid of the update on `OreProcessing.FLUID_TYPES` / `FLUIDS` (already bound). `OreProcessing.slurry` makes no bucket or block, so this update has its own helper:

```java
public record ExpansionFluid(String id, int tint, Kind kind, Set<Flag> flags, int viscosityDiv,
        DeferredHolder<FluidType, FluidType> type, DeferredHolder<Fluid, BaseFlowingFluid.Source> source,
        DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing,
        @Nullable DeferredItem<BucketItem> bucket, @Nullable DeferredBlock<LiquidBlock> block) {}
enum Kind { WATERY, OILY, GAS, MOLTEN, CRYO }   // picks textures, density, temperature, light
enum Flag { PLACEABLE, FLAMMABLE, CORROSIVE_1, CORROSIVE_2, TOXIC, HOT }
```

- Kind defaults: WATERY (density 1000, viscosity 1000, 300 K), OILY (900 / 4000 / 300 K), GAS (density **-1000**, so it is lighter than air and Create draws it upside down; viscosity 200; 300 K), MOLTEN (3000 / 6000 / 1500 K, light 15; HOT is implied), CRYO (1100 / 800 / **80 K**).
- **Buckets**: every non-GAS fluid gets `<id>_bucket`. Non-placeable ones use `SealedBucketItem extends BucketItem`, whose `emptyContents` returns false, so a bucket only empties into tanks. Register `Capabilities.FluidHandler.ITEM` -> `FluidBucketWrapper` for every bucket. Check first whether NeoForge already does this for modded `BucketItem`s, and don't register it twice.
- **Gases have no bucket.** They live in pipes, tanks and Gas Cylinders (F6).
- **Placeable** (8, `PLACEABLE`): a `LiquidBlock` subclass (`ExpansionLiquidBlock`) with the effects in the fluid table. `canConvertToSource(false)`.
- Lang: `fluid_type.createevenmorerecipes.<id>`, `item.createevenmorerecipes.<id>_bucket`, `block.createevenmorerecipes.<id>`.
- Tags (fluid, `data/createevenmorerecipes/tags/fluid/`): `corrosive` (both levels), `corrosive_strong`, `viscous`, `gases`, `cryogenic`, `hot_fluids`, `toxic`; `minecraft:water`-style tags are NOT used. Item tag `fluid_expansion_buckets`.
- Client: each Kind has a grayscale still/flow texture pair under `textures/block/fluid/`: slurry and molten exist; new `oily_`, `gas_`, `cryo_` pairs come from `tools/fluids/gen_fluid_textures.py`, which also writes every bucket texture (Create-style bucket with the fluid's tint in the liquid pixels) and item model. Tint per fluid via `OreProcessingClient.registerTinted(event, slurry-like, still, flow)` or an equivalent overload taking the ExpansionFluid.
- JEI: one info page per fluid (`createevenmorerecipes.info.fluids.<id>`) saying where it comes from and what uses it.

### Fluid table

Flags: P placeable, F flammable, C1 / C2 corrosive (mild / strong), T toxic, V viscous (÷ flow), H hot. Tints are ARGB without the FF.

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| crude_oil | OILY | 1A1410 | P F V÷2 | Pumpjack (sweet deposits), seeps | Column, Settling Tank |
| sour_crude | OILY | 2A2412 | F V÷2 C1 | Pumpjack (sour deposits) | Hydrotreater |
| shale_oil | OILY | 3A2A18 | F V÷2 | Pyrolysis Retort (Oil Shale) | Column |
| bio_crude | OILY | 3B3015 | F V÷2 | Autoclave (biomass) | Column |
| bitumen | OILY | 0C0A08 | P V÷8 | Column L1 | Asphalt, Steam Cracker (cracking), roofing decor |
| base_oil | OILY | C8A040 | | Column L3 | Gear Oil, Synthetic Lubricant, greases |
| diesel | OILY | D6C25A | F | Column L4, cracking | Combustion Engine, Pumpjack fuel |
| gasoline | OILY | F0D878 | F | Column L7, Reformer | Combustion Engine (best) |
| petroleum_gas | GAS | D9D2C0 | F | Column L8 | Gas Compressor -> LPG, Steam Cracker |
| lpg | OILY | E8E4F0 | F | Gas Compressor | Heat Exchanger (Superheated), Gas Lamps, Combustion Engine |
| ethylene | GAS | E0F0E8 | F | Steam Cracker | Polymerizer |
| propylene | GAS | F0E8D8 | F | Steam Cracker | Polymerizer (synthetic rubber) |
| benzene | WATERY | F4F0C8 | F T | Steam Cracker, Coal Tar | Phenol, Bakelite |
| drilling_mud | OILY | 6B5038 | V÷2 | Mixer (clay + water + Gypsum) | Wellhead boost |
| seawater | WATERY | 2E6FA8 | | Seawater Intake | Settling Tank, Evaporation Pan |
| brine | WATERY | A8C8D8 | P C1 | Settling Tank, salt + water | Evaporation Pan, Reactor |
| purified_brine | WATERY | D0E4EE | C1 | Reactor (brine softening) | Electrolyzer |
| chilled_brine | CRYO | 98D8F0 | C1 | Cryo Chiller | Cold Plate (FROZEN) |
| spent_coolant | WATERY | 3A9AA8 | | Cold Plate (Coolant) | Cooling Tower -> Coolant |
| lye | WATERY | E8E0F0 | P C2 | Electrolyzer, Lye Leacher | Soap, Reactor, Vulcanizer, paper/bark |
| chlorine | GAS | C8E870 | C2 T | Electrolyzer | Reactor (HCl, PVC), water treatment |
| crude_hydrogen | GAS | D8E0F0 | F | Electrolyzer | Reactor (drying) -> Dry Hydrogen; Autoclave (Ammonia) |
| dry_hydrogen | GAS | F4F8FF | F | Reactor (acid drying) ONLY | Oxy-Hydrogen Burner, Hydrotreater |
| oxygen | GAS | B8D8FF | | Electrolyzer | Blast Furnace / Bessemer boost, Sulfur Burner |
| compressed_air | GAS | E8F0F8 | | Air Intake | Cryo Chiller -> Liquid Air |
| liquid_air | CRYO | B0E0F8 | | Cryo Chiller (FROZEN) | cryogenic Column |
| liquid_nitrogen | CRYO | D8F4FF | P | cryogenic Column L1 | Cold Plate (CRYOGENIC), Bulk Freezing boost |
| nitrogen | GAS | E0E8F0 | | LN2 boil-off, Column | Autoclave (Ammonia) |
| liquid_oxygen | CRYO | 7FB0FF | | cryogenic Column L6 ONLY | Oxy-Hydrogen Burner |
| argon | GAS | D0B8F0 | | cryogenic Column L4 | Argon Lamps, shielding gas (Pressure Forge alt) |
| carbon_dioxide | GAS | D8D8D8 | | Flue Gas Scrubber, Fermentation | Solvay Tower, Dry Ice |
| sulfuric_acid | WATERY | F0E060 | P C2 | Reactor (contact) | drying H2, Etching Acid, fertilizer, Dip Tank pickling |
| nitric_acid | WATERY | F0C878 | C2 | Reactor (Ammonia oxidation) | Ammonium Nitrate, nitrocellulose |
| hydrochloric_acid | WATERY | E8F0C0 | C2 | Reactor (H2 + Cl2) | pickling, Bakelite |
| acetic_acid | WATERY | F4ECD8 | C1 | Column (Pyroligneous), Vinegar | Reactor |
| ammonia | GAS | E0ECF4 | T | Autoclave (Haber) | Nitric Acid, Solvay Tower, Liquid Fertilizer |
| hydrogen_sulfide | GAS | D8D088 | C2 T | Hydrotreater | Reactor (Claus) -> Sulfur |
| sulfur_dioxide | GAS | E8E0B0 | C1 T | Sulfur Burner, Scrubber | Reactor (contact) -> Sulfuric Acid |
| methanol | WATERY | EEF0F4 | F T | Column (Pyroligneous) | Formaldehyde, fuel |
| formaldehyde | WATERY | F0F4E8 | T | Reactor | Bakelite |
| phenol | WATERY | F4D8D8 | C1 | Reactor (benzene), Coal Tar | Bakelite |
| pyroligneous_acid | WATERY | 8A4A22 | C1 | Pyrolysis Retort (wood) | Column |
| wood_gas | GAS | A89878 | F | Pyrolysis Retort | Heat Exchanger (Heated), Gas Lamps |
| coal_tar | OILY | 1E1A14 | V÷4 | Pyrolysis Retort (coal) | Column (Benzene, Phenol, Pitch) |
| coal_gas | GAS | B0A898 | F | Pyrolysis Retort (coal) | Heat Exchanger (Heated), Gas Lamps, cryogenic Column |
| pine_resin | OILY | C88A28 | V÷2 | Tree Tap (spruce) | Pot Still -> Turpentine + Rosin |
| turpentine | WATERY | F8F0D0 | F | Pot Still | Varnish, Frothing Agent alt |
| varnish | OILY | B86A20 | | Inline Mixer / Mixer | Dip Tank (varnished wood) |
| latex | WATERY | F4F2E8 | V÷2 | Tree Tap (jungle) | Vulcanizer |
| tree_sap | WATERY | E8DCA8 | | Tree Tap (birch / oak / dark oak) | Evaporation Pan -> Maple Syrup |
| maple_syrup | OILY | A0521C | V÷2 | Evaporation Pan | food, sugar alt |
| cider | WATERY | E0A040 | | Fermentation Vat | food buff, Vinegar |
| mead | WATERY | E8B848 | | Fermentation Vat | food buff |
| vinegar | WATERY | E8D8B0 | | Fermentation Vat (cider) | pickled food, Acetic Acid |
| cream | WATERY | FFF8E8 | | Centrifuge / Settling Tank (milk) | Butter, kitchen |
| fish_oil | OILY | C8B048 | | Oil Press (fish) | fuel, Soap |
| molten_glass | MOLTEN | F8A860 | P H V÷4 | Glass Tank Furnace, Crucible | Sand Caster (glass casts), Glassworks |
| molten_salt | MOLTEN | FFC890 | H | Crucible, Thermal Store charging | Thermal Store (heat battery) |
| molten_sulfur | MOLTEN | E89020 | H | Crucible | Sulfur Burner, Vulcanizer |
| molten_slag | MOLTEN | 8A5030 | H V÷4 | Blast Furnace / Bessemer (alt output), Crucible | Slag Wool, Slag Cement |
| liquid_concrete | WATERY | 9A9A94 | P V÷2 | Concrete Mixer | Formwork, poured Concrete |

Placeable effects (`ExpansionLiquidBlock`):
- **Crude Oil**: flammable (catches like a fire spread target next to fire / lava, burns out after ~200 ticks); entities in it get Slowness I.
- **Bitumen**: entities in it get Slowness III and no jump; a source next to water for 600 ticks turns into an Asphalt block.
- **Brine**: like water; a source under open sky in a hot biome evaporates into a **Salt Crust** block after ~1200 ticks.
- **Lye / Sulfuric Acid**: 2 damage per second to living entities (new damage type `createevenmorerecipes:acid`). Nothing else.
- **Liquid Nitrogen**: freezes entities (powder-snow freeze ticks), turns adjacent water source into Ice and lava source into Obsidian, and boils off: a source disappears after ~200 ticks with cloud particles.
- **Molten Glass**: lava-like (sets fire, damages); touching water turns it into Glass.
- **Liquid Concrete**: a source sets into **Poured Concrete** (grey) after 600 ticks; F11's coloured concrete takes dyed Liquid Concrete via Formwork, not the world block.

### Fluid properties used by the mechanics

`fluids/mechanics/FluidHazards`: `isCorrosive(FluidStack)` (fluid tag), `corrosionLevel` (1 or 2), `viscosityDivisor` (from the table; Tar 4, Bitumen 8, ...; 1 = normal; read from a `Map<Fluid,Integer>` built at common setup, also listing Create/vanilla fluids = 1), `isGas` (`FluidType.isLighterThanAir`), `isHot` (temperature >= 1000 K), `isToxic`.

## Mechanics (F1; Opus writes the mixins)

### Corrosion

- Applies to Create's own fluid blocks and every `FluidTier` whose `Material` is not `corrosionResistant`: Copper (Create, `null` tier), Iron, Compressed (copper), Compressed Iron, Bronze, Compressed Bronze. Resistant: Galvanized, Cast Iron, Steel, Blazesteel and their Compressed versions, PVC, and the Hose. Add `boolean corrosionResistant` to `FluidTier.Material`.
- Blocks: pipe, encased pipe, glass pipe, pump, smart pipe, valve, tank (Create's `FluidPipeBlock`, `EncasedPipeBlock`, `GlassFluidPipeBlock`, `PumpBlock`, `SmartFluidPipeBlock`, `FluidValveBlock`, `FluidTankBlock`). A mixin per Create class **adds** `isRandomlyTicking(BlockState) -> true` and `randomTick(...)` (our tiered subclasses inherit them unless they override; check). No `BlockState` property is added; random ticks are the rare cheap check (one block about every 68 s at the default tick speed).
- `randomTick` -> `Corrosion.check(level, pos, state)`: read the fluid passing (`FluidPropagator.getPipe(level,pos)` and each `getFlow(dir).fluid`; for a tank, the controller's fluid). If it is corrosive and the tier is not resistant: stage +1 with chance 1/3 (C1) or 1 (C2).
- Stages live in `fluids/mechanics/CorrosionData` (a `SavedData` per level: `Long2ByteOpenHashMap` packed pos -> stage 1-2; stage 3 is never stored). Entries are dropped on `BlockEvent.BreakEvent`, by the Pipe Patch, and by the particle sweep when the block is no longer a watched fluid block. **No client sync**: every 10 ticks the server sweeps the loaded entries and sends particles (`sendParticles`, 40% chance per entry): rust dust for stage 1, drips of the carried fluid (Create's `FLUID_DRIP`) for stage 2.
  - Stage 1 **Rusting**: rust particles and a hiss on each advance.
  - Stage 2 **Leaking**: fluid drips; any network whose path has a leaking block flows at half speed (`FluidViscosity`); a leaking TANK loses fluid on each random tick: a fluid with a world block and at least 1000 mB spills one source block next to it (horizontal, loaded, replaceable, no fluid there), drained from the tank, otherwise 250 mB is lost; a gas loses 10% and vents. Pipes only drip (they hold no fluid, so nothing is duplicated).
  - Stage 3 **Burst**: the block breaks (`destroyBlock(pos, false)`) and drops a **Corroded Pipe** (pipes, pumps, valves, smart pipes) or **Corroded Tank Plate** (a tank block; only that block of a multiblock tank breaks).
  - Chance per random tick: C1 1/3, C2 always (`FluidDecay.MILD_CORROSION_CHANCE`).
- **Pipe Patch** (`pipe_patch`; shapeless Rubber + Galvanized Iron Sheet -> 4): right-click a watched fluid block: a corroded one is reset (one patch used, "Patched (it was rusting/leaking)"), otherwise "No corrosion here". There is no wrench readout (the wrench keeps Create's behaviour).
- Implementation (F1, built): `mixin/FluidDecayTickingMixin` (`@ModifyReturnValue` on `BlockBehaviour.isRandomlyTicking`: true for `FluidDecay.handles(block)` = Create's `FluidPipeBlock`, `EncasedPipeBlock`, `AxisPipeBlock` (glass pipes, Pipe Heater), `PumpBlock`, `SmartFluidPipeBlock`, `FluidValveBlock`, `FluidTankBlock` and subclasses; gated by `FluidDecay.active`, set in the mod constructor, because vanilla bakes the state caches earlier) and `mixin/FluidDecayRandomTickMixin` (HEAD of `BlockStateBase.randomTick` -> `FluidDecay.randomTick`). The material comes from `FluidTier.of(state)` (`Material.corrosionResistant`, `gasRated()`, `maxFluidTemperature`); Create's own untiered blocks count as copper; other untiered blocks are skipped. Creative Fluid Tanks are skipped. Toxic leaks poison living entities within 3 blocks (Sable-aware distance, `FluidDecay.poison`).
- Corroded Pipe / Tank Plate salvage (Salvager) into Iron Nuggets worth less than the pipe cost (no loop).

### Viscosity

- `mixin/FluidNetworkViscosityMixin`: `@ModifyExpressionValue` on `GETFIELD FluidNetwork.transferSpeed:I` in `FluidNetwork.tick()`, chained with the Smart Pump's mixin on the same read. Result = `max(1, speed / divisor)`, and `/2` again if the path has a leaking (stage 2) block.
- The divisor is the fluid's `viscosityDivisor` unless the network is **heated**: count **Pipe Heaters** in `start` + `visited` (cached; rescan when `visited` grows or every 20 ticks, the Smart Pump's pattern). Each lit Pipe Heater covers 32 blocks of path; covered = `heaters * 32 >= visited.size()` -> divisor 1; partly covered scales linearly.
- Optional, client only: slow the pipe fill visual by the same divisor (`PipeConnection.tickFlowProgress`, `@ModifyVariable` on the flow speed). Do it only if cheap.
- **Pipe Heater** (F1b, built; Cast Iron, `fluids/mechanics/heater/`, holder `PipeHeaters`, recipe `recipe/crafting/fluids/pipe_heater.json`: Cast Iron Fluid Pipe + Furnace + 2 `#c:plates/cast_iron`, shaped `PF` / `SS`): `PipeHeaterBlock` extends Create's `AxisPipeBlock` (like the Glass Fluid Pipe) and implements `TieredFluidBlock` with `FluidTier.CAST_IRON`, so the existing pipe-network mixins join it to Cast Iron pipes only (`// PVC` note: no PVC tier yet, nothing to exclude). Blockstate `axis` + `lit`, light 8 when lit, flame / smoke particles. `PipeHeaterBlockEntity` extends `StraightPipeBlockEntity` (the pipe's fluid transport) and implements `HeatedPipe` (`isHeatingPipes()` = `burnLeft > 0` on the server, the `lit` state on the client). Fuel: one item slot (any item with a furnace burn time via `stack.getBurnTime(SMELTING)`; a unit lasts burn time / 4 ticks, so a Coal lasts 400) and a 1000 mB tank of any `BurnerFluidFuel` (`fuelFor`; `amount` mB lasts `burnTicks / 4` ticks). The item is used first; it burns whenever it has fuel (flow or not) and a started unit always finishes. Insertion: items by hand, hopper or funnel (item capability on every side, insert only); fluid by clicking a container (`FluidUtil.interactWithFluidHandler`) or from a pipe / hose on a side OFF the pipe axis (the fluid capability is null on the axis sides, which carry the network's own flow; a Cast Iron pipe beside the heater connects to its tank through the capability like to any tank). Right-click with a fuel item also inserts. No casing, no wrench rotation (only brackets come off), drops its fuel item, saved `Fuel` / `Tank` / `BurnLeft`. Goggles: lit, fuel item, fuel fluid, "Heats 32 blocks of pipe". Client: the block uses `TieredPipeAttachmentModel` with the Cast Iron partials (registered in `FluidExpansionClient.init`) for rims; the model is `block/pipe_heater/{unlit,lit}.json` (own tube + firebox elements, rotated per axis by the blockstate).
### Gases

- GAS fluids are stored at full capacity, but **only pressure-rated containers hold them**: tiered tanks of grade >= 2 (Bronze and up) and every Compressed tank, Steel Drum, Gasometer, Horton Sphere, Gas Cylinder, and machine tanks. A non-rated tank (Create copper, Iron, Galvanized, PVC) loses 10% of its gas per random tick (vent particles; toxic gases poison within 3 blocks). This runs in the same `randomTick` hook as Corrosion.
- Open pipe ends vent gases instead of placing anything; `OpenPipeEffectHandler.REGISTRY` entries give Poison I (Chlorine, H2S, SO2, Ammonia). Flammable gases venting next to fire or lava make a harmless burst of flame particles (no block damage, no explosions).
- **Liquefaction**: the Gas Compressor (F6) turns a gas into its liquid at 4:1 where one exists (Petroleum Gas -> LPG) and fills Gas Cylinders.

### Cold (new requirement, like heat)

- `fluids/cold/ColdLevel`: NONE, CHILLED, FROZEN, CRYOGENIC. A **Cold Plate** (Steel) is the source: a block with a fill-only 4000 mB tank and blockstate `cold`. Coolant -> CHILLED (returns Spent Coolant 1:1 into its output tank), Chilled Brine -> FROZEN (returns Brine), Liquid Nitrogen -> CRYOGENIC (boils off into Nitrogen gas, 1:4). Drain: 10 mB per 20 ticks of work (only while a neighbour demands cold, like the Heat Exchanger's `HeatDemander`; add a `ColdDemander` interface).
- Machines read the best Cold Plate on any of the 6 sides (`ColdLevel.around(level,pos)`, cached on lazy tick / neighbour change). Readers: the Distillation Column (new `cold` recipe field, see below), the Cryo Chiller (new optional `cold` field on `chilling`), the Reactor, the Polymerizer and the Electrolyzer (cooling boosts).
- **Distilling `cold`**: add `cold` (none/chilled/frozen/cryogenic) to `DistillingParams.Extras`, the network codec, `validate()` (a recipe may have heat OR cold, never both), `heatSatisfied` -> a new `conditionsSatisfied(heat, cold)`, `findRecipe` ranking, `heatDemand()` (NONE for cold recipes), the NEEDS_HEAT text ("Needs cold: Frozen"), goggles and `DistillingCategory` (a blue snowflake bar instead of the heat bar). The Column scans cold from its 4 horizontal sides and below.
- **Built in F1b** (`fluids/cold/`): `ColdLevel` (enum NONE / CHILLED / FROZEN / CRYOGENIC, `satisfies`, `CODEC`, `of(BlockState)`, `around(level, pos[, sides])`, `byOrdinal`), `ColdDemander` (`coldDemand()`), `ColdPlates` (holder: block, item, BE type, Display Source `cold_plate`), `ColdPlateBlock` (blockstate `cold` = none / chilled / frozen / cryogenic; a container click fills the input or drains the output), `ColdPlateBlockEntity`, `ColdPlateDisplaySource`. The Cold Plate (crafting `recipe/crafting/fluids/cold_plate.json`: 4 `#c:plates/steel` in the corners, Fluid Tank, Thermal Mechanism, 2 Packed Ice, 1 Blue Ice) has a fill-only 4000 mB input tank (Coolant, Chilled Brine, Liquid Nitrogen: `ColdPlateBlockEntity.COOLINGS`) and a drain-only 4000 mB output tank. It asks its 6 neighbours for a `ColdDemander` every 5 ticks; while one demands cold the fluid gives, it drains 10 mB per 20 ticks of work and returns 10 mB Spent Coolant (Coolant), 10 mB Brine (Chilled Brine) or 40 mB Nitrogen gas (Liquid Nitrogen, 1:4). The `cold` state is the level of the input fluid (at least 10 mB) whether working or not, EXCEPT while the output is full: then the plate reports "Output full", stops, and its state drops to none so machines beside it wait (otherwise they would run free). Goggles and Display Source: cold level, status, both tanks.
- **Distilling and Chilling `cold`**: as built, see `guide/systems/industry.md` (Distillation Column and Cryo Chiller bullets). Chilling's `cold` needed custom params (`ChillingParams`) and its own serializer, because `ChillingRecipe` was a `StandardProcessingRecipe`.
- **Cooling Tower** (Steel, F5): turns Spent Coolant back into Coolant with 100 mB Water make-up per 1000; steam plume particles.

## Oil deposits (F2, built; `fluids/crude/`, generator `tools/fluids/gen_oil_blocks.py`)

Holder `CrudeWorks` (blocks, items, block entity types, `Feature` register, Display Sources; hooked from `FluidExpansion` init / register / commonSetup / registerCapabilities / tabItems and `CrudeWorksClient.init` from `FluidExpansionClient`).

- `OilDeposit(capacityBuckets, remainingMb (long), sour, richness)` (capacity 0 = none; `sizeClass()` 0..4 with the Surveyor thresholds). `OilDeposits`: the chunk `AttachmentType` `oil_deposit` (codec-serialised, written only when a well or `get` touches a chunk). `roll(seed, ChunkPos, centreBiome)` is deterministic: `RandomSource.create(seed ^ chunkPos.toLong() * 0x9E3779B97F4A7C15)`, 1 in 6 (1 in 3 when the centre biome is in the biome tag `createevenmorerecipes:oil_rich` (`tags/worldgen/biome/oil_rich.json`): `#is_badlands`, `#is_ocean`, `#is_beach`, desert, swamp, mangrove swamp), capacity 50-500 B, richness 0.5-1.5, 35% sour. `has(seed, pos, biome)` is `roll(...).exists()` (world gen). The centre biome is the one at the chunk's middle block, y 63, read from the biome source (`centreBiome`, no chunk needed; the seep feature reads `level.getBiome` at the same point, same value). `peek(level, pos)` reads the attachment if the chunk is loaded and has it, else rolls (never loads, never writes); `get` writes on first touch. `drain(level, chunk, wantMb)` returns what came out: the full amount while `remainingMb > 0` (capped at what is left), `want x 0.1` (`TRICKLE`) with no deduction once empty.
- **Oil Seeps**: `OilSeepFeature` (registered as `createevenmorerecipes:oil_seep`) places 3-6 Crude Oil sources on the nearest ground columns within 3 blocks of its origin (same height +-1, solid, not under or in a fluid), then each horizontal neighbour of a pool block becomes a Bitumen source with 30% chance. Only where `OilDeposits.has` for its chunk. Data: `worldgen/configured_feature/oil_seep.json`, `worldgen/placed_feature/oil_seep.json` (`rarity_filter` chance 12, `in_square`, `heightmap WORLD_SURFACE_WG`, `biome`), `neoforge/biome_modifier/oil_seeps.json` (`neoforge:add_features`, `#oil_rich`, step `lakes`). Chance 12 (not 40) because only about a third of the chunks of an oil-rich biome have a deposit: about 1 seep per 36 chunks in those biomes.
- **Seismic Charge** (`seismic_charge`): gunpowder + iron nugget + clay ball -> 4. **Seismic Surveyor** (Cast Iron, `POWERED`): right-click with a charge adds it to the buffer (up to 16, also an item capability that only accepts charges) and starts a scan; a redstone pulse (rising edge) starts one from the buffer; empty-hand right-click prints the last report. A scan thumps (sound + `POOF` particles every 20 ticks) for 100 ticks, then reads the 5x5 chunks centred on its own with `peek` and stores `sizes[25]`, a sour bit mask and its own chunk's capacity / remaining mB / richness / sour in NBT. Chat goes to players within 16 blocks (`SableCompat.distanceSqr`): title, 5 rows (`·` none, `s` small <150 B, `m` <300, `L` <450, `H` huge; a trailing `*` and gold colour for sour, green for sweet), own chunk lines, legend. The same rows are in goggles and in the Display Source (rows, then own-chunk lines). Sizes use the deposit's capacity, not what is left.
- **Wellhead** (Cast Iron): 8000 mB output tank (any fluid by `pump`, drain only from pipes and buckets) and 2000 mB Drilling Mud tank (fill only, mud only), one combined `IFluidHandler` on every side. Holds the last well report (deposit, rate, status: IDLE, PUMPING, SLOW, FULL, OTHER_WELL, DRY), synced at most once a second or at once on a status change; goggles and the Display Source (tank, rate, deposit) read it.
- **Pumpjack / Steel Pumpjack** (`PumpjackBlock`, a `HorizontalKineticBlock`; the shaft runs along FACING's axis; placing needs a Wellhead directly below and room above): the lower block owns the kinetic block entity, the upper `PumpjackTopBlock` (`pumpjack_top`, `steel_pumpjack_top`, no item, empty loot) is the frame; breaking either removes both. Every 10 ticks the lower block pumps: rate `base x richness x |RPM|/64 x (1.5 with mud)` mB/s, base 125 (Cast Iron) or 250 (Steel); nothing under 16 RPM; stops while the Wellhead's tank is full or holds another fluid; a drained deposit gives 10%. The rate is accumulated as a double and moved into the tank as whole mB (the deposit loses what was pumped). Sour deposits give Sour Crude, sweet Crude Oil. Stress 8 / 16 SU per RPM. **One active Wellhead per chunk**: `WellClaims` (a static map dimension + chunk -> claiming Wellhead position + last active tick; a claim lapses after 200 ticks, or when the block entity is gone or its chunk unloaded); the second reports "Another well drains this chunk".
- **Drilling Mud**: with mud available (Wellhead tank non-empty, or a running Mud Pump with mud beside it) the rate is x1.5; the mud cost is 5 mB per 100 mB pumped from the Wellhead's tank, or 2.5 per 100 mB from the Mud Pump (preferred when running), carried as a fractional debt between cycles.
- **Mud Pump** (C9, Cast Iron, kinetic, 4 SU per RPM, shaft along FACING's axis): 4000 mB Drilling Mud tank, fill only; it counts as supplying while its speed is not 0 and it holds mud; any of the 4 horizontal neighbours of a Wellhead.
- **Client**: `CrudeWorksClient`: the walking beam (partial models `block/pumpjack/beam`, `block/steel_pumpjack/beam`, written for a head pointing south, pivot at the upper block's centre) is drawn by a `ShaftRenderer` subclass on the Pumpjack's block entity (angle `16 x sin(time x speed x 0.3 deg)`); the shaft itself by Create's `ShaftVisual` under Flywheel, with `skipVanillaRender` false so the renderer keeps drawing the beam. The Mud Pump has a plain `ShaftRenderer` and `ShaftVisual`.
- Recipes (shapeless, `recipe/crafting/fluids/`): Pumpjack: 2 Cast Iron Fluid Pipes + 3 Cast Iron plates + Thermal Mechanism + Shaft + Mechanical Pump; Steel Pumpjack: Pumpjack + 4 Steel plates + 2 Steel bolts; Wellhead: Fluid Tank + 4 Cast Iron plates + Fluid Valve; Surveyor: 4 Cast Iron plates + Thermal Mechanism + Note Block + Compass; Mud Pump: Mechanical Pump + 2 Cast Iron plates + Fluid Tank.
- Testing (temporary game tests, deleted): see the Status line.
- Renewable routes: Oil Shale (Jaw Crusher: Tuff 10%, Deepslate 5%) -> Pyrolysis Retort -> Shale Oil; biomass -> Autoclave -> Bio-Crude. Both distill into fewer fractions than Crude Oil.

## Machines

Siblings to copy (from the research of 2026-12-08):
- Kinetic machine with fluid in and out on the Workshop base: **Cryo Chiller** (`industry/chiller/`, `MachineLayout.items(..).withInputTank(..).withOutputTanks(..)`, `LAYOUT.compressed()`).
- Kinetic + heat from below: **Rendering Vat / Pressure Cooker** (`millworks/kitchen/HeatedKitchenBlockEntity`).
- Non-kinetic heated, own BE: **Pot Still** (`frontier/still/`), **Steel Crucible** (`industry/crucible/`).
- Two fluid inputs: **Stabilizing Bath** (`redstone/bath/`, own `SmartBlockEntity`, 2 input tanks + output). The Workshop base has only one input tank.
- Parallel / Routed: **Coil Winder** (`hardware/coil/`) / **Infuser** (`redstone/infuser/InfuserTiers`); fluid lanes: `redstone/bath/ParallelStabilizingBathBlockEntity` + `BathTiers`.
- Tower: **Distillation Column** level scan. Gas storage multiblock: **Gasometer** (`millworks/gas/`, ConnectivityHandler `.Fluid`) widened like the **Steel Silo** (`infrastructure/storage/`).
- Train filling: **Water Crane** (`millworks/railway/WaterCraneBlockEntity`) + `TrainLoadingChuteBlockEntity` modes. Mounted fluid storage: **Steel Drum** (`infrastructure/storage/InfraStorage`, `DrumMountedStorage`).
- Registration: one sub-holder per machine (static fields on `CreateEvenMoreRecipes.BLOCKS/ITEMS/BLOCK_ENTITY_TYPES`), one line in `FluidExpansion.init/commonSetup/registerCapabilities/tabItems`, one `XClient.init(bus)` line in `FluidExpansionClient`, one JEI line in `FluidExpansionJEI`. Display Source: `Workshop.MACHINE_DISPLAY_SOURCE` for base machines.

Recipe types are `WorkshopRecipeType.create(name, ...)` unless stated; JSON under `recipe/<type>/` (this update's own types) or `recipe/<type>/fluids/` (existing types).

### Bronze (F3; every recipe has a Thermal Mechanism)

| # | Block | Kind | Function |
|---|---|---|---|
| B1 | **Tree Tap** | passive, on a log face | Every 200 ticks: 25 mB into the tap's pot (1000 mB, pipes drain it) if the log belongs to a living tree (leaves within 4 blocks). `tree_tapping` recipes: block tag -> fluid (`#minecraft:jungle_logs` Latex, `#spruce_logs` Pine Resin, birch / oak / dark oak Tree Sap). Rain x1.5. |
| B2 | **Fermentation Vat** (+ Compressed) | non-kinetic, own BE | 8000 mB tank + 4 item slots + output tank, slow (1200-2400 ticks). `fermenting`: apples + water -> Cider, honey + water -> Mead, Cider -> Vinegar, sugar / wheat -> Mash boost (existing Mash). Byproduct CO2 into a gas output tank. |
| B3 | **Evaporation Pan** | passive, 1 block, open sky | Seawater / Brine / Tree Sap evaporate in daylight (x2 with heat below): `evaporating`: 1000 Seawater -> 2 Salt, 1000 Brine -> 4 Salt, 1000 Tree Sap -> 100 Maple Syrup. |
| B4 | **Seawater Intake** | kinetic pump block | Only in ocean / beach biomes and touching water: 250 mB/s Seawater at 64 RPM. |
| B5 | **Settling Tank** | passive, own BE, 8000 mB in | `settling` (600-1200 ticks): separates into 2 output tanks + 1 item slot. Seawater 1000 -> Brine 600 + Water 400; Crude Oil 1000 -> Crude Oil 900 + Brine 100 (water knockout); Milk 1000 -> Cream 250 + Water 700; Spent Oil 1000 -> Spent Oil 800 + 1 Oil Sludge (fuel item). |
| B6 | **Inline Fluid Mixer** | pipe block, 2 inputs | Two side inlets, one outlet; `blending` recipes (exactly 2 fluids in, 1 out, fixed ratio, no items): Coolant = Distilled Water 750 + Glycerin 250; Base Oil 500 + Plant Oil 500 -> Gear Oil 1000. Varnish needs Rosin, so it is a Mixer recipe. |
| B7 | **Dip Tank** (+ Compressed, Parallel, Routed) | belt-side processing like a Spout over a depot or belt | 4000 mB bath; `dipping`: 1 item + fluid -> item. Varnish 50 -> varnished planks / stairs / slab; Latex 100 + Waterproof Canvas -> Rubberised Canvas; Hydrochloric or Sulfuric Acid 25 -> any oxidised copper block back to plain. |
| B8 | **Vulcanizer** | heated (Basin rules below), own BE | `vulcanizing`: 250 Latex + 1 Sulfur -> 2 Rubber; Propylene route (F5) makes Synthetic Rubber Blend -> Rubber. |
| B9 | **Hose Reel + Hose** | block + item | A Hose item links two fluid ports up to 16 blocks apart (click A then B; drawn as a sagging rope, like Create's chain conveyor rendering is too heavy: use a simple catenary of quads); the reel is a pipe endpoint that moves 500 mB/s with no network merging. Corrosion-proof. Breaks if the ends move (no contraptions). |
| B10 | **Bottling Machine** | kinetic, Workshop base | Runs Create `filling` recipes in batches (bottles, buckets, canisters, Gas Cylinders) from a 4000 mB tank; 4 at a time. |
| B11 | **Lye Leacher** | passive hopper-like | Wood Ash (new item: from the Brazier, Coke Firebox, Incinerator, Combustion Engine solid fuel 10%) + water dripping -> Lye 100 mB per ash. |
| B12 | **Condensing Coil** | upgrade block on top of a Pot Still / Copper Kettle / Mercury Still | Pot Still +25% speed and recovers 10% extra Distilled Water; Kettle: reuses 25% of its water. |

### Cast Iron (F4)

| # | Block | Kind | Function |
|---|---|---|---|
| C1 | **Pumpjack + Wellhead** | kinetic multipart | F2. |
| C2 | **Seismic Surveyor** | block | F2. |
| C3 | **Pyrolysis Retort** (+ Compressed in F10; base built in F4a) | heated, own BE (Crucible sibling) | `pyrolysis`: closed dry distillation. Logs -> Charcoal 1 + Pyroligneous Acid 250 + Wood Gas 250; Coal -> Coke 1 + Coal Tar 200 + Coal Gas 300; Oil Shale -> Shale Oil 250 + Shale Ash (slag-like item); Bark Mulch -> Bio-char + Wood Gas. Heated / Superheated. |
| C4 | **Sulfur Burner** | own BE, fuel-less (burns sulfur) | Molten Sulfur 100 mB or 1 Sulfur + Oxygen (optional, x2 rate) or air -> Sulfur Dioxide 400; it is a Heated heat source for the block above while burning (`BlazeBurnerBlock.HEAT_LEVEL` = KINDLED). |
| C5 | **Flue Gas Scrubber** | attaches on top of a Smokestack / Coke Oven valve / Blast Furnace top | Every 100 ticks of the host working: 50 mB CO2 + 10 mB Sulfur Dioxide into its tank; with 10 mB Lye per cycle the SO2 becomes 1 Gypsum per 5 cycles instead (Gypsum: Drilling Mud and Slag Cement). Smokestack draft unchanged. |
| C6 | **Glass Tank Furnace** | heated, own BE | `glass_melting`: sand + Soda Ash -> 250 Molten Glass (Superheated, or Heated with 2 Soda Ash); cullet (any glass) -> 250 Molten Glass (Heated). Feeds the Sand Caster (glass casts: 250 mB -> 1 Glass, 250 mB -> 6 panes) and the Glassworks (Molten Glass instead of sand, 2x speed). |
| C7 | **Concrete Mixer** (+ mountable on contraptions) | kinetic drum, Workshop base | `concrete_mixing`: Cement or Slag Cement + sand + gravel + 1000 Water -> Liquid Concrete 1000 (Cement: Pottery Kiln, limestone + clay). Colour is applied in the Formwork, so there is one concrete fluid. On a contraption it keeps mixing (MovementBehaviour) so it can travel. |
| C8 | **Formwork** | block | Fill with 250 mB Liquid Concrete (Spout or pipe) -> after 600 ticks becomes Poured Concrete; a dye in its slot -> coloured; a Steel Rod placed in it first -> Reinforced Concrete. |
| C9 | **Mud Pump** | kinetic | Drilling Mud comes from the Mixer; the Mud Pump injects it into an adjacent Wellhead at 2x efficiency (2.5 mB per 100 mB pumped instead of 5). |
| C10 | **Pipe Heater** | pipe block | Viscosity, F1. |
| C11 | **Molten Salt Thermal Store** | Gasometer-like column, 16000 mB/block, height 8 | Holds Molten Salt. Top face is a heat source: while Molten Salt is drained (10 mB per 60 ticks of work, `HeatDemander` like the Heat Exchanger) it gives Superheated; drained salt becomes Salt items in its 9-slot buffer. Charging: a Solar Receiver (Quartz Q7b) touching it melts Salt items in its input slot into Molten Salt; the Steel Crucible makes Molten Salt too. A heat battery: charge by day, discharge by night. (F9) |


#### As built (F4b): C6, C7, C8, C11

Packages `fluids/glass/`, `fluids/concrete/`, `fluids/thermal_store/` (holders `GlassTankFurnaces`, `ConcreteWorks`, `ThermalStores`), hooked through the one aggregator `fluids/CastIronB` (init / register / commonSetup / registerCapabilities / tabItems) and `fluids/client/CastIronBClient`; JEI `compat/jei/fluids/CastIronBJEI` (hooked in `FluidExpansionJEI.addCategories` / `register`); assets `tools/fluids/gen_cast_iron_b.py` (textures `textures/block/cast_iron_b/`, models `models/block/cast_iron_b/`, blockstates, item models, loot tables, and it appends the blocks to `mineable/pickaxe`, `mineable/axe` and `needs_iron_tool` once). Crafting recipes `recipe/crafting/fluids/<id>.json`; all four crafting recipes are shapeless.
- **Glass Tank Furnace** (`glass_tank_furnace`): `GlassTankFurnaceBlockEntity` is a trimmed Steel Crucible: 4 input slots (only items some recipe uses), one 8000 mB tank that pipes can only drain (fill refused), `HeatDemander`, heat of the block below read like the Crucible (`AutoclaveHeat`), 1 progress per tick, stalls with full progress while the 250 mB result does not fit. Blockstate `lit` (set while it makes progress) gives light 13 and the glowing model; the Molten Glass pool is a BER (`GlassFurnaceClient`). Recipe type `glass_melting` (`GlassMeltingRecipe`, max 4 items in, exactly 1 fluid out, `heat_requirement`, `processing_time`): `recipe/glass_melting/`: `sand_soda_ash_superheated` (`#c:sands` + 1 Soda Ash, Superheated, 100 ticks), `sand_soda_ash_heated` (`#c:sands` + 2 Soda Ash, Heated, 140), `cullet_heated` (`#c:glass_blocks`, Heated, 60), each 250 mB Molten Glass. A Heated burner with sand + 1 Soda Ash shows "Needs more heat"; with 2 Soda Ash it picks the Heated recipe. Goggles reuse the Crucible's lang keys; the Display Source (`glass_tank_furnace`) has Everything / Status / Tank. Mechanical Arm point.
- **Concrete Mixer** (`concrete_mixer`): `ConcreteMixerBlockEntity extends WorkshopMachineBlockEntity`, layout 4 input slots, no item output, 4000 mB input tank (only fluids a recipe takes: water), one 8000 mB output tank (drain only), 6 SU per RPM. Recipe type `concrete_mixing` (`ConcreteMixingRecipe`): `recipe/concrete_mixing/cement.json` and `slag_cement.json`: 1 Cement / Slag Cement + 2 `#minecraft:sand` + 2 `minecraft:gravel` + 1000 mB water -> 1000 mB Liquid Concrete, 200 ticks at 16 RPM. The drum is a partial (`block/cast_iron_b/concrete_mixer/drum`, two overlapping boxes, the second rotated 45 degrees) turned by `SpinningPartRenderer` (BER) and a Flywheel visual (`ConcreteClient`). **Contraption mixing (MovementBehaviour) is not built** (optional in the brief). Workshop `MACHINE_DISPLAY_SOURCE`.
- **Formwork** (`formwork`): half-height block, `FormworkBlockEntity`: 250 mB tank that fills only with Liquid Concrete (pipes, Spout-style handlers and fluid containers; nothing drains it) and a one-slot dye holder (a funnel or arm can load dyes; right-click with a dye loads, empty hand takes it back). While the tank is full `settingTicks` counts to 600, then the block becomes `<colour>_concrete` of the dye (light gray without one) and one dye is used up. `FormworkBlockEntity.resultBlock()` carries the **TODO F11 hook**: Reinforced Concrete (a Steel Rod in the slot) picks its block there. The wet level is a BER (`ConcreteClient.FormworkRenderer`). Not verified: that Create's Spout fills it (it exposes the fluid capability; a pipe works).
- **Molten Salt Thermal Store** (`molten_salt_thermal_store`): `ThermalStoreBlockEntity` is a Gasometer-style column (`ConnectivityHandler`, `IMultiBlockEntityContainer.Fluid`, 1 wide, max 8 high, 16000 mB per block, Molten Salt only; pipes may fill and drain). Block properties `part` (single / bottom / middle / top) and Create's `blaze` (`HEAT_LEVEL`): the TOP block is SEETHING while the store serves (light 13), every block is reset to NONE when the column changes. The controller looks every 20 ticks at the block above the top: a `HeatDemander` (Steel Crucible, Glass Tank Furnace) or, through `HeatDemand.required`, a Basin, demanding Heated or Superheated makes it serve (and it needs 10 mB); every 60 ticks of work 10 mB are drained and every 250 mB drained put 1 Salt in the 9-slot extract-only buffer (lost if full). It never heats boilers. Charging: every 40 ticks, 1 Salt from the input slot becomes 250 mB if it fits and either a `SolarReceiverBlock` whose `blaze` is not NONE touches any block of the column (all faces except the column itself) or the block below the bottom reads SEETHING. Item handler on every block: slot 0 is the Salt input (insert Salt only), slots 1-9 the buffer (extract only). Empty hand takes the buffer (else the input); holding Salt loads the input; fluid containers fill / drain. When a controller stops being one (columns merge) its items are dropped. A comparator reads the fill. Display Source `molten_salt_thermal_store` (Everything / Stored / Status). Renderer on the controller draws the salt over the whole column (`ThermalStoreClient`, cell inset 2/16 like the models). Numbers quoted in the lang block (`block.*.tooltip.*`, `info.fluids.thermal_store`, `info.fluids.formwork`) and the JEI info pages.
- **Tests** (temporary, deleted): Superheated burner + sand + Soda Ash gives exactly 250 mB Molten Glass and the tank refuses fill; a Heated burner runs cullet and leaves the Superheated recipe in NEEDS_HEAT; Mixer on a Creative Motor makes 1000 mB Liquid Concrete and uses the water (output refuses fill); two Formworks become light gray and (blue dye) blue concrete and refuse water; a 2-block store with 1000 mB salt makes the top SEETHING, a Steel Crucible above melts magma into lava while the store loses multiples of 10 mB, the bottom block stays cold; a 2-block store over a Superheated burner melts 2 Salt into 500 mB and refuses dirt; a store serving a Glass Tank Furnace with cullet leaves 1 Salt in the buffer after 250 mB. Not tested: a Basin above a store, Solar Receiver charging (the neighbour check is the same code path as the burner but not run), Sable, contraptions.

### Steel (F5; Chemical Mechanism)

**Chemical Mechanism**: sequenced assembly on a Thermal Mechanism: Rubber Gasket (Vulcanizer, Bronze tier), Steel Bolt, Glass Pane, `c:flanges/cast_iron` -> 1. It must not need anything made by a machine it gates (no PVC, no Plastic). Gates every Steel chemistry machine below.

| # | Block | Kind | Function |
|---|---|---|---|
| S1 | **Chemical Reactor** (+ Compressed, Parallel, Routed) | kinetic, own BE (Bath sibling) | `reacting`: up to 3 fluid inputs (3 x 4000 mB tanks), 2 item inputs + 1 **catalyst** slot (not consumed, a `catalyst` ingredient field: worn by `catalyst_wear` uses per item durability), up to 2 fluid + 2 item outputs; `heat_requirement` (incl. `ultra`) or `cold`. The update's workhorse: Sulfuric Acid (contact), HCl, Nitric Acid, Formaldehyde, Phenol, Bakelite resin, brine softening, hydrogen drying, Claus sulfur, PVC resin, Etching Acid dilution. |
| S2 | **Electrolyzer** (+ Compressed) | kinetic, very high stress (32 SU/RPM), Workshop base with 2 output tanks | `electrolyzing`: Purified Brine 1000 -> Chlorine 500 + Crude Hydrogen 500 + Lye 250; Distilled Water 1000 -> Crude Hydrogen 1000 + Oxygen 500; No molten-salt electrolysis (no sodium metal). Needs Copper electrodes (item, wears). Cold Plate CHILLED: +50% speed. |
| S3 | **Hydrotreater** | kinetic, own BE, 2 inputs | `hydrotreating`: Sour Crude 1000 + Dry Hydrogen 50 -> Crude Oil 950 + H2S 100 (Superheated, **Zeolite Catalyst**: clay + Lye + quartz in the Autoclave, 64 uses); Spent Oil 1000 + Dry Hydrogen 50 -> Base Oil 700 (re-refining). |
| S4 | **Steam Cracker** | heated (Superheated) own BE, Crucible-like | `steam_cracking`: Naphtha 1000 + Water 200 -> Ethylene 400 + Propylene 200 + Benzene 100 + Fuel Gas 100; Petroleum Gas 1000 -> Ethylene 600 + Propylene 200; Bitumen 1000 (Ultra) -> Diesel 300 + Gasoline 200 + Coke. |
| S5 | **Polymerizer** (+ Compressed) | kinetic, Workshop base | `polymerizing`: Ethylene 1000 -> 4 Polyethylene Pellets; Ethylene + Chlorine -> PVC Resin; Propylene -> Synthetic Rubber Blend; Phenol + Formaldehyde -> Bakelite Resin. Pellets / resins -> Extruder / Stamping Press -> Plastic Sheet, PVC Pipe item, Bakelite parts. CHILLED +25%. |
| S6 | **Prilling Tower** | tower (Column-style scan, 2-6 segments) | `prilling`: Ammonium Nitrate solution (Reactor: Ammonia + Nitric Acid) -> Ammonium Nitrate prills; taller = more per run. Prills: fertilizer (Bulk Growing / Liquid Fertilizer alt), **Smokeless Powder** (with nitrocellulose: paper + Nitric + Sulfuric) as a gunpowder substitute in TaCZ ammo recipes. |
| S7 | **Cooling Tower** | tower (2-8 segments) | F1 / F9: Spent Coolant -> Coolant, 250 mB/s per segment; vapour plume. |
| S8 | **Fluid Loading Arm** | `StackedBlock` (2 parts, bottom owns the BE), Water Crane sibling; **built (F5c)** | Any fluid; 8000 mB tank, pipe-fed from every side of the base (fluid capability on the bottom BE). `mode` blockstate property LOAD / UNLOAD on both parts, flipped by a wrench (sneak-wrench dismantles the whole arm, dropping one item). Every 10 ticks (`INTERVAL`) it looks for a stopped carriage (`RailUtil.carriages` / `isStopped`) in a box 1-3 blocks (`REACH`) out along FACING, 1 block either side, 3 below to 1 above the post, and moves up to 1000 mB (`PER_PULSE`) with `getStorage().getFluids()`: simulate, then execute exactly what fits; `IllegalStateException` (storage not ready) is skipped. LOAD: tank to carriage. UNLOAD: carriage to tank (asks the carriage for the tank's fluid if the tank holds one, otherwise for whatever it offers first; a different fluid is refused). Comparator = tank fill 0-15 (readable from either part). Goggles: mode, tank, last transfer. The boom is `FluidLoadingArmRenderer` (BER, partial `block/fluids/fluid_loading_arm_boom` registered in `SteelCClient`): pitched about the post from folded up (-55 deg) to lowered (+25 deg) with a `LerpedFloat` chasing `working` (synced), stretched 1.6x. Crafting: Thermal Mechanism + 4 `#c:plates/steel` + 2 `create:fluid_pipe` + `create:fluid_tank` + `create:mechanical_pump` (shapeless). The tank contents are not kept when the arm is broken (like the Water Crane). |
| S9 | **Rail Tank** (+ Compressed) | Steel Drum copy; **built (F5c)** | One block (`RailTankBlock`, `axis` = `HORIZONTAL_AXIS`), one BE class with two BE types; capacity comes from the block: Rail Tank 64000 mB, Compressed Rail Tank 512000 mB. Fluid kept on the item as the Canisters' `fluid_content` data component (loot copies it from the BE; `RailTankItem` shows it, bar and tooltip reuse the Steel Drum's `tooltip.createevenmorerecipes.steel_drum.*` keys). Mounted storage: `RailTankMountedStorage` (`WrapperMountedFluidStorage<FluidTank>`, codec capacity + fluid) and `RailTankMountedStorageType`, one type `createevenmorerecipes:rail_tank` in its own `MountedFluidStorageType` register (registered on the bus by `RailTanks.register`) and `MountedFluidStorageType.REGISTRY.register(block, type)` for both blocks in `RailTanks.commonSetup`. Unmounting writes the fluid back and calls `onFluidChanged`. Gas-rated: the tank has no gas rule of its own (the rule only restricts Create and tiered tanks). Comparator = fill. Model: octagonal prism (flat to flat 14 px, four boxes, two rotated 45 deg) with two hoops, a hatch on top and an underframe with bolsters; the Compressed one has orange (Blazesteel) hoops and hatch. Crafting: Rail Tank = 6 `#c:plates/steel` + `steel_fluid_tank` + 2 `#c:bolts/steel` (shapeless); Compressed = Rail Tank + 2 `blazesteel_sheet_block` + Thermal Mechanism. |
| S10 | **Air Intake** | kinetic, F6 | 500 mB/s Compressed Air at 64 RPM, needs 3x3 of air in front. |
| S11 | **Gas Compressor** (+ Compressed) | kinetic, Workshop base, F6 | `gas_compressing`: Petroleum Gas 4000 -> LPG 1000; CO2 4000 -> 1 Dry Ice; any gas -> fills a Gas Cylinder in its slot. |
| S12 | **Gas Cylinder** | item (canister-like, 4000 mB of gas, `CanisterItem` sibling) and placeable block form | Holds only gases; plugs into the Oxy-Hydrogen Burner and Gas Lamps. Steel; Compressed cylinder 32000 mB. |
| S13 | **Horton Sphere** | multiblock gas store (Gasometer + Silo width) 2x2 to 3x3, height up to 3 per width, 64000 mB per block, gases only, drawn as a sphere-ish model on legs (ConnectivityHandler part models) | F6. |
| S14 | **Cold Plate** | block | F1 Cold. |
| S15 | **Oxy-Hydrogen Burner** | heater | F7. |

## Steel F5a as built (Chemical Mechanism, Chemical Reactor, Electrolyzer)

- **Chemical Mechanism**: `sequenced_assembly/fluids/chemical_mechanism.json`, Thermal Mechanism base, 1 loop: deploy Rubber Gasket, `#c:bolts/steel`, Glass Pane, `#c:flanges/cast_iron`, press. No Plastic or PVC. Info page in `SteelAJEI`.
- **Chemical Reactor** (`fluids/reactor/`: `Reactors` holder, `ReactorBlock`, `ReactorBlockEntity`, `ReactingRecipe` / `ReactingParams`, `ReactorDisplaySource`, client `ReactorClient`): a copy of the Autoclave's design (shaft from the TOP, burner below, `AutoclaveHeat` incl. Ultra, `HeatDemander`, `LubricatedMachine`), 16 SU per RPM, needs 32 RPM, progress = |RPM| / 64 so `processing_time` is ticks at 64 RPM. Three 4000 mB input tanks (fill only: a fluid goes to the tank holding it, else an empty one, only fluids some recipe uses; unusable leftovers can be drained), two 4000 mB output tanks (drain only), 2 item input slots, 1 catalyst slot (limit 1), 9 output slots. Recipes with more ingredients are tried first. A run completes only if all results fit (stall rule). Compressed flag (constructor): 8x tanks, 2x speed, 18 output slots, 16 runs per cycle; F10 only registers a block + BE type (`ReactorBlock.getBlockEntityType`, stress 8x) and the Compressed JEI catalyst.
- **`reacting` recipes** (`recipe/reacting/`, hand-written): Create's processing JSON (`ingredients` mix up to 3 fluid and 2 item entries, a repeated item is a count; `results` up to 2 fluids and 2 items), `heat_requirement`, optional `"ultra": true` (implies superheated) and optional `"catalyst": <ingredient>`. The catalyst is not consumed: a damageable one takes 1 damage per run and breaks at full wear (Zeolite Catalyst: 64 runs). Without the catalyst the reactor shows "Needs its catalyst" and consumes nothing. Hand click: catalysts go to the catalyst slot, recipe items to the input slots; an empty hand takes the output buffer, then catalyst and inputs.
  - Recipes (200 ticks): `brine_softening`, `solvay` (heated), `sulfuric_acid` (heated, zeolite), `hydrochloric_acid`, `nitric_acid` (superheated, zeolite), `hydrogen_drying` (the only Dry Hydrogen recipe; returns 40 mB Etching Acid), `claus_sulfur` (heated, zeolite), `formaldehyde` (heated, zeolite), `phenol` (superheated, zeolite), `synthetic_lubricant` (superheated, zeolite), `nitrocellulose`, `smokeless_powder` (heated).
- **Electrolyzer** (`fluids/electrolyzer/`: `Electrolyzers`, `ElectrolyzerBlock`, `ElectrolyzerBlockEntity`, `ElectrolyzingRecipe`): Workshop base (shaft from below), `MachineLayout.items(1, 0).withInputTank(8000).withOutputTanks(3, 4000).withMinRpm(64)`, 32 SU per RPM. Input slot 0 is the electrode slot (only a Copper Electrode, limit 1; a click with one fits it); it only runs with an electrode, which takes 1 damage per run (128 runs). `processing_time` is ticks at 64 RPM (the base's 16 RPM reference is scaled by 4). `ElectrolyzerBlockEntity.coldBoost()` returns 1.0 and is multiplied into `speedMultiplier()`: the Cold Plate hook (+50%, F1/F9). Recipes `electrolyzing/brine` (Purified Brine 1000 -> Chlorine 500 + Crude Hydrogen 500 + Lye 250) and `electrolyzing/water` (Distilled Water 1000 -> Crude Hydrogen 1000 + Oxygen 500), 200 ticks.
- **Crafting** (`recipe/crafting/fluids/`): Reactor = Chemical Mechanism + 4 `#c:plates/steel` + 2 Fluid Tanks + Mechanical Mixer; Electrolyzer = Chemical Mechanism + 4 steel plates + 2 Copper Electrodes + Fluid Tank + Shaft; Copper Electrode = 1 `#c:ingots/copper` + 1 `#c:rods/iron` -> 1 (not 2: durability items do not stack, so a recipe result of 2 is invalid). The Zeolite Catalyst's recipe is F8's Autoclave recipe.
- **JEI**: `compat/jei/fluids/{SteelAJEI,ReactingCategory,ElectrolyzingCategory}` (hooked through `FluidExpansionJEI.addCategories` / `register`): the Reacting page shows the fluids, items and catalyst slot (tooltip "Not consumed. Wears by 1 per run."), outputs and Create's heat bar (Ultra recipes show the Extreme Blaze Burner); catalysts are the Reactor, Blaze Burner and Extreme Blaze Burner. Info pages for the Chemical Mechanism, Copper Electrode and Zeolite Catalyst.
- **Assets**: `tools/fluids/gen_steel_a.py` (textures `textures/block/fluid_expansion/{reactor,electrolyzer}_*.png`, models `models/block/fluid_expansion/`). The Reactor's half shaft is drawn by `ReactorClient` (renderer or Flywheel visual); both models are static.
- **Tested** with a temporary game test (deleted): the Reactor makes 1000 mB Purified Brine from Brine + Soda Ash unheated; with Sulfur Dioxide + Water on a Kindled burner it stays at "Needs its catalyst" with no output, then makes 500 mB Sulfuric Acid once a Zeolite Catalyst is in (damage 1); the Electrolyzer splits 1000 mB Purified Brine into 500 Chlorine / 500 Crude Hydrogen / 250 Lye with an electrode (damage 1) and does nothing without one. Run the same way again with a creative motor at 64 RPM and a creative Blaze Burner (`isCreative = true`).

## Oxy-Hydrogen line (F7)

No boss, about 12 steps over Bronze, Cast Iron and Steel:
1. Seawater Intake -> Seawater.
2. Settling Tank -> Brine.
3. Solvay route: Reactor (Brine + Ammonia + CO2 -> Soda Ash + Ammonium Chloride liquor) -> Soda Ash.
4. Reactor: Brine 1000 + 1 Soda Ash -> Purified Brine 1000 (softening).
5. Electrolyzer (32 SU/RPM, electrodes wear) -> Crude Hydrogen + Chlorine + Lye.
6. Sulfur Burner (Molten Sulfur) -> SO2 -> Reactor (SO2 + Water, Zeolite catalyst, Heated) -> Sulfuric Acid.
7. Reactor: Crude Hydrogen 1000 + Sulfuric Acid 50 -> **Dry Hydrogen** 900 (the only Dry Hydrogen recipe; the acid comes back as 40 mB Etching Acid).
8. Gas Compressor -> Gas Cylinders of Dry Hydrogen, or a Horton Sphere.
9. Air Intake -> Compressed Air.
10. Cryo Chiller on a **FROZEN** Cold Plate (Chilled Brine, itself from a Chiller on a CHILLED Coolant plate) -> Liquid Air.
11. Distillation Column, `cold: frozen`, 6+ levels: Liquid Air 1000 -> Liquid Nitrogen 700 (L1), Argon 10 (L4), **Liquid Oxygen** 200 (L6) (the only Liquid Oxygen recipe). Liquid Nitrogen then runs CRYOGENIC Cold Plates.
12. **Oxy-Hydrogen Burner** (Steel): Hardened Steel, Thermal + Chemical Mechanisms, Quartz Refractory Lining (Smoky quartz), 2 Ceramic Nozzles (Pottery Kiln, `kiln_firing`). Two input tanks (Dry Hydrogen, Liquid Oxygen) or Gas Cylinder slots. Burns 40 mB Dry Hydrogen + 5 mB Liquid Oxygen per 20 ticks while lit (redstone-off and fuelled); a Ceramic Nozzle in its slot wears 1 durability per 100 ticks (64 durability, 2 slots).
   - Blockstate: Create's `BlazeBurnerBlock.HEAT_LEVEL` (SEETHING when lit, NONE when not) **and** `ExtremeBlazeBurnerBlock.ULTRA` (true when lit). That makes every Ultra check count it: `AutoclaveHeat.of`, the Distillation Column, Autoclave, Pressure Forge, the `holdHeat` machines.
   - Block tag `fan_processing_catalysts/fluxing` (and `melting`), so **Bulk Fluxing works through it** (`FluxingFanType` checks the ULTRA property).
   - **No `BoilerHeater` entry**: boilers get no heat from it (the user chose machines + fluxing).
   - JEI: Ultra recipes list it as a second catalyst next to the Extreme Blaze Burner.

## Recipes on existing machines (F8, `tools/fluids/gen_fluid_recipes.py`)

The generator owns `recipe/<type>/fluids/` for every existing type and every new type's dir (`tree_tapping`, `fermenting`, `evaporating`, `settling`, `blending`, `dipping`, `vulcanizing`, `pyrolysis`, `glass_melting`, `concrete_mixing`, `reacting`, `electrolyzing`, `hydrotreating`, `steam_cracking`, `polymerizing`, `prilling`, `gas_compressing`), plus the fluid tags `flare_fuels` additions (it rewrites the file keeping the existing 12 entries), and runs the checks (no metal out, Blazesteel, Oxy-Hydrogen gate, no loops, every fluid has a producer and a consumer). Fuel tables are Java (`fluids/fuels/ExpansionFuels`, like `IndustryFuels`).

- **Distillation Column** (`distilling`; every one 1000 mB):
  - `crude_oil` (Heated): Bitumen 150 (L1), Fuel Oil 150 (2), Base Oil 100 (3), Diesel 200 (4), Kerosene 120 (5), Naphtha 120 (6), Gasoline 100 (7), Petroleum Gas 60 (8); 25% Paraffin Wax (item_levels 4).
  - `shale_oil` (Heated): Bitumen 250 (1), Fuel Oil 250 (2), Diesel 200 (4), Naphtha 100 (6), Petroleum Gas 50 (8).
  - `bio_crude` (Heated): Tar 200 (1), Fuel Oil 200 (2), Diesel 150 (4), Ethanol 100 (7), Fuel Gas 50 (8).
  - `coal_tar` (Heated): Bitumen 300 (1), Phenol 100 (3), Benzene 150 (5), Naphtha 100 (6); 50% Coke.
  - `pyroligneous_acid` (Heated): Distilled Water 400 (1), Acetic Acid 250 (2), Methanol 150 (4).
  - `liquid_air` (`cold: frozen`): Liquid Nitrogen 700 (1), Argon 10 (4), Liquid Oxygen 200 (6).
  - `coal_gas` (`cold: cryogenic`): Fuel Gas 500 (2), Crude Hydrogen 300 (6). Cheap hydrogen that is still crude and must be dried.
  - Cracking: `diesel_cracking` (Superheated) -> Gasoline 400 (7), Petroleum Gas 200 (8); `bitumen_cracking` (`ultra`) -> Fuel Oil 300 (2), Diesel 300 (4), Gasoline 150 (7).
- **Steel Crucible** (`crucible_smelting/fluids/`): Salt -> Molten Salt 250 (Heated); Sulfur -> Molten Sulfur 250 (Heated); sand + Soda Ash -> Molten Glass 250 (Superheated); Slag -> Molten Slag 250 (Superheated).
- **Blast Furnace / Bessemer**: optional Oxygen input (+25% speed) where their code allows a fluid boost; Molten Slag as a second output of the Bessemer instead of Slag items when a tank is attached. Only if cheap (Sonnet judges).
- **Autoclave**: Haber: Nitrogen 1000 + Crude Hydrogen 3000 (Superheated) -> Ammonia 2000; biomass (Bark Mulch / Rich Compost / kelp) + Water -> Bio-Crude 100 (Superheated); Zeolite Catalyst (clay + Lye + quartz).
- **Cryo Chiller** (`chilling/fluids/`): Compressed Air 1000 (`cold: frozen`) -> Liquid Air 100; Brine 1000 + Packed Ice (`cold: chilled`) -> Chilled Brine 1000; CO2 1000 -> Dry Ice 2.
- **Centrifuge**: Milk 1000 -> Cream 300 + Water 700 (faster than the Settling Tank); Sour Crude 1000 -> Sour Crude 900 + Brine 100.
- **Pot Still**: Pine Resin 1000 -> Turpentine 600 + 2 Rosin; Pyroligneous Acid 1000 -> Methanol 100 + Distilled Water 500 (the Column's route is better); Cider 1000 -> Apple Brandy 250 (bottled by the Bottler).
- **Rendering Vat**: Tallow + Lye -> Soap (item) + Glycerin; fish -> Fish Oil.
- **Oil Press**: cod / salmon / tropical fish -> Fish Oil.
- **Mechanical Mixer** (`mixing/fluids/`): Varnish (Turpentine 500 + Plant Oil 500 + 1 Rosin, Heated -> 1000), Drilling Mud (2 clay balls + 1 Gypsum + 1000 Water), Slag Cement (Slag + Gypsum), Etching Acid (Sulfuric Acid 250 + Water 750 -> Etching Acid 1000, versus sulfur + water's 500), Liquid Fertilizer (Ammonia 250 + Water 750). Cement is a Pottery Kiln recipe (limestone + clay).
- **Spout** (`filling/fluids/`): Varnish on planks (varnished), Latex on Waterproof Canvas -> Rubberised Canvas, Liquid Concrete into Formwork is the block's own logic.
- **Extruder / Stamping Press**: Polyethylene -> Plastic Sheet (2.5x cap does not apply: not metal), PVC Resin -> PVC Pipe item (PVC tier pipes: 8 per resin via Extruder), Rubber -> Rubber Gasket (new hardware part, `c:gaskets/rubber`) and Hose.
- **Fuel tables** (Java):
  - `CombustionFluidFuel`: Diesel (burn 30 per mB), Gasoline (36), LPG (32), Methanol (14), Fish Oil (10).
  - `HeatExchangerFuel`: LPG SEETHING 25; Coal Gas KINDLED 30; Wood Gas KINDLED 40; Diesel KINDLED 20.
  - `BurnerFluidFuel` (Blaze Burner, Bellows, Kettle, Kiln, Pipe Heater): Diesel, Methanol, Fish Oil, Wood Gas.
  - Flare Stack (`flare_fuels` tag): every new GAS fluid, plus Benzene and Methanol.
  - Gas Lamps (`lamp_gases` tag): Coal Gas, Wood Gas, LPG, Petroleum Gas; **Argon Lamp** decor runs on Argon.
- **Lubrication**: Base Oil 500 + Plant Oil 500 -> Gear Oil 1000 (mixing, Heated); Base Oil + Ethylene (Reactor, Superheated, Zeolite) -> Synthetic Lubricant (second route). Grease from Base Oil + Soap (Rendering Vat).
- **TaCZ** (`tacz/`): Smokeless Powder may replace gunpowder in the ammo recipes this mod generates (a second recipe each, same output), see `tacz.md`.
- **Redstone tie-in**: Sulfur Burner accepts the tag `createevenmorerecipes:sulfur` (Brimstone and Redstone Synthesis's Sulfur); Red Vapor is a `flare_fuels` entry already.

## New items

Salt, Salt Crust (block), Rubber, Rubber Gasket (`c:gaskets/rubber`), Synthetic Rubber Blend, Polyethylene Pellets, Plastic Sheet, PVC Resin, PVC Pipe (item), Bakelite Resin, Bakelite Sheet, Soda Ash, Gypsum, Cement, Slag Cement, Wood Ash, Soap, Rosin, Oil Shale, Shale Ash, Bio-char, Dry Ice, Zeolite Catalyst, Copper Electrode, Ceramic Nozzle, Seismic Charge, Pipe Patch, Corroded Pipe, Corroded Tank Plate, Ammonium Nitrate, Nitrocellulose, Smokeless Powder, Chemical Mechanism (+ Incomplete), Oil Sludge, Rubberised Canvas, Butter, Apple Brandy (bottle), Cider / Mead bottles (drinkable, short buffs), Maple Syrup bottle.

## PVC fluid tier (F5b)

- `FluidTier.Material.PVC(grade 0.5, baseBlock = Blocks.WHITE_CONCRETE (properties copied, strength 1), corrosionResistant = true, maxTemperature = 400 K)`; `FluidTier.PVC("pvc_", Material.PVC, false)` appended at the end. No Compressed PVC.
- Add `FluidTier.hasSteamEngine()` (false for PVC) and guard `FluidSet`, `TieredFluidsClient`, `TieredFluidPartials` so PVC registers no steam engine. The Smart Pump (after it merges) loops all tiers: add `pvc_` to its generator `PREFIXES`, giving a `pvc_smart_mechanical_pump`.
- **Melting**: in the Corrosion `randomTick` hook, a PVC block carrying a fluid at >= 400 K (`FluidType.getTemperature`; hot slurries 1300, molten 1500, lava 1300) melts: removed, drops 1 Plastic Sheet, spills like a leak. A PVC tank can't be a boiler (its random tick melts it if a heater is below).
- Textures: `tools/fluids/gen_pvc_textures.py` maps the Steel set onto a white / light grey plastic ramp (`F2F2EE` / `D8D8D2` / `B4B4AE` / `8E8E88`), like `gen_galvanized_fluid_textures.py`. Recipes: pipes from PVC Pipe items (Extruder), tank / pump / valve / smart pipe from Plastic Sheets + the Create block. Checklist: the Galvanized commit `df2e4090`.

## Coolant tiers and Thermal Store (F9)

- Cold Plate fuels and the Cooling Tower loop (F1). Bulk Freezing: a Cold Plate under the freezing catalyst at CRYOGENIC doubles Bulk Freezing speed (Frost booster rules in `quartz.md`).
- Molten Salt Thermal Store, C11.

## Machine tiers (F10)

Compressed (2x speed, 8x stress, `LAYOUT.compressed()` or the own-BE flag): Fermentation Vat, Dip Tank, Pyrolysis Retort, Chemical Reactor, Electrolyzer, Polymerizer, Gas Compressor, Steel Pumpjack is the Pumpjack's tier. Compressed recipes take the base machine + that material's sheet block + the tier's mechanism, as in `compressed.md`.
Parallel + Routed (Coil Winder / Bath pattern, `LANES` in `check_assets.py`): Chemical Reactor, Dip Tank, Electrolyzer, Fermentation Vat.

## Decor (F11, generators under `tools/fluids/`)

- `gen_varnished_wood.py`: Varnished planks, stairs, slab for the 11 vanilla wood sets + bamboo (36 blocks), made in the Dip Tank (Varnish) or Spout; stonecutting between shapes.
- `gen_concrete.py`: Poured Concrete in 16 colours (block, slab, stairs, wall: 64), Reinforced Concrete (blast resistance 1200; block, slab, stairs, wall), Concrete Barrier (Jersey barrier shape, grey and hazard-striped).
- `gen_plastic.py`: Plastic Block in 16 colours + Plastic Panel (thin) 16 + Bakelite Tiles.
- `gen_salt_decor.py`: Salt Block, Salt Bricks, Salt Lamp (light 12, pink salt tint).
- `gen_rubber_decor.py`: Rubber Flooring (black, ribbed), Checkered Rubber Mat.
- `gen_cladding.py`: Insulated Pipe Cladding (axis block, aluminium-foil look) in plain / banded.
- Argon Lamp (Bronze cage, violet glow) from F6 assets.

## Ponder and advancements (F12)

- Ponder scenes (structures `tools/ponder/fluids_*.py`, text `tools/gen_ponder_lang.py`): corrosion and Pipe Patch, viscosity and Pipe Heater, Cold Plate + cryogenic Column, Pumpjack + Surveyor, Tree Tap, Fermentation Vat, Evaporation Pan, Settling Tank, Dip Tank, Vulcanizer, Pyrolysis Retort, Sulfur Burner, Glass Tank Furnace, Concrete Mixer + Formwork, Thermal Store, Chemical Reactor, Electrolyzer, Steam Cracker, Polymerizer, Gas Compressor + Horton Sphere, Loading Arm + Rail Tank, Oxy-Hydrogen Burner.
- Advancements `advancement/fluids/` (triggers `fluids_<what>` in `fluids/FluidExpansionAdvancements`, like `FrontierAdvancements`): root (any bucket), black_gold (Crude Oil), surveyor, salt_of_the_earth, rubber, varnished, corroded (watch a pipe burst), patched, heated_pipes, cold_plate, liquid_air, cryogenic, chlor_alkali, sulfuric, plastic, pvc, haber, smokeless, horton, tank_car, oxy_hydrogen (goal), blazesteel_by_torch (challenge: Bulk Flux under an Oxy-Hydrogen Burner).

## Stages and agents

Dependency graph (run every stage whose inputs are done; each agent gets its own worktree from `fluid-expansion` and registers in its own sub-holder; lang as one contiguous block per stage):

| Stage | Content | Needs | Agent |
|---|---|---|---|
| F0a | `FluidExpansion` holder, `ExpansionFluids` (all ~60 fluids, buckets, `SealedBucketItem`, `ExpansionLiquidBlock` + effects), tags, client tints, JEI info pages, `FluidHazards` | — | Sonnet |
| F0b | `tools/fluids/gen_fluid_textures.py` (Kind textures, buckets, item models, liquid block states) | ids from this spec | Sonnet |
| F0c | Lang block for fluids / buckets / blocks / JEI info | ids | Haiku |
| F1 | Corrosion, Gases, Viscosity, Pipe Heater, Cold (`ColdLevel`, Cold Plate, distilling `cold`, chilling `cold`) | F0a | **Opus** (mixins) + Sonnet (Pipe Heater, Cold Plate BEs) |
| F2 | Oil deposits, seeps world gen, Surveyor, Pumpjack + Wellhead | F0a | Sonnet (Java), Sonnet (assets script) |
| F3a-c | Bronze machines B1-B12 split in 3 agents (B1-B4, B5-B8, B9-B12) | F0a | Sonnet each |
| F4a-b | Cast Iron C3-C9 + C11 (2 agents) | F0a | Sonnet |
| F5a-c | Chemical Mechanism + Reactor + Electrolyzer; Hydrotreater + Steam Cracker + Polymerizer + Prilling + Cooling Tower; Loading Arm + Rail Tank | F0a | Sonnet |
| F5b | PVC tier | F1 (melting hook), F5a (Plastic items) | Sonnet; Haiku for the hand-copied asset set |
| F6 | Air Intake, Gas Compressor, Gas Cylinder, Horton Sphere, Argon Lamp | F1, F5a | Sonnet |
| F7 | Oxy-Hydrogen Burner, Ceramic Nozzle, Blazesteel gate rewording | F5a, F6 | Sonnet + Opus review |
| F8 | `gen_fluid_recipes.py` + `ExpansionFuels` | F3-F6 types exist | Sonnet |
| F9 | Thermal Store, Bulk Freezing boost, Cooling Tower loop numbers | F1, F5 | Sonnet |
| F10 | Machine tiers (2-3 agents) | F3-F5 | Sonnet |
| F11 | Decor generators (3 agents) | F4 (Formwork), F5 (Plastic) items | Sonnet scripts, Haiku lang |
| F12 | Ponder (3 agents) + advancements (Haiku from a listed brief) | all | Sonnet / Haiku |

Every agent: `./gradlew compileJava`, `python3 tools/check_assets.py`, rerun its generators (git clean), and a temporary game test for machine logic (delete before committing). Opus: merge, full build, client launch log grep, CLAUDE.md generator bullets and the system table row.

## Agent brief (common to every build stage)

Every stage agent follows this on top of its own brief.

- **Worktree**: work only in the worktree and branch named in the brief; commit there with a message ending `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. No mixins (Opus owns `mixin/`), no edits to `createevenmorerecipes.mixins.json`.
- **Read first**: `CLAUDE.md` (all "Rules that cross systems"), this file ("Rules", "Machines" incl. "Siblings to copy", your rows, the "Recipes" entries of your machines), `fluids/FluidExpansion.java`, `fluids/ExpansionFluids.java`, `fluids/ExpansionItems.java` (shared items; Soap is Millworks' `createevenmorerecipes:soap`), and the guide files of any system you touch.
- **Registration**: one package per machine `fluids/<machine>/` with its own sub-holder (blocks, items, BE types, recipe types, `commonSetup` (stress, Display Sources, arm points), `registerCapabilities`, `tabItems`), hooked with ONE line each in `FluidExpansion`'s `init` / `register` / `commonSetup` / `registerCapabilities` / `tabItems`, and one line in `fluids/client/FluidExpansionClient` for client registration. JEI: your own class `compat/jei/fluids/<Stage>JEI` (categories, catalysts, recipes, info pages), hooked with one line per method in `compat/jei/FluidExpansionJEI` (add the method hooks there if missing: `addCategories`, `registerRecipes`, `registerCatalysts`, `register` info).
- **Compressed / Parallel / Routed**: only the base machine is built in its stage; F10 adds the tiers. Design an own-BE machine with a `compressed` flag (like the Pot Still / Stabilizing Bath) or on the Workshop base (`MachineLayout.compressed()`), so F10 only registers.
- **Recipes**: new recipe types via `WorkshopRecipeType.create(...)` (custom params like `industry/distillation/DistillingParams` when a type needs extra fields). Write the spec's recipes for YOUR new types as JSON in `recipe/<type>/` (F8's generator takes these dirs over later, so keep them exactly as specced). Never add recipes to existing types (F8 does), never touch another system's generated dir. Crafting recipes of your blocks go in `recipe/crafting/fluids/<id>.json`. Gates: every Bronze machine recipe has `createevenmorerecipes:thermal_mechanism`; Cast Iron machines use `#c:plates/cast_iron` / `#c:flanges/cast_iron`; Steel chemistry machines (Reactor, Electrolyzer, Hydrotreater, Steam Cracker, Polymerizer, Prilling Tower) have `createevenmorerecipes:chemical_mechanism`. Reference items that don't exist yet only in a way that can't break loading (no recipe JSON naming an unregistered item).
- **Assets**: your own generator `tools/fluids/gen_<stage>.py` (Pillow, deterministic; reuse `tools/fluids/gen_fluid_textures.py`, `tools/workshop/workshop_common.py`, `tools/foundry/gen_fluid_tier_textures.py` ramps: Bronze `BRONZE` ramp, Cast Iron graphite `1E1F22 / 3B3D42 / 55585E / 7A7E86`, Steel greys) writing textures, block/item models, blockstates and loot tables; a rerun leaves `git status` clean; add its CLAUDE.md "Generated files" bullet. `mineable/pickaxe` (or axe/shovel) tag entries. Mind the Rendering gotchas in CLAUDE.md (cutout render types, 3-element display transforms, real property names in blockstates).
- **Lang**: ONE contiguous block appended at the end of `en_us.json` (fix the previous last entry's comma): block/item names, Create-style `.tooltip.summary` / `.condition1` / `.behaviour1`, goggles and status strings, JEI category titles `createevenmorerecipes.recipe.<type>`, info pages. Numbers quoted exactly as coded.
- **Docs**: update your rows / sections of this file to as-built and add `F<n> (built): ...` under Status.
- **Verify**: `./gradlew compileJava --offline`; `python3 tools/check_assets.py` (0 errors); rerun your generator (git clean); a temporary game test per machine (CLAUDE.md "Game tests"; delete it and its structure before committing) run with `./gradlew runGameTestServer --offline`. Report what you built, test results, deviations, and anything not verified.
