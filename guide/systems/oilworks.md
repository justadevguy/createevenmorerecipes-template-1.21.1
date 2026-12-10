# Oil Works update

Oil-specific process units, sources, fuels, materials and hazards on top of Fluid Expansion's crude oil. Package `oilworks/` (holder `OilWorks`, client `oilworks/client/OilWorksClient`, JEI `compat/jei/oilworks/OilWorksJEI`), advancement root `oilworks/root`, Ponder tag `oilworks`, version 1.0.43. ("refinery" is the Ore Refining system: never reuse that name.) Keep this file up to date when changing the system.

Status: spec written 2026-12-09. Branch `oilworks` (worktree `.worktrees/oilworks`), started from `fluid-expansion-uses` (the Fluid Expansion Uses update, committed but not yet in main because the main checkout had another session's uncommitted drivetrain work).

## Already built elsewhere (extend, never rebuild)

- Fluid Expansion Uses (`fluid-expansion.md` Part B): **Catalytic Reformer** (`fluids/reformer/`, `ChemRecipe.Kind.REFORMING`, recipes `recipe/reforming/`), **Gas Turbine** (`fluids/turbine/`, `GasTurbineBlockEntity.ticksPerMb` fuel table, `isFuelGas` filter), **Solvent Extractor** (`fluids/extractor/`), **Oxygen Injector** (was Oxygen Lance; Maintenance owns `oxygen_lance`), Liquid Sprayer.
- Infrastructure (`infrastructure.md`): Flow Meter, Pressure Gauge, Relief Valve, Fluid Manifold, Sprinkler / Steel Sprinkler, Fire Hydrant, Steel Drum. A Relief Valve into a Flare Stack already works (Flare accepts the `flare_fuels` tag). Do not add a second flow meter, valve or drum.
- Fluid Expansion: Seismic Surveyor, Wellhead, Pumpjack / Steel Pumpjack, Mud Pump, Settling Tank, Hydrotreater, Steam Cracker, Polymerizer, Gas Compressor, Pyrolysis Retort, Chemical Reactor, Distillation Column (Industry), Flare Stack, Pipe Heater, corrosion / viscosity (`fluids/mechanics/`), `ExpansionFuels`.
- Titanium (Titanium Dioxide for Road Paint), Maintenance (fuel buffs: premium grades may feed `BuffGrades` later).

## Rules (on top of CLAUDE.md "Rules that cross systems")

- Nothing here outputs metal. Petroleum Coke stays OUT of `c:coal_coke` / `c:coke` (it must not skip the Blast Furnace gates); it may be burnt, baked into electrodes, and used in Foundry only through an explicit recipe added here.
- Dry Hydrogen is made ONLY by Reactor acid drying: no Oil Works unit outputs it (Reformer-style units output Crude Hydrogen).
- Thermal gate: Steel units contain a Chemical Mechanism or Thermal Mechanism; Cast Iron units are gated through Cast Iron (`gated/` tags, never `c:`).
- Every number quoted in lang / JEI text is copied by hand: update lang and this file with the code.
- Every new fluid follows the checklist below (the Titanium Tetrachloride commit is the reference).
- Mixins: only if no hook in our own code exists (the corrosion / leak code in `fluids/mechanics/` is ours). Sable: any block-position vs global check goes through `SableCompat`.

## New fluids (21)

Added as `def(...)` lines in `ExpansionFluids` (spec `id:KIND:RRGGBB[:flags]`), in `tools/fluids/gen_fluid_textures.py` TABLE (bump its `assert len`), lang (`fluid_type.*`, `item.*_bucket`), tags (`corrosive`, `corrosive_strong`, `toxic`, `viscous`, `gases`, `cryogenic`, `flare_fuels`, `lamp_gases` as flagged, item tag `fluid_expansion_buckets`), a JEI info line. Lang, tags and the buckets list are written by `tools/oilworks/gen_oilworks_core.py`.

| id | Kind | Tint | Flags | Made by | Used by |
|---|---|---|---|---|---|
| heavy_crude | OILY | 15100C | P F V4 | Tar Sand extraction, heavy deposits | Desalter, FCC, Coker, Column |
| desalted_crude | OILY | 241A12 | F V2 | Desalter | Column (+15% yield recipes) |
| natural_gas | GAS | E8ECD0 | F | Gas Wellhead, Amine Treater | Gas Turbine, Heat Exchanger, LNG, cryogenic Column, Flare |
| sour_gas | GAS | D8D4A0 | F C1 T | Gas Wellhead (sour pockets) | Amine Treater |
| lng | CRYO | C8E0F0 | F | Cryo Chiller (Natural Gas, frozen) | Gas Turbine, Rail Tank cargo, cryogenic Column (Helium) |
| helium | GAS | F8E0F0 | | cryogenic Column (LNG) | Discharge Lamp, Cold Plate (CRYOGENIC alt) |
| reformate | OILY | F4E0A0 | F | Reformer (new recipe) | Column (BTX cut), Blending Tank |
| toluene | WATERY | F2ECC0 | F T | Column (Reformate) | Solvent Extractor, Dip Tank degreasing, Octane Booster |
| alkylate | OILY | F8F0D0 | F | Reactor (Propylene + Petroleum Gas + Sulfuric Acid) | Blending Tank |
| premium_gasoline | OILY | FFE488 | F | Blending Tank | Combustion Engine (best grade) |
| jet_fuel | OILY | E8D8A8 | F | Blending Tank | Gas Turbine (best), Combustion Engine |
| biodiesel | OILY | C8D860 | F | Reactor (Plant Oil + Methanol + Lye -> + Glycerin) | Combustion Engine (renewable) |
| lube_cut | OILY | B8902C | V2 | Vacuum Segment | Hydrotreater -> Base Oil, Gear Oil |
| asphalt_binder | OILY | 14100C | V6 | Vacuum Segment | Asphalt (x2), Shingles, Coker |
| rich_amine | WATERY | 7AA8C0 | C1 | Amine Treater | Amine Treater (regeneration) |
| lean_amine | WATERY | A8D0E0 | C1 | Reactor (Ammonia + Ethylene), regeneration | Amine Treater |
| fire_foam | WATERY | F4F4F4 | | Mixer (Soap + Water + CO2) | Sprinkler, Fire Hydrant |
| octane_booster | WATERY | D8C8F0 | T | Reactor (Toluene + Methanol) | Blending Tank |
| cetane_improver | WATERY | E8F0D0 | | Reactor (Nitric Acid + Petroleum Gas) | Blending Tank |
| road_paint | WATERY | F8F8F0 | | Mixer (Titanium Dioxide + Varnish) | Spout onto Asphalt |
| oil_slick | OILY | 0C0A08 | P F V4 | Offshore blowout, broken Barrels in water | Oil Skimmer (bucket), burns |

(`oil_slick` is a placeable surface-spill variant: floats, flammable, never used as an input.)

## Process units (ChemCore pattern; `fluids/steelb/` and `fluids/reformer/` are the siblings)

New `ChemRecipe.Kind`s and recipe types: `catalytic_cracking`, `delayed_coking`, `desalting`, `amine_treating`, `fuel_blending` (dir `recipe/<type>/`, JSON like `recipe/reforming/`). Every unit has a Compressed tier (`CompressedMachine`, 2x speed, 8x tanks, graded sheet block + mechanism, as in `fluid-expansion.md` "Machine tiers (F10)"). Parallel + Routed tiers (row pattern of `fluids/reactor/ReactorTiers`) for the FCC and the Blending Tank.

| unit | package | tier / kinetics | recipes (1000 mB unless stated) |
|---|---|---|---|
| Fluid Catalytic Cracker | `oilworks/fcc/` | Steel, 24 SU/RPM, Superheated, Zeolite Catalyst slot (wears) | Fuel Oil -> Gasoline 450 + Petroleum Gas 200 + Propylene 100 + Diesel 200 + 1 Petroleum Coke; Heavy Crude -> Gasoline 300 + Diesel 250 + Fuel Oil 250 + 2 Coke; Shale Oil -> Gasoline 350 + Diesel 250 + 1 Coke |
| Delayed Coker | `oilworks/coker/` | Cast Iron, non-kinetic, Superheated from below, 600 ticks | Bitumen -> 6 Petroleum Coke + Diesel 150 + Naphtha 100; Coal Tar -> 4 Coke + Benzene 100 + Fuel Gas 100; Asphalt Binder -> 8 Coke + Naphtha 150; Oil Sludge x4 + Water -> 2 Coke |
| Desalter | `oilworks/desalter/` | Cast Iron, 8 SU/RPM, 32 RPM min | Crude Oil 1000 + Water 200 -> Desalted Crude 950 + Brine 200; Heavy Crude likewise (900); Sour Crude -> Desalted Crude 900 + Brine 200 (still sour, see Hydrotreater) |
| Amine Treater | `oilworks/amine/` | Steel, non-kinetic, Heated from below | sweeten: Sour Gas 1000 + Lean Amine 500 -> Natural Gas 900 + Rich Amine 500; regenerate: Rich Amine 500 -> Lean Amine 480 + Hydrogen Sulfide 80 (feeds the Claus route) |
| Fuel Blending Tank | `oilworks/blending/` | Steel, 12 SU/RPM, 2 fill tanks (so additives are fluids) | Premium Gasoline = Gasoline 800 + Alkylate 100 + Octane Booster 100 (-> 1000); Jet Fuel = Kerosene 900 + Cetane Improver 100; Reformate Premium = Reformate 500 + Gasoline 500; Winter Diesel = Diesel 900 + Kerosene 100 (lower viscosity) |
| Vacuum Segment + Vacuum Pump | `oilworks/vacuum/` | Segment: Steel, Column segment variant; Pump: kinetic 16 SU/RPM, needs >= 32 RPM, adjacent to the segment | `distilling` recipes with `"vacuum": true` (checked like `cold`): Fuel Oil -> Asphalt Binder 250 (L1), Lube Cut 300 (L2), Diesel 150 (L4); 25% Paraffin Wax; Bitumen -> Asphalt Binder 600 (L1) + Lube Cut 150 (L2) |

Existing machines get new recipes (generator `tools/oilworks/gen_oilworks_recipes.py`, which owns `recipe/<type>/oilworks/` dirs):
- Reformer: `naphtha_to_reformate` (Naphtha 1000 -> Reformate 800 + Crude Hydrogen 150, Superheated, catalyst).
- Column: Reformate (BTX cut: Toluene 300 L3, Benzene 150 L2, Gasoline 300 L5, Petroleum Gas 50 L8); LNG (`cold: cryogenic`: Helium 5 L6, Nitrogen 50 L3, Natural Gas 900 L1); Desalted Crude (+15%: every Crude Oil cut x1.15, Paraffin 35%); Heavy Crude (Bitumen 300, Fuel Oil 250, Diesel 200, Base Oil 80, Gasoline 50, Petroleum Gas 40).
- Cryo Chiller: Natural Gas -> LNG 1000 (`cold: frozen`). Gas Compressor: Natural Gas 4000 -> LPG 1000 + 1 Dry Ice.
- Reactor: Alkylate, Biodiesel (+ Glycerin 100), Lean Amine, Octane Booster, Cetane Improver. Mixer: Fire Foam, Road Paint. Centrifuge: Tar Sand + Water 500 -> Heavy Crude 250 + Sand. Pyrolysis Retort: Fuel Oil / Heavy Crude -> 3 Carbon Black + Fuel Gas. Polymerizer: Ethylene 500 + Phenol 250 -> 3 Synthetic Fibre. Vulcanizer: Latex + Sulfur + Carbon Black -> 3 Rubber.
- Solvent Extractor / Dip Tank: 3-4 Toluene recipes each (degreasing, resin extraction), as the Uses recipes.

## Sources and logistics

- **Deposit extension** (`crude/OilDeposit`, codec stays backward compatible: new fields default 0 / false): `gasMb` (20% of deposits have a pocket of 100-1000 B, 5% of chunks gas-only; sour pockets follow the sour bit), `heavy` (25% of the sweet deposits are Heavy: the Pumpjack gives Heavy Crude at x0.7). The Seismic Surveyor report adds a `g` (gas) and `h` (heavy) marker.
- **Gas Wellhead** (Cast Iron, `oilworks/gaswell/`): passive (no Pumpjack), 8000 mB drain-only tank, 100 mB/s x richness while the pocket has gas, 5% after; gives Natural Gas or Sour Gas; one active per chunk (own claim map like `WellClaims`); goggles + Display Source.
- **Tar Sands** (`oilworks/tarsands/`): block `tar_sand` (sand-like, falling), worldgen feature `tar_sand_patch` in deserts / badlands (1 in 15 chunks, 20-40 blocks near the surface, biome modifier), Jaw Crusher and Centrifuge recipes.
- **Offshore Platform** (`oilworks/offshore/`): `platform_riser` (placeable in water), `platform_deck` (3x3 of them around the wellhead at or above sea level), `offshore_wellhead` (Steel Wellhead variant that may stand on the deck: forms when a continuous riser column runs from it down to a solid block under at least 3 water; the deposit is the chunk at the riser's bottom); x2 pump rate. Without an Oil Boom within 4 blocks a running offshore well has a configurable blowout chance (default 1% per minute) that places `oil_slick`. **Oil Boom** (floating block that stops slick spreading) and **Oil Skimmer** (kinetic 4 SU/RPM, scoops oil / slick / bitumen sources in a 9x9 on the water surface, one per 20 ticks into a 4000 mB tank).
- **Pipeline Pig** (`oilworks/pig/`): `pipeline_pig` item and Pig Launcher (Steel, holds 8 Pigs, redstone pulse): flood-fills the connected pipe network (limit 64 pipes), resets the first corrosion stage and clears viscosity penalties for 60 s; one Pig per pulse. Reads `fluids/mechanics/` (guide `fluid-expansion.md` "Corrosion", "Viscosity").
- **Fuel logistics** (`oilworks/fuel/`): **Jerrycan** (item, 2000 mB, `Capabilities.FluidHandler.ITEM`, only fluids in the tag `jerrycan_fuels`; right-click transfers with a block's fluid handler; accepted by the Combustion Engine's item slot, which drains it). **Fuel Pump** (Cast Iron, 4000 mB fill-only tank from pipes, right-click with a Jerrycan or bucket dispenses, goggles + Display Source). **Gas Turbine fuels** (extend `ticksPerMb`, filter accepts liquids): Natural Gas 8, Jet Fuel 14, Kerosene 11, LPG 10 as before.

## Fuel grades (`oilworks/fuel/FuelGrades`, registered next to `ExpansionFuels`)

Combustion burn per mB: Gasoline 36 (existing), Premium Gasoline 44, Jet Fuel 40, Biodiesel 24 (renewable). Gas Turbine ticks per mB: see above. Maintenance: Premium Gasoline and Jet Fuel count as Fuel Economy x1.1 (Maintenance later). Heat Exchanger: Premium / Jet KINDLED 25, Natural Gas KINDLED 35.

## Safety mechanics (`oilworks/safety/`)

- **Vapour and Flash Fire**: a flammable leak (fluids/mechanics leak code, gases and `F` OILY) adds to a per-chunk-section vapour field (`VapourField`, decays 5% per second, capped); at vapour >= threshold near a fire source (fire, lava, lit Blaze Burner / furnace / campfire within 3 blocks) it ignites: flames over the cloud and, for gases, one small explosion (power 1.5, no block damage unless config `flashFireBlockDamage`). Config `flashFire` (default true), checked through a small `OilWorksConfig` (`ModConfigSpec` COMMON). Block-position vs global checks via `SableCompat`.
- **Gas Detector** (Bronze, `oilworks/safety/`): redstone 0-15 from the vapour level within 6 blocks; also reads a toxic gas leak.
- **Fire Foam**: a Sprinkler / Steel Sprinkler / Fire Hydrant (Infrastructure) holding Fire Foam extinguishes fire in a radius of 8 (instead of 5) and clears vapour in it; foam on a burning `oil_slick` removes it.

## Materials and decor (`oilworks/decor/`, generator `tools/oilworks/gen_oilworks_assets.py`)

Items: `petroleum_coke` (burn 4800 ticks), `carbon_black`, `graphite_electrode` (4x a Copper Electrode's durability, accepted by the Electrolyzer's electrode slot), `synthetic_fibre`, `synthetic_fabric`, `parachute` (slow falling while held), `tar_paper` (Paper + Bitumen by Spout), `paraffin_candle`. Blocks: `petroleum_coke_block`, `tar_sand`, `asphalt_shingles` (+ slab, stairs), `road_marking_white` / `_yellow` (Asphalt-speed blocks, Spout with Road Paint), `tyre_stack` (bouncy: fall damage x0.4), `platform_deck`, `platform_riser`. Graphite Electrode = 4 Coke + Coal Tar 250 baked in the Pottery Kiln (not metal; not an input to the ore line).

## JEI, Ponder, advancements

JEI categories for the five new recipe types (`OilWorksJEI`, Create's `CreateRecipeCategory.Builder`, titles `createevenmorerecipes.recipe.<id>`) with the machines as catalysts, info pages for every new fluid and the Gas / Heavy / Offshore / Pig / Flash Fire systems. Ponder tag `oilworks`, 6 scenes: FCC, Coker + Vacuum Segment, Desalter + Amine Treater, Gas Wellhead + Tar Sands, Offshore Platform, Flash Fire + Safety. About 20 advancements under `advancement/oilworks/` (root = obtain any item of `oilworks_items`).

## Stages, agents and worktrees

One branch `oilworks`. Parallel agents each get their own worktree `.worktrees/ow-<stage>` and branch, register in their own holder with one-line hooks in `OilWorks`, and write lang as one contiguous block (a `// ow-<stage>` marker line is not possible in JSON: use the key prefix and keep the block together).

- O0 (main): holder `OilWorks` + client + JEI hooks, fluids + textures + lang + tags (`gen_oilworks_core.py`), FuelGrades, `ChemRecipe.Kind` entries, advancement root.
- O1 (main): vapour / Flash Fire, Gas Detector, Pig + Launcher, Fire Foam hooks.
- S1 (sonnet): FCC, Coker, Desalter, Amine Treater, Blending Tank + Compressed / Parallel / Routed tiers + JEI categories.
- S2 (sonnet): deposit extension, Gas Wellhead, Tar Sands, Offshore, Boom, Skimmer, Surveyor report.
- S3 (sonnet): Vacuum Segment + Pump, Gas Turbine fuels, Jerrycan, Fuel Pump, Combustion integration.
- S4 (sonnet): materials and decor, generator, graphite electrode slot, parachute.
- O8 (main): `gen_oilworks_recipes.py`, Ponder (sonnet), advancements, JEI info pages, version 1.0.43, CLAUDE.md row, `generated-files.md`.

## Agent brief (common to every stage)

Read `CLAUDE.md`, `guide/adding_blocks.md`, this file, and the sibling named in your row (Contents block first, then line ranges). Register in your own holder (`init`, `register`, `commonSetup`, `registerCapabilities`, `tabItems`, client `init`), add one hook line each in `OilWorks` / `OilWorksClient` / `OilWorksJEI`, never edit shared lists elsewhere. Generated assets come from a script under `tools/oilworks/` that you extend (never hand-edit generated files); a run leaves `git status` clean. Run `./gradlew compileJava --offline`, `python3 tools/check_assets.py`, `python3 tools/check_gated_tags.py`. Temporary game tests only, deleted before commit. Commit on your branch, report what is built, what is NOT verified, and any deviation from this file (and update this file).

## S1 as built (process units)

Generator `tools/oilworks/gen_ow_units.py` (textures, models, blockstates, item models, loot tables, `pickaxe` / `needs_iron_tool` tag entries, crafting `recipe/crafting/oilworks/`, process recipes `recipe/<kind>/oilworks/`, and ONE contiguous lang block at the end of `en_us.json`); a rerun leaves `git status` clean. Java: holder `oilworks/units/OilUnits` (hooked by one line per method in `OilWorks`), client `oilworks/client/OilUnitsClient` (top half-shaft renderer + Flywheel visual of every kinetic master), JEI `compat/jei/oilworks/OilUnitsJEI` (hooked in `OilWorksJEI`). The only edit outside our packages: `ChemMachineBlockEntity.rate()` (protected, default 1) so a non-kinetic Compressed machine can run 2x; `tools/check_assets.py` `LANES` gets the four lane ids.

| unit | ids | classes | numbers |
|---|---|---|---|
| Fluid Catalytic Cracker | `fluid_catalytic_cracker`, `compressed_fluid_catalytic_cracker`, `parallel_fluid_catalytic_cracker`, `routed_fluid_catalytic_cracker` (+ `parallel_/routed_..._lane`) | `oilworks/fcc/` `CatalyticCrackers`, `CatalyticCrackerBlockEntity` | kinetic 24 SU/RPM (Compressed 192, Parallel 72, Routed 108), Superheated below, Zeolite Catalyst (wears 1), 4 out tanks, 3 coke slots (Compressed 6), tanks 4000 mB (Compressed 32000), 240 ticks at 64 RPM |
| Delayed Coker | `delayed_coker`, `compressed_delayed_coker` | `oilworks/coker/` `Cokers`, `CokerBlockEntity` (extends `ChemMachineBlockEntity`) | non-kinetic Cast Iron, Superheated below, 2 out tanks, 4 coke slots (Compressed 8), 600 ticks (Compressed 2x) |
| Desalter | `desalter`, `compressed_desalter` | `oilworks/desalter/` `Desalters`, `DesalterBlockEntity` | kinetic 8 SU/RPM (Compressed 64), Cast Iron, NEEDS >= 32 RPM (`forcedState()` -> NEEDS_POWER, a goggles line says so), 200 ticks at 64 RPM, no heat |
| Amine Treater | `amine_treater`, `compressed_amine_treater` | `oilworks/amine/` `AmineTreaters`, `AmineTreaterBlockEntity` | non-kinetic Steel, heated below (regeneration needs Heated), 160 / 200 ticks |
| Fuel Blending Tank | `fuel_blending_tank`, `compressed_fuel_blending_tank`, `parallel_fuel_blending_tank`, `routed_fuel_blending_tank` (+ lanes) | `oilworks/blending/` `BlendingTanks`, `BlendingTankBlockEntity` | kinetic 12 SU/RPM (Compressed 96, Parallel 36, Routed 54), no heat, 1 out tank, 120 ticks |

Rows (Parallel / Routed, Reactor pattern): `oilworks/units/OilUnitRows` (registers a row), `ChemRowBlock` (master, `axis` row property, shaft on top), `ChemRowLaneBlock` (`axis` + `positive`, no shaft, no item, no loot, in `LANES`), `ChemRowBlockEntity` (master AND lane: a full `ChemKineticBlockEntity` with its own tanks / catalyst slot / heat scan, lane `getSpeed()` = master's, three `LaneRoutes` on the master). Routed lanes take a package (an extra last slot of the item handler) holding a catalyst the machine accepts, open it into the catalyst slot / output buffer, and pack the output items into packages marked done. The Routed Blending Tank has no catalyst or item output, so its routes exist but are inert. Crafting: Steel units contain the Chemical Mechanism, Cast Iron units Cast Iron plates (`gated/plates/cast_iron`) + Thermal Mechanism; Compressed = `GMG/SBS/GSG` (base + `steel_` / `cast_iron_sheet_block` + mechanism + gated gears); Parallel = three base machines + Parallel Mechanism + 2 Steel plates + Steel Casing; Routed = Parallel + Logistics Node + Logistics Mechanism.

Recipes (17; all fluids in, `heat_requirement` / `catalyst` as noted): `catalytic_cracking/` Fuel Oil, Heavy Crude, Shale Oil (as in the table above, Superheated, Zeolite); `delayed_coking/` Bitumen, Coal Tar, Asphalt Binder, Spent Oil (Superheated, 600); `desalting/` Crude Oil, Heavy Crude, Sour Crude (+ Water 200); `amine_treating/` sweeten, regenerate; `fuel_blending/` `premium_gasoline_alkylate`, `premium_gasoline_octane_booster`, `premium_gasoline_reformate`, `jet_fuel`, `winter_diesel`.

Deviations from the spec table:
- Oil Sludge is an ITEM and `ChemRecipe` takes no item ingredient, so the Coker's "Oil Sludge x4 + Water -> 2 Coke" is `spent_oil` 4000 mB + Water 1000 mB -> 2 Coke.
- The Blending Tank has two fill tanks (`ChemCore.IN_TANKS`), so "Gasoline 800 + Alkylate 100 + Octane Booster 100" is two recipes (Gasoline 900 + Alkylate 100, Gasoline 900 + Octane Booster 100, both -> Premium Gasoline 1000). There is no Winter Diesel fluid among the 21, so `winter_diesel` is Diesel 900 + Kerosene 100 -> Diesel 1000; `premium_gasoline_reformate` makes Premium Gasoline.
- The Sour Crude desalting recipe gives Desalted Crude (not sour), as the spec table says; it bypasses the Hydrotreater's sulphur recovery, which may need a balance look.
- Times are not in the spec: cracking 240, coking 600, desalting 200, sweetening 160, regenerating 200, blending 120 (ticks at 64 RPM for kinetic units).
- The Routed Blending Tank is built (the spec asks for it) but inert, see above. No Display Source (the Reformer has none).
- `petroleum_coke` (an item, owned by S4) is referenced by 7 recipes (3 cracking, 4 coking); until S4 is merged they fail to load.

Verified by a temporary game test (deleted, 8 passed; creative motor on top, Create Blaze Burner state below): FCC (Fuel Oil -> all four fluids + 1 coke + 1 catalyst wear), Compressed FCC (Heavy Crude), Desalter (waits at 16 RPM, runs at 64), Blending Tank, Parallel Blending Tank (three lanes at once), Coker (Bitumen), Amine Treater (sweetening), Compressed Amine Treater (regeneration, Heated). NOT verified: visuals and models, Flywheel shaft, JEI pages and info text, goggles, the Routed package path and route screen, the other recipes, Compressed Desalter / Coker, the lang text in game, Sable.
