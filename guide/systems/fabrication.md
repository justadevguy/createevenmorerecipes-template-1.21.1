# Fabrication update

Machines that turn metal into "boilerplate" parts (shafts, pipes, cogs, casings, rails, brackets...) at better yields than crafting, the way Create's Mechanical Saw makes 6 shafts per Andesite Alloy instead of crafting's 4. There is one machine per metal tier, and each is a different metalworking process with its **own** part families. Only shafts and fluid pipes are made at two tiers (Extruder and Die Caster); every other part has exactly one Fabrication machine. Keep this file up to date when changing the system; the sections marked *(planned)* are the agreed design, rewritten as each stage is built.

Package `fabrication/` (holder `Fabrication`, client `fabrication/client/FabricationClient`, JEI `compat/jei/FabricationJEI`), one sub-package per machine. Generator `tools/fabrication/gen_fabrication_recipes.py` with the cost model `tools/fabrication/part_costs.py`.

## Yield ladder

Yield = parts per unit of the same inputs, relative to the cheapest crafting route (for parts with no crafting recipe, e.g. this mod's rods, gears, nails and rivets, the Trip Hammer's `hammering` recipe is the baseline).

| Tier | Machine | Target ratio | Notes |
|---|---|---|---|
| Iron | Stamping Press (+ Parallel, Routed) | 1.5x | Belt/depot press, swappable Dies |
| Bronze | Extruder | 2x (2.25x lubricated) | Needs Heated; Thermal-gated |
| Steel | Gear Hobber | 2.25x | Hobs wear out; Coolant doubles speed |
| Blazesteel | Die Caster | 2.5x (the cap) | Casts from molten metal; needs Ultra heat |

Shaft ladder: crafting 4 per Andesite Alloy, Create's saw 6, Extruder 8, Die Caster 10.

Rules (the generator enforces all of them and exits 1 on a violation):
- **2.5x is the hard cap** on any part from any machine, bonuses (lubrication, offcuts) included.
- **No infinite metal.** A part's metal cost is its cheapest route among crafting, `hammering` and the four Fabrication types, per metal (iron, gold, copper, zinc, brass, bronze, steel, blazesteel, netherite), offcut returns subtracted. Every recycler of a part (salvaging, and any melting/crushing/milling/mixing recipe that takes a part and gives metal) must return strictly less than that cost. `tools/gen_salvage_recipes.py` computes its 75% returns from this cheapest cost (it used to use the crafting cost, which made bucket, cauldron and minecart loop through the Trip Hammer).
- Counts are integers: the generator picks the smallest batch whose ratio is at most the tier's target and within about 10% of it. Non-metal inputs (planks, sticks, kelp, redstone, chests, barrels, torches, electron tubes) scale with the batch.
- Never multiply a mechanism or anything with a mechanism in it. No Thermal-gated item (see `thermal.md`) is made without a gated input, so the Die Caster makes Create's and the Iron tier's fluid hardware only, not Bronze/Steel/Blazesteel tanks, pumps, valves or smart pipes. Tiered fluid **pipes** are not gated.
- Fabrication outputs are never inputs to the ore line, and offcuts are not `c:nuggets`.
- The generator owns `recipe/{stamping,extruding,hobbing,die_casting}/` and the offcut recipes it writes; never hand-edit them.

## Stamping Press (Iron) *(planned)*

