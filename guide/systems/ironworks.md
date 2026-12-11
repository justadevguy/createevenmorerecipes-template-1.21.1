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
| I5 Rolling Mill (+ Compressed) | Kinetic, ingot -> plate / rod / rail stock | `ironworks/rolling/` |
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
| I16 Decor and traps | Fences, lampposts, fire escape, Enamelled Cast Iron; Napalm Sprayer, Acid Spill Trap (`traps.md` pattern) | `ironworks/decor/`, `traps/` |
| I17 Polish | ~8 Ponder scenes, 10 advancements, 4 JEI categories + info pages, Display Sources | `ironworks/ponder/` etc. |

## Build plan (Hydrogen main, subagents)
1. Main: I15 mixins and shared heat bus, I11, gates, review.
2. Subagent A (bulk JSON, copy named siblings): assets, loot, lang, tags for I1-I14, I16.
3. Subagent B (Java): I2, I3, I4, I5. Subagent C (Java): I6-I9, I12-I14. Each uses `Workspace: share` while parallel, own holder, one contiguous lang block.
4. Main: I10, I17, then verification.

## Verification
`./gradlew build`, `python3 tools/check_all.py` (NOT `--fast`), `python3 tools/check_boot.py` (+ `--sable`), `python3 tools/check_log.py` after a run. Run `python3 tools/gen_guide_toc.py` after editing guides.

## As built (I2-I5)
- **I2 Cupola Furnace** (`ironworks/cupola/`: `Cupolas`, `CupolaFurnaceBlock`, `CupolaFurnaceBlockEntity`, `CupolaMeltingRecipe`): 4 input slots, 8000 mB drain-only tank, `cupola_melting` recipe type (`cast_iron_offcuts` -> 108 mB `molten_cast_iron`, 75% of 144 mB ingot, heated, 100 ticks; optional `boostAir` 1.5x speed).
- **I3 Ladle** (`ironworks/ladle/`: `Ladles`, `LadleBlock`, `LadleBlockEntity`, `LadleItem`): 2000 mB tank accepting `molten_cast_iron`, `molten_slag`, `molten_glass`.
- **I4 Mold Row** (`ironworks/mold/`: `MoldRows`, `MoldRowBlock`, `MoldRowLaneBlock`, `MoldRowBlockEntity`): 3-wide `parallel_mold_row` (36 SU/RPM) and `routed_mold_row` (54 SU/RPM) extending `SandCasterBlockEntity`.
- **I5 Rolling Mill** (`ironworks/rolling/`: `RollingMills`, `RollingMillBlock`, `RollingMillBlockEntity`, `RollingRecipe`): `rolling_mill` (8 SU/RPM) and `compressed_rolling_mill` (64 SU/RPM), `rolling` recipe type (iron/copper/gold/cast iron ingots -> sheets, 100 ticks).
