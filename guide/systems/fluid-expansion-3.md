# Fluid Expansion III update

<!-- tldr -->
**TL;DR** Earth Fluids (chat 1 of 4, built): 22 water / brine / geothermal fluids, aquifers and geothermal fields under chunks, Aquifer Well, Geothermal Well, Rain Catcher, Atmospheric Water Generator, Water Treatment Tower (an Industry III frame machine), Hot Spring world feature and Spa Bath. Exotic Chemistry (chat 2, built): HF / fluorine / superacid chain with corrosion level C3, PTFE fluid tier (+ Compressed), Titanium Chemical Reactor (+ Compressed), Ozone Generator, Gasifier and Fischer-Tropsch Reactor frame machines, Syngas / CO fuels. Power and Thermal (chat 3, built): Hydro Turbine, Binary-Cycle Turbine, Heat Pump, Redox Flow Battery (Charger + Discharger, Charged / Discharged Electrolyte), Chilled Water as a Cold Plate coolant. Chat 4 (tiers, decor, extras, Ponder; built): ten Compressed twins (Rain Barrel = Compressed Rain Catcher), ten more placeable fluids with effects, a Valve Wheel and PTFE decor, a generic fluid-machine Display Source, Synthetic Crude fuel rows, 4 more advancements, Ponder for chats 1-3.
- Code: `fluids3/` (holder `FluidExpansion3`, one sub-holder per chat: `fluids3/earth/Earth`, `fluids3/chem/Chem`, client `fluids3/client/FluidExpansion3Client`), JEI `compat/jei/fluids3/`. Generators `tools/fluids3/`: `fe3_fluids.py` table -> `gen_fe3_core.py` (writes `Fluids3.java`, lang, tags), `gen_fe3_earth.py` (wells), `gen_fe3_water.py` (Rain Catcher, Atmospheric Water Generator, Spa Bath, Hot Spring), `gen_fe3_ptfe.py` (PTFE tier blocks), `gen_fe3_chem.py` (chat 2 items, reactors, Ozone Generator, recipes, lang), `gen_fe3_advancements.py`; the Water Treatment Tower is a `FrameMachine` line plus recipes in `tools/industry3/gen_industry3_assets.py`.
- Never hand-edit: `Fluids3.java`, fluid assets from `tools/fluids/gen_fluid_textures.py` (the FE3 table is imported there), the generators' files, advancements `fluids3/`.
- Bites hardest: no metal (Water Treatment recipes give Salt, Sulfur, Sand, Calcite, Glass only); Cast Iron wells keep the Thermal gate (Thermal Mechanism in both recipes); the Geothermal Brine fuel is Heated only, never Ultra; Blazesteel and Oxy-Hydrogen gates untouched. Syngas makes Crude Hydrogen / CO only, never Dry Hydrogen; only PTFE holds C3.
- Chat 3 code: `fluids3/power/` (holder `Power`, client `power/client/PowerClient`), generator `tools/fluids3/gen_fe3_power.py`.
- Chat 4 code: `fluids3/Tiered` (Compressed twin marker), `fluids3/decor/` (`Fe3Decor`, `ValveWheelBlock`), `fluids3/FluidMachineDisplaySource`; generators `tools/fluids3/gen_fe3_tiers.py`, `gen_fe3_decor.py`.
- **Start with**: "Deposits", "Wells", "Water Treatment Tower", "Heat Exchanger fuel", "Chat 1 as built", "Chat 2 as built", "Chat 3 as built".
<!-- /tldr -->

