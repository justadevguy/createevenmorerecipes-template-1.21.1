# Iron Works update (Cast Iron expansion)

Status: **spec written 2026-12-11; I1 alloys built (Ductile Iron, Gunmetal via UtilityMetal + alloying recipes), rest not built.** Branch `iron-works` (worktree `.worktrees/iron-works`). Part 1 of 2; Part 2 is Steel Works (`steelworks.md`, written after this merges). Package `ironworks/`, holder `IronWorks` (planned, not yet a class) `ironworks/client/IronWorksClient`, advancement root `advancement/ironworks/root`.

Builds on `foundry.md` (Blast Furnace, Bessemer, Sand Caster, Temperature) and `fluid-expansion.md` (Cast Iron machines, Glass Tank Furnace, Concrete Mixer, Oxygen Injector). Read their Contents blocks first.

## Rules
- Foundry rules apply: Cast Iron machines contain `#c:plates/cast_iron` / `#c:flanges/cast_iron` (Thermal gate by Cast Iron). Use gated tags only.
- **No infinite metal.** The Cupola returns at most 75% of the iron in (by ingot count, never more nuggets than input). Alloys output no more ingots than they take in. Nothing turns an alloy back into its parts. Alloys stay out of `c:dusts/*` and the ore line.
- Blazesteel gate untouched.
- Hand-copied numbers (lang, JEI info, guide) change together.

## Alloys (verify existing ones first: Wrought Iron and Spring Steel already exist, reuse)
| Alloy | Recipe | Form set |
|---|---|---|
| Ductile Iron | Blast Furnace: 3 Cast Iron + 1 Copper ingot -> 3 Ductile ingots (no multiplication) | ingot, nugget, plate, rod, gear, sheet block |
| Gunmetal | Alloy (Mixing, Heated): 3 Bronze + 1 Zinc -> 4 ingots (4 in, 4 out) | ingot, nugget, plate, gear, bearing, valve |

Each needs `gated/<form>/<alloy>.json` tags, written by the Utility Alloys generators (`tools/alloys/gen_alloy_assets.py`, `gen_alloy_recipes.py`, `gen_alloy_polish.py`, enum `UtilityMetal`) together with textures, models, loot and the Alloy Hearth recipes (built: Ductile Iron 3 Cast Iron + 1 Copper -> 3, superheated; Gunmetal 3 Bronze + 1 Zinc -> 4, heated). Stainless Steel belongs to Part 2.

## Stages
| Stage | Content | Holder / package |
|---|---|---|
| I1 Materials | Ductile Iron, Gunmetal, Wood-free `cast_iron_scrap` item, Slag Sand, Enamel items, fluids Quench Oil, Hot Oil, Boiler Feedwater, Coke Quench Water | `ironworks/materials/` |
| I2 Cupola Furnace | Remelts Offcuts / scrap (75%), coke + Air Intake optional boost | `ironworks/cupola/` |
| I3 Ladle | Item + movable block carrying a fluid (Molten Cast Iron, Slag, Molten Glass); pours into Sand Caster / molds | `ironworks/ladle/` |
| I4 Mold Row | Parallel and Routed Sand Caster (Coil Winder pattern, `LANES` in `check_assets.py`) | `ironworks/mold/` |
| I5 Ingot Rolling Mill (+ Compressed) | Kinetic, ingot -> plate / rod / rail stock | `ironworks/rolling/` |
| I6 Trip Hammer | Kinetic forging block, Cast Iron parts | `ironworks/hammer/` |
| I7 Slag Granulator | Molten Slag + Water -> Slag Sand, insulation blocks | `ironworks/slag/` |
| I8 Cast Iron Radiator | Heat sink to Heated block, warms Greenhouse / Cellar; Thermal Network hook | `ironworks/radiator/` |
| I9 Pressure Cooker Boiler | Between Bronze and Steel boilers; corrosion explosion | `ironworks/boiler/` |
| I10 Tier gaps | Compressed Glass Tank Furnace and Concrete Mixer; Concrete Mixer contraption `MovementBehaviour` | `fluids/` (edit) |
| I11 Blast Furnace Oxygen | Tuyere fluid capability (Oxygen +150 C), hooks into Oxygen Injector. Verify the guide claim first (`foundry.md` L172) | `foundry/blast_furnace/` (edit) |
| I12 Cookware | Dutch Oven, Griddle, Kettle with buffs | `ironworks/cookware/` |
| I13 Scrap Yard | Salvage Bench: broken Cast Iron items -> Offcuts | `ironworks/scrap/` |
| I14 Fluid Depot | Canister / Jerrycan filler | `ironworks/depot/` |
| I15 Mechanics | Fatigue (cracks when cold / overheated, Cast Iron Welder repairs), Thermal Network heat bus | `ironworks/mechanics/` (mixins by main agent) |
| I16 Decor and traps | Lampposts, fire escape, Enamelled Cast Iron; Napalm Sprayer, Acid Spill Trap (`traps.md` pattern) | `ironworks/decor/`, `traps/` |
| I17 Polish | ~8 Ponder scenes, 10 advancements, 4 JEI categories + info pages, Display Sources | `ironworks/ponder/` etc. |

## Build plan (Hydrogen main, subagents)
1. Main: I15 mixins and shared heat bus, I11, gates, review.
2. Subagent A (bulk JSON, copy named siblings): assets, loot, lang, tags for I1-I14, I16.
3. Subagent B (Java): I2, I3, I4, I5. Subagent C (Java): I6-I9, I12-I14. Each uses `Workspace: share` while parallel, own holder, one contiguous lang block.
4. Main: I10, I17, then verification.

