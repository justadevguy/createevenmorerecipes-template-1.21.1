# Fluid Expansion II update: decisions, rules, shared infrastructure, mechanics hooks

Part of `guide/systems/fluid-expansion-2.md` (the hub holds the TL;DR and the part list).

## Decisions (user, 2026-12-10)

- Ship as ONE version with staged merges. All 12 content lines are in.
- ONE optional big system: **Hydraulics** (fluid power). NOT included: Flow Battery / Fuel Cell, Unstable (explosive) fluids, Radiation. So Nitroglycerin is a plain fluid: it never explodes (flammable only).
- Propellants are built here; the Rocket update (`rocket-update-plan` in memory; not built) will require them. Nothing here depends on rockets.
- Extras taken (proposed, not objected to): 14 more placeable fluids, Compressed / Parallel / Routed tiers of the Brewing Kettle, Injection Molder, Sewage Digester and Pharmacy Reactor, Display Sources, Ponder, JEI info pages for every fluid, advancements. Dropped as duplicates: Keg and Fluid Crate (Canisters exist, and Hardware already has "Nail / Bolt Keg" blocks), a Glaze fluid (the 16 `glaze_<colour>` items and Painted Steel Plating exist).

## Rules (on top of CLAUDE.md "Rules that cross systems")

- **Existing fluids are untouched** except by new recipes. Never re-register an id in `fluid_type.*` (check `en_us.json` first; Create already has `create:tea`, `chocolate`, `honey`, `milk`, `potion`). Existing here and reused as inputs: `ethanol`, `glycerin`, `plant_oil`, `mash`, `tannin`, `creosote`, `biogas`, `helium`, `kerosene`, `jet_fuel`, `naphtha`, `liquid_fertilizer`, `cider`, `mead`, `vinegar`, `cream`, `maple_syrup`, `tree_sap`, `fish_oil`, `soluble_oil`, `distilled_water`, `road_paint`, `fire_foam`, `coolant`.
- **No metal**: nothing here outputs or feeds a metal ingot, nugget, dust, crystal, slurry, or any part of the ore line. Mining Fluids and Charges never multiply ore drops. tools/fluids2/gen_fe2_recipes.py (planned) checks it (reuse the F8 loop check, which follows main flows of 200 mB or more).
- **Liquid Experience** comes only from Experience Nuggets (Acid Etcher output) and Bottles o' Enchanting, nothing renewable: no orb collection, no mob-farm hook, no sifting.
- **Thermal gate**: every Bronze machine contains a Thermal Mechanism; Steel chemistry machines the Chemical Mechanism; Cast Iron through `#c:plates/cast_iron` / `gated/` tags (never the plain `c:` tags). Wooden Cask / Tap (no kinetic, wood) take the Andesite Mechanism (Frontier rule: no Bronze, Cast Iron, Steel or Thermal Mechanism in a base-tier pre-Bronze recipe; only Compressed versions may).
- **Blazesteel gate** and **Oxy-Hydrogen gate** are untouched: nothing here produces Dry Hydrogen or Liquid Oxygen. `liquid_hydrogen` is liquefied FROM Dry Hydrogen (4:1, Cryo Chiller / Gas Compressor), never made another way.
- **Gases** follow `fluid-expansion.md` "Gases": no bucket, only pressure-rated containers hold them (grade >= 2, Compressed, Cylinders, Dewar), non-rated tanks vent 10% per random tick.
- **Plastic melt temperatures**: PVC tier pipes melt in any fluid of 400 K or hotter. Molten plastics (below) are 450-560 K, so they need Cast Iron, Steel or Titanium pipes and tanks.
- **Hand-copied numbers**: lang, JEI info pages, goggles and this file quote yields, speeds, capacities; change all together. Run `python3 tools/check_all.py --fast`.

## Shared infrastructure (X0)

Extend `fluids/ExpansionFluids` / `ExpansionFluid` (do not fork it) with:

- `int temperature` (0 = Kind default) and `int light` (-1 = Kind default) on `ExpansionFluid`: molten plastics 450-560 K, light 0; Hot Fluids tag membership stays `>= 1000 K` (none of the new ones).
- An `Extra` set on the fluid for the new behaviour hooks (not new global flags): `LEAK_EFFECT` (open pipe end / leak effect, see Ender Vapor, Dragon's Breath), `FUEL` (listed in `ExpansionFuels`).
- All fluids are registered in ONE data class `fluids2/Fluids2.java` (the table below as code) that calls the existing `ExpansionFluids` helper, so tint, bucket, texture and lang come from the same row. Gases get no bucket; every other fluid gets `<id>_bucket` (`SealedBucketItem` unless placeable).
- Tags (`data/createevenmorerecipes/tags/fluid/`): extend `corrosive`, `corrosive_strong`, `viscous`, `gases`, `cryogenic`, `toxic`, `flare_fuels`, `jerrycan_fuels` (where fuels); new tags `drinks` (bottled via filling), `paints` (the 16 + primer + lacquer), `hydraulic_fluids`, `rocket_propellants` (liquid fuels and oxidisers, for the Rocket update), `aging_spirits`. The generator that writes lang / tags is tools/fluids2/gen_fe2_core.py (planned) (textures for the Kinds reuse `tools/fluids/gen_fluid_textures.py`; new tint ramps per fluid come from the table).
- Item tag `fluids2_buckets`. One JEI info page per fluid (`createevenmorerecipes.info.fluids2.<id>`).
- `FluidHazards` (existing): `isToxic`, `corrosionLevel`, `viscosityDivisor` tables get the flags below. Viscous ones (V): molasses 8, plaster 4, cement_slurry 4, epoxy_resin 4, sewage 2, manure_slurry 4, napalm 8, pu_foam_mix 2, sugar_syrup 4, hydraulic_fluid 2 (cold: ÷1 when heated like other oils), digestate 2, soul_oil 2, nitroglycerin 2.

### Placeable fluids (14; `ExpansionLiquidBlock` effects)

| id | Effect |
|---|---|
| soul_oil | entities in it get Slowness I; flammable with blue soul-fire that burns only entities that are not fire resistant; makes no light above 7 |
| napalm | very sticky: Slowness II and sets entities on fire for 10 s on contact; burns on water too; burns out after ~400 ticks |
| molasses | Slowness III, no jump (honey-like), bees like it |
| sewage | Nausea 5 s every 2 s; a source in water spreads Poison I to fish; flammable gas bubbles are particle only |
| manure_slurry | Slowness I, Hunger every 5 s; fertilises adjacent farmland as bonemeal (10% per random tick, source only) |
| plaster | a source sets to **Plaster** (block, white) after 600 ticks; Slowness I |
| cement_slurry | a source sets to **Cement Block** (grey, harder than plaster) after 1200 ticks |
| epoxy_resin | a source hardens to **Epoxy Block** after 800 ticks (glass-hard, translucent amber) |
| whitewash | a source soaks into an adjacent stone / log / cobble block and turns it Whitewashed (`whitewashed_*` family); the source stays |
| liquid_experience | entities standing in it get 1 XP every 40 ticks (cap 20 XP per fluid block per hour via a saved counter; stops when the source is drained by pipes) |
| greek_fire | burns even under water (sets Fire on top, 30 s on entities); extinguished only by Fire Foam |
| acid_wash | 3 damage per second to living things (damage type `createevenmorerecipes:acid`), dissolves dropped Corroded items |
| nether_brine | like lava for entities not fire resistant (4 dmg/s, sets on fire), source cannot be extinguished by water; turns a touched water source into Salt Crust |
| liquid_helium | cryo: freeze ticks, turns an adjacent water source to Ice, a source boils off after ~100 ticks into Helium cloud (particles) |

## Mechanics hooks (small, no new global system)

- **Fuels** (`ExpansionFuels`, one table of burn ticks per mB like Oil Works): Soul Oil (Burner, blue "soul" flame colour, 90 s per 1000 mB at the Burner's fuel use), Butanol, Algae Oil, Bio Jet Fuel, Rocket Kerosene, Liquid Methane, Liquid Hydrogen (Turbine only, 16 ticks per mB, the best fuel), Lignin Liquor (poor). Gas Turbine: `GasTurbineBlockEntity.ticksPerMb` rows for Butanol 11, Bio Jet Fuel 14, Rocket Kerosene 13, Liquid Methane 10, Liquid Hydrogen 16; add them to `jerrycan_fuels` where liquid and not cryogenic.
- **Cold Plate** (`ColdPlateBlockEntity.COOLINGS`): Antifreeze (CHILLED, 5 mB per 20 work-ticks, returns Spent Coolant), Liquid Helium (CRYOGENIC, 5 mB, boils off into Helium 1:4). Two rows; no new `ColdLevel`.
- **Tree Tap** (`fluids/tap/TreeTapRecipe`): add Crimson Stem / Warped Stem species (Crimson Sap, Warped Sap, 100 mB per 10 s, needs the Nylium-side stem; the tap works in the Nether).
- **Wellhead frack boost** (Oil Works `oilworks/sources`, read `oilworks.md` "Sources and logistics"): a Wellhead (any tier) with Fracking Fluid piped to its input tank (100 mB per 10 s) drains the deposit at 2x its rate and yields 1.5x per drain for as long as the tank has fluid; a deposit that is "frack-drained" has its remaining budget cut by 25% once (saved on the deposit). Proppant Slurry added to the same tank: yield 2x instead of 1.5x and no budget cut.
- **Leak effects** for Ender Vapor / Dragon's Breath in the existing `FluidDecay` leak code (a `Map<Fluid, LeakEffect>` lookup, no mixin).
- **Reverse Osmosis** needs the Steel machine's own heat-free pressure: pure machine logic.
- **Mixins**: none planned. If Hydraulics or the Sprayer modes turn out to need one, ask first (Opus only).