## Deposits (`fluids3/earth/EarthDeposits`, `EarthDeposit`)
- A chunk attachment `earth_deposit` (codec `EarthDeposit`), rolled deterministically from `seed ^ chunkPos * 0xC2B2AE3D27D4EB4F` (its own constant, so oil deposits never change). Written on a well's first touch; `peek` / `roll` never load or write (the Seismic Surveyor uses `peek`).
- **Aquifer**: 1 chunk in 4 (1 in 2 when the centre biome is in `#createevenmorerecipes:aquifer_rich`: forests, taigas, rivers, plains, sunflower plains, meadow, swamp), 100-400 B, richness 0.5-1.5, kind by weight FRESH 30 (Artesian Water), HARD 25 (Hard Water), WARM 14 (Warm Water), BRINE 12 (Deep Brine), SULFUR 10 (Sulfur Water), CARBONIC 9 (Carbonic Water); brine x4 in oceans and beaches, sulfur and warm x3 in `geothermal_rich` biomes, hard x2 in badlands. It **recharges** 2 mB/s up to its capacity (`waterNow`: remaining + elapsed/20 x 2, capped; `stamp` 0 with remaining = capacity means never touched). A drained aquifer gives only what recharged.
- **Geothermal field**: 1 chunk in 14 (1 in 4 in `#createevenmorerecipes:geothermal_rich`: badlands, mountains, savanna plateau, windswept savanna, ice spikes, dripstone caves), richness 0.5-1.5, kind 60% liquid (Geothermal Brine), 25% dry steam (Geothermal Steam), 15% sour steam (Fumarole Gas). Never depletes.
- **Seismic Surveyor** (`fluids/crude/SeismicSurveyorBlockEntity`): a second 5x5 grid (`earthRows`) after the oil report: aquifer letter (f h w b s c) and a field mark (T S X), plus own-chunk lines (`earthOwnLines`). Same data in goggles. Old saves read the new arrays as empty.

## Wells (`EarthWellBlock` / `EarthWellBlockEntity`, one block entity class, two block entity types)
- `aquifer_well` and `geothermal_well` (Cast Iron look, no power). Every 10 ticks: rate 200 mB/s x richness (aquifer) or 120 mB/s x field richness (geothermal) into an 8000 mB drain-only tank (`EarthTank`). One active well of each kind per chunk (a static claim map, lapses after 200 ticks). The Geothermal Well must sit at Y 0 or below (status TOO_SHALLOW). Statuses IDLE, PUMPING, FULL, OTHER_WELL, NO_DEPOSIT, TOO_SHALLOW. Goggles and Display Source `earth_well`.
- Recipes (`recipe/crafting/fluids3/`): Aquifer Well = Fluid Tank + Mechanical Pump + 3 gated Cast Iron plates + Thermal Mechanism; Geothermal Well = Aquifer Well + 2 gated Cast Iron plates + Fluid Valve + Thermal Mechanism.

## Heat Exchanger fuel
`Earth.commonSetup` registers Geothermal Brine in `HeatExchangerFuel`: Heated (KINDLED), 8 mB per 60 ticks of work, 1 Salt per 500 mB. Never SEETHING (never Ultra). Geothermal Steam is not a Heat Exchanger fuel (gas).

## Water Treatment Tower (Industry III `water_treatment_tower`, TOWER, body Treatment Stage, special Dosing Chamber)
Standard framework rules (see `industry3.md`); the 18 recipes live in `RECIPES` of `tools/industry3/gen_industry3_assets.py` (`recipe/frame_processing/water_treatment_tower/`): softening (hard water + Salt -> soft water + scale slurry), scale to Calcite, feedwater polish (heated, special 1), potable from artesian / rain + Charcoal / atmospheric + Charcoal, chilled water (soft water + 2 Ice), condensate polish, steam condensing, fumarole scrub (Hydrogen Sulfide + Carbon Dioxide), brine flash (spent brine + silica sol), silica to Glass (heated), deep brine / spent brine / concentrate to Salt, sulfur water to Sulfur, carbonic degas, mineralize hot spring (warm water + Salt, heated -> Hot Spring Water).