## Verification
`./gradlew build`, `python3 tools/check_all.py` (NOT `--fast`), `python3 tools/check_boot.py` (+ `--sable`), `python3 tools/check_log.py` after a run. Run `python3 tools/gen_guide_toc.py` after editing guides.

## As built
- **I10 Tier gaps** (`ironworks/tiers/`): `compressed_glass_tank_furnace` (64,000 mB, 2x speed), `compressed_concrete_mixer` (48 SU/RPM, 2x speed).
- **I15 Mechanics** (`ironworks/mechanics/`): `cast_iron_welder` (durability 64, repairs fatigued/cracked Cast Iron machines on right-click), `ThermalNetwork` (shared heat-bus lookup between adjacent `CastIronRadiatorBlockEntity`, `ThermalStoreBlockEntity`, and `HeatDemander` blocks).
- **I16 Decor & traps** (`ironworks/decor/`): `cast_iron_lamppost` (light 14), `cast_iron_fire_escape`, `enamelled_cast_iron_block` (+ `_red`, `_blue`, `_green`), `napalm_sprayer`, `acid_spill_trap`.
- **I17 Polish**: `advancement/ironworks/` (`root.json` + 9 child advancements), `compat/jei/ironworks/IronWorksCJEI.java` (JEI info pages), `ironworks/ponder/IronWorksPonder.java` (Iron Works Ponder tag + 2 scenes), hooked via `IronWorksC.java` / `IronWorksCClient.java`. Generator: `tools/ironworks/gen_c_assets.py`.

## As built (I2-I5)
- **I2 Cupola Furnace** (`ironworks/cupola/`: `Cupolas`, `CupolaFurnaceBlock`, `CupolaFurnaceBlockEntity`, `CupolaMeltingRecipe`): 4 input slots, 8000 mB drain-only tank, `cupola_melting` recipe type (`cast_iron_offcuts` -> 7 mB `molten_cast_iron`, 70% of a 10 mB nugget (an offcut is worth one nugget; the fabrication loop check fails above 10), heated, 100 ticks; optional `boostAir` 1.5x speed).
- **I3 Ladle** (`ironworks/ladle/`: `Ladles`, `LadleBlock`, `LadleBlockEntity`, `LadleItem`): 2000 mB tank accepting `molten_cast_iron`, `molten_slag`, `molten_glass`.
- **I4 Mold Row** (`ironworks/mold/`: `MoldRows`, `MoldRowBlock`, `MoldRowLaneBlock`, `MoldRowBlockEntity`): 3-wide `parallel_mold_row` (36 SU/RPM) and `routed_mold_row` (54 SU/RPM) extending `SandCasterBlockEntity`.
- **I5 Ingot Rolling Mill** (`ironworks/rolling/`: `RollingMills`, `RollingMillBlock`, `RollingMillBlockEntity`, `RollingRecipe`): `ingot_rolling_mill` (8 SU/RPM; Revolution owns `rolling_mill`) and `compressed_ingot_rolling_mill` (64 SU/RPM), `rolling` recipe type (iron/copper/gold/cast iron ingots -> sheets, 100 ticks).
## As built (I6-I9, I12-I14)
Aggregators: `ironworks/IronWorksB`, `ironworks/client/IronWorksBClient`, `compat/jei/ironworks/IronWorksBJEI`, generator `tools/ironworks/gen_b_assets.py`.
- **I6 Trip Hammer** (`ironworks/hammer/`): `CastIronTripHammers.CAST_IRON_TRIP_HAMMER` (`cast_iron_trip_hammer`), `WorkshopMachineBlockEntity<HammeringRecipe>` running `createevenmorerecipes:hammering` at 2.0x speed, 8 SU/RPM, min 16 RPM; JEI catalyst on `hammering`.
- **I7 Slag Granulator** (`ironworks/slag/`): `SlagGranulators` (`slag_granulator`, `slag_sand`, `slag_insulation`); 2x 4000 mB tanks (`molten_slag` + `minecraft:water`, 250 mB each -> 1 `slag_sand` in 40 ticks).
- **I8 Cast Iron Radiator** (`ironworks/radiator/`): `CastIronRadiators.CAST_IRON_RADIATOR` (`cast_iron_radiator`); 2000 mB hot-fluid tank, sets `LIT` (light 7) and registers `BoilerHeater` (1.0 when lit), drains 1 mB per 20-tick lazy tick.
- **I9 Pressure Cooker Boiler** (`ironworks/boiler/`): `PressureCookerBoilers.PRESSURE_COOKER_BOILER` (`pressure_cooker_boiler`); 2x 8000 mB tanks, converts 50 mB water/feedwater -> 100 mB `steam` per 20 ticks when heated, explodes (2.5f) after 60 ticks if heated with acid.
- **I12 Cookware** (`ironworks/cookware/`): `Cookware` (`dutch_oven`, `cast_iron_griddle`, `cast_iron_kettle`, plus foods `cast_iron_stew`, `griddled_steak`, `spiced_tea` with Regeneration / Strength / Haste).
- **I13 Scrap Yard** (`ironworks/scrap/`): `ScrapYards.SALVAGE_BENCH` (`salvage_bench`); salvages damaged or Cast Iron items into 1 `cast_iron_offcuts` in 30 ticks.
- **I14 Fluid Depot** (`ironworks/depot/`): `FluidDepots.FLUID_DEPOT` (`fluid_depot`); 8000 mB tank + 1 item slot, fills fluid-container items at 250 mB/tick.