A press-shaped kinetic block (like the Mechanical Press / Trip Hammer) that stamps the item stack on a **plain belt or Depot** two blocks below. Recipe type `createevenmorerecipes:stamping`. Model it on the Trip Hammer (`workshop/trip_hammer/`: stroke, `BeltProcessingBehaviour`, supply slot, lanes), extending its code where the hooks fit; Trip Hammer behaviour must not change.
- **Die slot**: one Stamping Die, fitted by clicking the press with it (sneak-click with an empty hand takes it out). The die decides the family; each stamp costs 1 durability (256 uses). Dies: **Plate Die**, **Frame Die**, **Shell Die**, **Rail Die**. The recipe names its die; the die is never consumed by the recipe, only worn.
- **Supply slot** (like the Trip Hammer's) for a recipe's secondary item (stick, redstone, chest, torch, plank); the main stack on the belt gives the metal.
- **Filter** on top chooses among recipes that match the same stack and die (tested against the first result).
- **Offcuts**: each stamp has a 10% chance per run to also drop 1 Offcut of the metal (`iron_offcuts`, `copper_offcuts`, `gold_offcuts`, `brass_offcuts`; worth 1 nugget). 12 Offcuts + heated compacting -> 1 ingot; iron/copper/gold Offcuts also remelt (superheated mixing) at 5 mB each. Both are losses.
- Families (1.5x): Plate Die = Metal Bracket, Heavy/Light Weighted Pressure Plate, Iron Door/Trapdoor, Copper Door/Trapdoor. Frame Die = Metal Girder, Iron Bars, Andesite/Copper/Brass Bars, Ladders and Scaffolding. Shell Die = Chute, Bucket, Cauldron, Minecart, Hopper. Rail Die = Rail, Powered/Detector/Activator Rail (and Create's Track if its inputs allow it).
- **Parallel / Routed Stamping Press**: three lanes, built like the Parallel / Routed Trip Hammer (`ParallelTripHammerBlock`, `ParallelRow`, `RoutedMachine`, `LaneRoutes`). No Compressed or Compressed Parallel tier.
- Gate: early game (Mechanical Press + Iron Sheet Block + Andesite Casing). Parallel: Parallel Mechanism; Routed: + Logistics Node and Logistics Mechanism.

## Extruder (Bronze) *(planned)*

A Workshop-base machine (`WorkshopMachineBlockEntity`) that needs **Heated** under it (state `NEEDS_HEAT` otherwise, like the Pressure Forge). Recipe type `createevenmorerecipes:extruding`. Filter slot picks the product.
- **Lubrication**: a 1000 mB tank for Gear Oil or Plant Oil, 1 mB per run. Lubricated runs give +12.5% output (extra items by chance, so 2x becomes 2.25x expected); Gear Oil also runs 1.25x faster.
- Parts (2x): Shaft (8 per Andesite Alloy), Piston Extension Pole, Fluid Pipe (straight from copper ingots), this mod's Iron/Bronze/Steel/Blazesteel Fluid Pipes (4 lower-tier pipes + the sheet's metal), Iron/Bronze/Steel Rod, Steel Wire, Iron Nails, Bronze Rivets, Chain, Lightning Rod, Tripwire Hook, Belt Connector (dried kelp).
- Gate: Thermal Mechanism + Bronze Sheet Blocks + Bronze Gears (add it to the Thermal-gated list).

## Gear Hobber (Steel) *(planned)*

Workshop-base machine. Recipe type `createevenmorerecipes:hobbing`.
- **Hob slot**: a Hob is worn 1 per run. Iron 256 / Bronze 768 / Steel 2048 / Blazesteel 6144 uses (the Sifter mesh numbers).
- **Coolant**: a 1000 mB Coolant tank (the Cryo Chiller's fluid), 1 mB per run, doubles speed.
- Parts (2.25x): Cogwheel, Large Cogwheel, Gearbox, Vertical Gearbox, Clutch, Gearshift, Encased Chain Drive, Adjustable Chain Gearshift, Iron/Bronze/Steel Gear, Steel Encased Shaft/Cogwheel/Large Cogwheel, Clock, Compass.
- Gate: Kinetic Mechanism + Steel Sheet Block + Steel Gears + Steel Casing.

## Die Caster (Blazesteel) *(planned)*

Workshop-base machine on an Extreme Blaze Burner (**Ultra** heat). Recipe type `createevenmorerecipes:die_casting`: one molten fluid (90 mB per ingot, 10 mB per nugget; the `molten_<m>` fluids plus `molten_bronze` / `molten_steel`) and up to 2 items. Filter slot picks the product.
- Parts (2.5x): Shaft (Andesite + molten iron), Fluid Pipe (molten copper), Andesite/Copper/Brass/Railway Casing and Steel Casing with no wood (brass = molten copper + Zinc), Fluid Tank, Item Vault, Fluid Valve, Mechanical Pump, Smart Fluid Pipe, Iron Fluid Tank/Valve/Pump/Smart Pipe, Andesite/Brass Funnel and Tunnel, Anvil, Lantern, Soul Lantern.
- Gate: Blazesteel Sheet Blocks + Basin + Steel Casing.

## Extras *(planned)*

- JEI: one category per recipe type (Dies/Hobs shown as catalysts-in-slot), catalysts, info pages, and a **Part Yields** category: each part's crafting route next to its Fabrication route and the ratio (the generator writes the table to `assets/createevenmorerecipes/fabrication/yields.json`).
- Display Sources: status, die/hob wear, heat, lubricant/coolant.
- Advancements `advancement/fabrication/` (root = obtain any Fabrication machine): one per machine, worn-out die, full lubrication, coolant, and a challenge for casting 10 shafts from one Andesite Alloy's worth of metal.
- Ponder scenes for every machine.

## Build stages

One at a time, each merged into branch `fabrication` before the next: 0 foundation (holders, cost model, loop checker, salvage fix), 1 Stamping Press + Dies + Offcuts, 2 Parallel/Routed Stamping Press, 3 Extruder, 4 Gear Hobber + Hobs, 5 Die Caster, 6 Display Sources, Ponder, JEI Part Yields + info, docs and version bump.