## Chat 1 as built (v1.0.58, branch `fluids3-1`)
Package `fluids3/earth/water/` (sub-holder `Water`, generator `tools/fluids3/gen_fe3_water.py`; JEI info via `Water.registerInfo` from `compat/jei/fluids3/EarthJEI`):
- **Rain Catcher** (`rain_catcher`): 4000 mB drain-only Rain Water; every 20 ticks +20 mB when `isRainingAt(above)` and the sky is open, +40 mB in a thunderstorm. Recipe: copper sheets + cauldron + fluid pipe (no gates).
- **Atmospheric Water Generator** (`atmospheric_water_generator`, kinetic, 8 SU per RPM, at least 16 RPM): every 20 ticks `10 x |RPM| / 32 x humidity x cold boost` mB Atmospheric Water into a 4000 mB drain-only tank; humidity = max(0.25, biome downfall), x1.5 in rain; cold boost from an adjacent Cold Plate (`ColdLevel.around`): Chilled 1.5, Frozen 2.5, Cryogenic 3. It is a `ColdDemander` (demands CHILLED while it runs with room in the tank). Recipe: brass sheets, propeller, fluid pipes, Precision Mechanism, brass casing.
- **Spa Bath** (`spa_bath`, blockstate `fill` 0 / 1 water / 2 mud): one 1000 mB tank for Hot Spring Water, Warm Water or Thermal Mud (buckets and pipes fill, nothing drains). Empty-hand soak: 100 mB, 200-tick per-player cooldown. Hot Spring Water is renewable through the Water Treatment Tower (`mineralize_hot_spring`: 1000 mB Warm Water + Salt, heated). Water: Regeneration II 10 s + cures Poison. Mud: Resistance I 60 s + Regeneration I 10 s + cures Slowness.
- **Hot Spring** (`createevenmorerecipes:hot_spring` feature, rarity 1 in 60, step `lakes`, biomes `#createevenmorerecipes:hot_spring_biomes`: taiga, mountains, badlands, snowy plains, ice spikes, swamp): pool radius 2-3, 2 deep, Hot Spring Water sources, gravel / stone / smooth basalt rim, 25% get a mud pot of 1-3 Thermal Mud. Standing in Hot Spring Water: Regeneration and fire put out; Thermal Mud: slow and Regeneration (`fluids2/PlacedFluids`).
- **Advancements**: `fluids3/` tree (13), generator `gen_fe3_advancements.py`.
- Progression check: the machine-pumped fluids are listed in `OWN_NATURAL_FLUIDS` of `tools/check_progression.py`.

**Deferred (chat 4 or later):** Ponder scenes for chat 1 (none written), Compressed / Parallel / Routed tiers of the new machines, Rain Barrel, visual check of every model and texture in a client, Hot Spring placement in a real world, a Sable run (`check_boot.py --sable`; no new mixin, no global-vs-block position check).

**Verified:** `build_quiet`, `check_all` (28 checks, incl. generated drift), `check_boot` (7 game tests, 154 log lines; only the headless `server.properties` message). Not verified: everything visual, bucket-filling the Spa Bath, wells in a real world.

## Chat 2 as built (Exotic Chemistry, branch `fluids3-2`)
Package `fluids3/chem/` (sub-holder `Chem`, client `fluids3/chem/client/ChemClient`, JEI info via `Chem.registerInfo` from `compat/jei/fluids3/EarthJEI`). Generators `tools/fluids3/gen_fe3_chem.py` and `gen_fe3_ptfe.py`; the 11 fluids are rows in `fe3_fluids.py`.
- **Fluids**: Hydrofluoric Acid (C2, toxic), Fluorine (gas, C3, toxic), Fluorosulfuric Acid (C3, toxic), Spent Superacid (C2, toxic), Chloroform (toxic), Chlorodifluoromethane (gas), Tetrafluoroethylene (gas, flammable), Ozone (gas, C1, toxic), Syngas (gas, flammable, toxic), Carbon Monoxide (gas, flammable, toxic), Synthetic Crude (oily, flammable). Syngas and CO are in `flare_fuels`.
- **C3 corrosion** (`FluidHazards.SUPERACID`, flag `C3`, tag `corrosive_superacid`; C3 fluids are also in `corrosive` and `corrosive_strong`): `FluidTier.Material.corrosionResistance` 0 copper/iron/bronze, 2 every other metal and PVC, 3 PTFE. A C3 fluid eats Cast Iron, Steel, Titanium, Blazesteel and PVC at the C2 rate, and resistance-0 blocks two stages per tick. Only PTFE holds it. Details are in `fluid-expansion/01-rules-infrastructure-mechanics-oil.md`.
- **PTFE tier** (`FluidTier.PTFE` / `COMPRESSED_PTFE`, prefixes `ptfe_` / `compressed_ptfe_`, `Material.PTFE`, plastic like PVC, so no steam engine): it uses the galvanized models with a white ramp recoloured from the steel textures. It melts into `ptfe_sheet`, not plastic sheets. Recipes are in `crafting/fluids3/ptfe/`:
  - PTFE pipe: 2 Create pipes + 1 PTFE Sheet -> 2;
  - other PTFE blocks: Create block + 2 sheets;
  - Compressed PTFE pipe: 8 PTFE pipes around a gated Titanium plate -> 8;
  - other Compressed blocks: PTFE block + gated Titanium plate + 2 sheets;
  - smart pumps are in `crafting/smart_pump/`.
