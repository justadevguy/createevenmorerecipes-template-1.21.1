# Fluid Expansion V

<!-- tldr -->
**TL;DR** Plan `guide/plans/archive/fluid-expansion-5-plan.md`. Chat 1 (Clean water) built: four table machines, flocculant, two pipe devices, water dial and tank alarms, Drinking Fountain and Water Cooler, crystal decor. Chat 2 (Lines and storage) built: three hose tiers and couplings, Hose Crimper, Dosing Valve, Water Main, three tank plates, Cistern, Brine Tank, Gas Holder. Chat 4 (Pressure and hydraulics) built: Intensifier Pump, three fluids, Waterjet Cutter, Parts Washer, Water Monitor, Hydraulic Jack, Pressure Washer and backpack. Chat 3 (Water power) built: Salinity Power Unit, Current and Tesla Turbine, Pumped Storage, Chain Pump, two Desalination Plant recipes, pressure hull decor. Water reuses FE III's `hard_water`, `soft_water`, `potable_water`; no new drinking or softened fluid. Chat 5 (Living water) built: fish farming, CO2 Extractor, Ice Maker, diving gear and air pump, District Radiator, Snow Gun, Item Flume, Municipal Waterworks.
<!-- /tldr -->

## Chat 1: Clean water
- **Machines** (`machines_table.py`): Membrane Press (`membrane_pressing`: 2-3 Membranes per bushing), Ion Exchange Column (`ion_exchange`: softens hard water, desalts brackish water; resin comes out as Spent Resin and is regenerated with salt), Salt Crystallizer (`salt_crystallizing`, heated: salt plus Halite, Rose Salt and Epsom Salt crystals; named so because `crystallizing` is Deep Freeze's), Flocculator (`flocculating`: silt water, greywater, sewage, brackish water with Flocculant).
- **Items / fluid**: Alum (clay + sulfur + water, heated) mixes into Flocculant. Ion Exchange Resin from PVC resin + sulfur.
- **Pipe devices**: Chlorinator (Soft Water -> Potable Water, stops on signal), UV Steriliser (2 mB Rain Water -> 1 mB Potable, runs on signal).
- **Redstone**: Water Level Dial (wall, alarm at 3 or less), Low Tank Alarm (0-3), Full Tank Alarm (13+).
- **Custom** (`water/`): `Water5`, `FountainBlock`, `FountainBlockEntity` (`SmartDevice`, 2000 mB, 250 mB a sip; Potable = Regeneration 6 s, Soft = Absorption 30 s, Chilled = Fire Resistance 20 s, Mineral = Speed + Haste 30 s, plain water puts out fire; a Cooler beside a Cold Plate at Chilled or colder doubles). Assets: `tools/fluids5/gen_fountains.py`.
- **Decor**: Halite / Rose Salt / Epsom Salt block sets and two salt lamps (`gen_decor.py`).
- No metal comes out of any water recipe.

## Chat 2: Lines and storage
All from tables (`links`, `machines`, `pipe_devices`, `networks`, `attachments`, `towers`, `advancements`, `scenes`).
- **Couplings** (mB a tick, blocks): Braided 100 / 32 (bronze), Reinforced 250 / 64 (steel, made from Braided), Quick 400 / 6 for two builds alongside (Sable works through the link kit). Each has its own hose.
- **Hose Crimper** (`hose_crimping`): 3 hoses for the material the bench turns into 2.
- **Dosing Valve**: one dose (10 to 1000 mB) per redstone pulse; Compressed too.
- **Water Main**: 200 mB a tick, 256 pieces, only `#water_main` fluids. New optional `"only"` key in `networks_table.py` (`NetSpec.only`).
- **Plates** (on tanks): Overflow (over 90% goes into the tank behind), Void (over 90% destroyed), Low Level (signal at 10% or less). New kinds `overflow` and `low` in `attachments_table.py`.
- **Tanks**: Cistern (32000 mB a block, `#water_main`), Brine Tank (16000, `#brines`), Gas Holder (16000, gases).

## Chat 3: Water power
- **Salinity Power Unit** (+ Compressed; `water/SalinityUnitBlockEntity` on `TankGeneratorBlockEntity`, new `needsBoost()` hook: the boost tank is a second ingredient): 250 mB Brine + 250 mB fresh water a second -> 500 mB Brackish Water, 16 RPM, 1024 SU. Desalting that back costs far more than it gives. No Supercompressed.
- **Current Turbine** (`generators_table.py`, new fuel `"submerged"`: water on 4 of the 5 non-shaft sides; flowing, ocean or river 32 RPM, else 16; 768 SU). **Tesla Turbine**: steam 100 mB/s or superheated 50 mB/s, 128 RPM, 1024 SU.
- **Pumped Storage** (`AccumulatorKind.PUMPED` in the flywheel accumulator classes, registered in `KineticTier`): capacity = water mB x height x 16 SU·ticks of the first water tank up to 24 above, at most 6,144,000; 1024 SU in and out; 70% of the charge is kept; water is not used up; no water empties it.
- **Chain Pump** (+ Compressed; `water/ChainPumpBlockEntity`, `KineticDevice`, 8 SU/RPM, min 16 RPM): 1000 mB per 40 ticks at 64 RPM from a source block up to 32 below; water with 2 source neighbours is kept, other sources are consumed; pushes into a tank above.
- **Desalination Plant**: brackish osmosis (4000 -> 3200 water + 800 brine) and brine crystallizing (2000 -> 12 salt + Halite, heated).
- **Decor**: Pressure Hull set, Hull Porthole, Hull Drainpipe.
- Assets: `tools/fluids5/gen_power.py`.

## Chat 4: Pressure and hydraulics
- **Intensifier Pump** (+ Compressed, Supercompressed; `water/IntensifierPumpBlockEntity`, `KineticDevice`, 16 SU/RPM, min 64 RPM): 250 mB water -> 250 mB High-Pressure Water per 20 ticks at 64 RPM, pushed into any tank touching it.
- **Fluids** (`fluids_table.py`): High-Pressure Water (only from the pump), Abrasive Slurry (sand + flint + water), Quench Polymer (PVC Resin + water, heated; `quench_tempering` at 25 mB, `cryo_quenching` hardened sheet at 50 mB).
- **Machines** (`machines_table.py`): Waterjet Cutter (`waterjet_cutting`, two fluids: panes, gaskets, quartz/amethyst/glowstone/prismarine blocks back to pieces; hard ones need slurry), Parts Washer (`parts_washing`: plates, moss, copper tarnish, sticky pistons).
- **Water Monitor** (`area_devices_table.py`): 10 block jet on redstone, douses and pushes; Compressed reaches 20.
- **Hydraulic Jack** (`water/HydraulicJackBlockEntity`, `JackRamBlock`): signal from any side but the top lifts the block above by one for 250 mB; block entities, unbreakable and non-pushable blocks stay. Riders go up with it (`SableCompat.toGlobal`).
- **Gear** (`gear_table.py`): Pressure Washer (moss and tarnish, 50 mB a click), Washer Backpack (8000 mB, fills water gear).
- Assets: `tools/fluids5/gen_pressure.py`.

## Not done / not seen
- Running machines, Ponder scenes, JEI pages and the drink effects have not been seen in game.
- Compressed twins for the Fountain and Cooler are not made.

## Chat 5: Living water and finale
- **Machines** (`machines_table.py`): Fish Hatchery (`fish_hatching`: brood cod or salmon + Fish Feed, the brood comes back with 2 fry), Raceway (`fish_raising`: fry -> fish, leaves Greywater), Supercritical CO2 Extractor (`supercritical_extraction`, heated: seed oil, fish oil, triple-yield dyes; a fifth of the gas is lost), Ice Maker (`ice_making`: Ice, Packed Ice, Blue Ice with a Cold Plate).
- **Items / gear**: Fish Feed, Cod and Salmon Fry; Surface Diving Helmet (night vision) and Diving Flippers (dolphin's grace), 3600 s each.
- **Custom** (`water/Living5`): **Diving Air Pump** (8 SU/RPM, min 16 RPM; water breathing to helmet wearers under water within 32, bubble trail as the hose); **District Radiator** (100 mB/s steam -> 80 mB water, or hot oil -> thermal oil 1:1; thaws snow/ice and stops freezing within 12; redstone shuts it off; deliberately no machine heat, so it cannot fire the boiler that feeds it); **Snow Gun** (redstone, 25 mB a layer, up to 3 layers, 8 blocks ahead); **Item Flume** (`REACH` state 32 from adjacent water, no block entity, carries item entities). Assets: `tools/fluids5/gen_living.py`.
- **Grand Multiblock**: Municipal Waterworks (Steel, 5x4x7): the four flocculating recipes x4 and Soft -> Potable Water in bulk.
- None of the custom blocks have Compressed versions. Nothing of this chat has been seen running in game.