- **Items**: Fluorite, PTFE Resin, PTFE Sheet, PTFE Tape. One PTFE Sheet crafts 4 Tape. Tape is in `#createevenmorerecipes:pipe_patches` with the Pipe Patch: the patch handler in `FluidMechanics` tests that tag.
- **Titanium Chemical Reactor** (+ Compressed; `TitaniumReactorBlock` / `TitaniumReactorBlockEntity` extends the Chemical Reactor):
  - runs recipes with `"titanium": true` (the `ReactingParams` extra), which the plain reactor skips (it uses `cachedPlainRecipes`);
  - 1.5x speed (`speedBonus()`), 16 SU per RPM, x8 for the Compressed one;
  - JEI draws the Titanium Reactor and a "Titanium Reactor only" label on those recipes.
  - Recipes: Chemical Reactor + Chemical Mechanism + 2 Fluid Tanks + 4 gated Titanium plates + gated Titanium bolt. Compressed: either the Titanium Reactor + Titanium sheet blocks + gears + bolts, or the Compressed Chemical Reactor + Titanium parts.
- **Ozone Generator** (`ozone_generator`, kinetic, 12 SU per RPM, at least 32 RPM):
  - every 20 ticks it makes `5 x RPM / 32 x cold boost` mB of Ozone;
  - each mB of Ozone costs 2 mB of Oxygen or 10 mB of Compressed Air;
  - 4000 mB fill-only feed tank, 4000 mB drain-only Ozone tank;
  - the cold boost uses the AWG table; it is a `ColdDemander`;
  - statuses: IDLE, WORKING, SLOW, FULL, NO_FEED;
  - recipe: gated Steel plates, glass pane, 2 Copper Electrodes, Thermal Mechanism, fluid pipe.
- **Fuels** (`ChemFuels`):
  - Heat Exchanger (Heated): Syngas 35 mB and CO 45 mB per 60 ticks of work;
  - Gas Turbine: Syngas 5 and CO 4 ticks per mB;
  - burners: Syngas 100 mB per 600 ticks.
- **Reacting recipes** (`reacting/fluids3/chem/`). Plain reactor:
  - fluorite digestion (Fluorite + Sulfuric -> HF + Gypsum, heated);
  - fluorite from Mineral Concentrate + Lime Water;
  - chloroform (Natural Gas + Chlorine);
  - ozone disinfection (Greywater + Ozone -> Potable);
  - ozonolysis (Ethylene + Ozone -> Formaldehyde);
  - water-gas shift and CO shift (-> Crude Hydrogen + CO2, zeolite);
  - syngas -> Methanol (superheated, zeolite);
  - Boudouard (Coke + CO2 -> CO, superheated);
  - carbonylation (Methanol + CO -> Acetic Acid).
- Titanium-only reacting recipes:
  - Chlorodifluoromethane (Chloroform + HF);
  - Tetrafluoroethylene (superheated);
  - Fluorosulfuric Acid (HF + Sulfuric + Fluorine);
  - superacid regeneration (Spent + Fluorine);
  - superacid isomerization (Naphtha -> Reformate) and cracking (Bitumen -> Naphtha);
  - HF alkylation (Propylene + Petroleum Gas -> Alkylate).
- **Other recipes**:
  - electrolyzing HF 1000 -> Fluorine 400 + Crude Hydrogen 400;
  - polymerizing TFE 500 + Distilled Water 250 -> 2 PTFE Resin;
  - pressing / stamping Resin -> Sheet;
  - distilling Synthetic Crude (heated, levels 1-5: Base Oil 150, Diesel 350, Kerosene 200, Naphtha 200, Petroleum Gas 100, Paraffin Wax 50%).
- **Frame machines** (`FrameMachine.ALL` now has 18; recipes in `RECIPES` of `tools/industry3/gen_industry3_assets.py`):
  - **Gasifier** (TOWER; body Gasifier Shaft, special Oxygen Tuyere). 7 recipes, all giving Syngas: coal / charcoal / coke x4 + Water; 8 logs + Water (+ Tar); Tar; oxygen-blown coal (superheated, special 1); Bitumen (superheated, weight 3, special 1, + H2S).
  - **Fischer-Tropsch Reactor** (LINE; body Catalyst Tube Bundle, special Slurry Bed). Syngas 2000, Wood Gas 3000 or Producer Gas 4000 -> Synthetic Crude + Distilled Water.
  - Scrubber Tower `fumarole_fluoride_scrub`: Calcite + 2000 Fumarole Gas -> Fluorite + HF 150 + CO2 500.
- **Advancements**: 8 more in `fluids3/` (21 in all): fluorite, titanium_chemical_reactor, superacid, ptfe_sheet, ptfe_plumbing, ozone_generator, gasifier, synthetic_crude.
- **Progression check**: `ozone` and `producer_gas` are in `OWN_NATURAL_FLUIDS`, because machines make them without a recipe.
- **No metal**: the chain gives no metal; syngas never makes Dry Hydrogen.

**Deferred (chat 4 or later):**
- Ponder for the Titanium Reactor, the Ozone Generator and the PTFE tier (the frame machines get theirs automatically);
- a visual check in a client;
- a Sable run.

## Chat 3 as built (Power and Thermal, branch `fluids3-3`)
Package `fluids3/power/` (sub-holder `Power`, all five machines via `WorkshopMachines.register`, JEI info via `Power.registerInfo` from `EarthJEI`). Generator `tools/fluids3/gen_fe3_power.py` (textures, models, blockstates, loot, recipes, lang; the two electrolyte fluids are rows in `fe3_fluids.py`). Advancements: 6 more in `fluids3/` (27 in all).
- **Fluid-driven generators** (`TankGeneratorBlockEntity` base, `TankGeneratorBlock`; a `GeneratingKineticBlockEntity` like the Gas Turbine: intake in front, half shaft out of the back, `lit` blockstate, a redstone signal stops it). Every 20 ticks (a step) it drains `Draw.intake` mB from a 4000 mB fill-only input tank, puts `Draw.returned` mB of spent fluid into a 4000 mB drain-only output tank (no room: status OUTPUT_FULL, the shaft stops) and spins at `rpm()` with the block's stress capacity x `Draw.factor` (x the boost when the optional 1000 mB boost tank pays its fee). Subclasses:
  - **Hydro Turbine** (`hydro_turbine`): any fluid in `#minecraft:water` or `#createevenmorerecipes:earth_waters`, 100 mB per step in, 75 mB of the same water out (a quarter lost as spray), 32 RPM, 128 SU/RPM = 4096 SU.
  - **Binary-Cycle Turbine** (`binary_cycle_turbine`): Geothermal Brine 20 mB per step -> 20 Spent Brine (factor 1), or Geothermal Steam 16 mB per step -> 8 Condensate (factor 1.5), 64 RPM, 96 SU/RPM = 6144 SU (9216 on steam). Boiler Feedwater in the boost tank, 5 mB per step, x1.25. Fuel-free: a Geothermal Well (60-180 mB/s) feeds several.
  - **Redox Discharger** (`redox_discharger`): 100 mB per step of Charged Electrolyte -> Discharged Electrolyte, 64 RPM, 70 SU/RPM = 4480 SU.
- **Redox Charger** (`redox_charger`, kinetic consumer, Ozone Generator pattern): at 16 RPM or more turns 0.25 mB x RPM a second of Discharged into Charged Electrolyte, 16 SU/RPM. Per mB the Charger spends 64 SU-seconds and the Discharger returns 44.8: **70% round trip**. Charged Electrolyte is a plain fluid, so a Canister carries it. Discharged Electrolyte also comes from a Chemical Reactor (Formaldehyde 250 + Sulfuric Acid 250 + Distilled Water 500 -> 1000, heated; `reacting/fluids3/power/`). Both fluids are C1 and have no metal, no loop.
- **Heat Pump** (`heat_pump`, `HeatPumpBlock` reuses `BlazeBurnerBlock.HEAT_LEVEL` like the Heat Exchanger, `HeatPipeBlock.heatAt` accepts it, so Heat Pipes carry its heat), 24 SU/RPM, at least 32 RPM, source tank (fill-only, one fluid at a time) and Chilled Water tank (drain-only), 4000 mB each. The source fluid picks the job (`HeatPumpBlockEntity.modeOf`): **heating** (Warm Water, Hot Spring Water, Condensate): KINDLED (Heated, never Superheated) while the tank has 30 mB, the sink has room and RPM is enough; it burns only while the Basin or `HeatDemander` above (through pipes) wants a heat Heated serves, every 60 ticks of work 30 mB source -> 30 mB Chilled Water. **Cooling** (other water: Water, Rain, Soft, Potable, ..., not Hard Water): every 20 ticks 10 mB x RPM / 32 Chilled Water from twice as much water. NBT keys avoid Create's `Source`.
- **Cold Plate** now takes Chilled Water (CHILLED, returns Warm Water 1:1), which closes the loop Heat Pump -> Chilled Water -> Cold Plate -> Warm Water -> Heat Pump.
- Recipes (`crafting/fluids3/power/`, every one has a Thermal Mechanism and gated Steel plates): Hydro = shaft + 2 fluid pipes + Mechanical Pump; Binary-Cycle = Gas Turbine + 2 Fluid Tanks + Heat Exchanger; Heat Pump = Cold Plate + 2 Mechanical Pumps + Heat Exchanger; Charger = 4 Copper Electrodes + 2 Fluid Tanks; Discharger = 2 Copper Electrodes + 2 Fluid Tanks + shaft.
- Progression check: `charged_electrolyte` is in `OWN_NATURAL_FLUIDS`.

**Not built:** the **Lift Gas Envelope and Ballast** (Sable-only): Sable Companion has no force / buoyancy API and Sable is not a compile dependency, so they need a `compileOnly` Sable dependency and a live sub-level to test; moved to chat 4 or dropped. **Deferred to chat 4:** Ponder for chats 1-3 machines, Compressed / Parallel / Routed tiers, a Display Source for the new machines, client visual check (textures and models are generated and never looked at), a Sable run, the Heat Pump's heating mode in a real world (the cooling mode, both turbines and the Redox pair were run in a temporary game test that is deleted again: 4 tests passed).

## Chat 4 as built (tiers, decor, extras, branch `fluids3-4`)
- **Compressed twins** (`fluids3/Tiered`, ten machines): Compressed Hydro Turbine, Binary-Cycle Turbine, Redox Charger, Redox Discharger, Heat Pump, Atmospheric Water Generator, Ozone Generator, Aquifer Well, Geothermal Well, and the **Rain Barrel** (the Compressed Rain Catcher). Each has the same block entity class as the plain machine under its own `BlockEntityType`; the block implements `Tiered` (`compressedTier()`), the block entity reads `Tiered.scale(getBlockState())` in a field initialiser (1, or 8 for the Compressed twin) and also implements `CompressedMachine` (goggles line "Tier: Compressed").
  - Rule: **8x the tanks, 8x the throughput, 8x the stress** (generators: 8x the registered capacity), so efficiency is unchanged and the Redox pair still returns 70%. Wells pump 8x as fast (aquifer richness 1: 1600 mB/s; geothermal 960) into a 64,000 mB tank; they share the plain wells' one-per-chunk claim. Rain Barrel: 32,000 mB, 160 mB/s in rain (320 in a storm). Hydro Turbine: 800 mB/s in, 600 out, 1024 SU/RPM; Binary-Cycle: 160 mB/s brine (128 steam), 768 SU/RPM; Discharger: 800 mB/s, 560 SU/RPM.
  - Recipe (`recipe/crafting/fluids3/tiers/`): `SMS / _X_ / S_S` with the plain machine X, a Thermal Mechanism M and four Sheet Blocks (Steel; Bronze for the Atmospheric Water Generator and the Rain Barrel). Textures are the plain ones with a gold frame (`gen_fe3_tiers.py` reads the plain machine's blockstate, models and textures: run it after the chat 1-3 generators).
  - Not built: Parallel / Routed (they are row-lane machines; none of these is), Supercompressed twins here (they are in `supercompressed/SupercompressedMachines4b`, guide `compressed.md` "Chat 4b"; `Tiered` knows the third tier).
- **Placeable fluids** (flag P added to ten rows; effects in `fluids2/PlacedFluids`): Warm Water (thaws, puts out fire), Chilled Water (chills but never damages), Deep Brine (dries into Salt Crust under a hot open sky like Brine), Scale Slurry and Synthetic Crude (slow), Sulfur Water (Poison), Geothermal Brine (hot-floor damage), Charged Electrolyte (1 damage + Glowing every 2 s), Hydrofluoric Acid (acid 4 + Poison) and Fluorosulfuric Acid (acid 6 + Poison). Synthetic Crude is flammable (40). The ids are in `FLUID_BLOCKS` of `tools/check_assets.py`.
- **Decor** (`gen_fe3_decor.py`): PTFE Sheet Block (4 PTFE Sheets), PTFE Tiles (4 from 4 Sheet Blocks) with slab and stairs, and the **Valve Wheel**: a `LeverBlock` (turn it for a redstone signal) with a hand-wheel model, recipe Lever + 2 Brass Sheets + PTFE Sheet. "Pipe insulation lagging" was dropped: the Insulated Pipe Cladding already exists.
- **Display Source** `fluid_machine` (`FluidMachineDisplaySource`): one line per tank of any machine with a fluid handler; registered for the rain, water, ozone and power machines (both tiers). The well source reads the real tank capacity.
- **Fuel rows** (`ChemFuels`): Synthetic Crude as a Heat Exchanger fuel (Heated, 22 mB per 60 ticks of work) and a Workshop burner fuel (100 mB per 1200 ticks).
- **Advancements**: 4 more in `fluids3/` (31 in all): `compressed_twin`, `rain_barrel`, `valve_wheel`, `ptfe_tiles`.
- **Ponder** (tag `fluids3` "Fluid Expansion III", holder `fluids3/ponder/Fluids3PonderScenes`, scene classes `scenes/Fluids3{Earth,Power,Chem}Scenes`, helpers `Fluids3SceneKit`; structures `tools/ponder/fluids3.py` -> `ponder/fluids3/*.nbt`; text via `tools/gen_ponder_lang.py`): 9 scenes `fluids3/`: `earth_wells`, `water_collectors`, `turbines`, `redox_battery`, `heat_pump`, `titanium_reactor`, `ozone_generator`, `ptfe`, `spa_bath` (Compressed twins appear as block swaps; no separate Rain Barrel scene). Never viewed in a client.
- **Dropped**: the Lift Gas Envelope and Ballast (Sable is not a compile dependency and Sable Companion has no force API: they would need a `compileOnly` Sable dependency and a live sub-level to test) and pipe insulation lagging (duplicate).
- **Not verified**: everything visual (textures, models, the Valve Wheel's lever states, Ponder scenes), the Compressed twins in a running game (no game test written), a Sable run.
