# Fabrication update

Machines that turn metal into "boilerplate" parts (shafts, pipes, cogs, casings, rails, brackets...) at better yields than crafting, the way Create's Mechanical Saw makes 6 shafts per Andesite Alloy instead of crafting's 4. There is one machine per metal tier, and each is a different metalworking process with its **own** part families. Only shafts and fluid pipes are made at two tiers (Extruder and Die Caster); every other part has exactly one Fabrication machine. Keep this file up to date when changing the system; the sections marked *(planned)* are the agreed design, rewritten as each stage is built; the Foundation section is built.

Package `fabrication/` (holder `Fabrication`, client `fabrication/client/FabricationClient`, JEI `compat/jei/FabricationJEI`), one sub-package per machine. Generator `tools/fabrication/gen_fabrication_recipes.py` with the cost model `tools/fabrication/part_costs.py`.

## Foundation (stage 0, built)

No machines yet; this is what the later stages plug into.
- **Holders** (one line per machine per method, so parallel stages only add lines; each method has a `// stage hooks: one line per machine` comment): `fabrication/Fabrication` (`init()`, `register(bus)`, `commonSetup()`, `registerCapabilities(event)`, `tabItems()` after the Industry's, and an empty `DISPLAY_SOURCES` register bound in `register`), `fabrication/client/FabricationClient` (`init(bus)`, `registerRenderers`, `registerVisuals`), `compat/jei/FabricationJEI` (`addCategories`, `registerRecipes` for info pages, `registerCatalysts`). Hooked in next to the Industry's calls in `CreateEvenMoreRecipes`, `CreateEvenMoreRecipesClient` and `CreateEvenMoreRecipesJEI`. A machine lives in `fabrication/<machine>/` with a sub-holder and a `client/<Machine>Client`.
- **Advancement root** `advancement/fabrication/root` (icon `create:shaft`, background smooth stone; lang `advancements.createevenmorerecipes.fabrication.root.*`) = obtain any item of the item tag `createevenmorerecipes:fabrication_items`. The tag is **empty** (the criterion cannot fire yet, the data loads fine); the Stamping stage adds every Fabrication machine, Die, Hob and Offcut to it.
- **Cost model** `tools/fabrication/part_costs.py` (stdlib, importable from `tools/`; `python3 tools/fabrication/part_costs.py` prints a table). Per-metal vectors in nuggets (iron, gold, copper, zinc, brass, bronze, steel, blazesteel, netherite): ingot = sheet = 9, block = 81, molten 10 mB = 1, Andesite Alloy = 1 iron nugget, Brass Ingot = 4.5 copper + 4.5 zinc (Create's mixing; the `brass` slot stays 0), Bronze/Steel/Blazesteel are metals of their own, Netherite Ingot = 9 netherite + 36 gold. Non-metal inputs are kept under `~<id>` keys (the generator scales them; no metal check looks at them). `CRAFT` is the hand-written crafting-style table (crafting, Create's saw `cutting`, stonecutting, item application, Mechanical Crafting bulk recipes that drop the electron tubes, encasing, smithing, priced-by-the-Salvager items), covering every part in this file plus everything the Salvager takes; an ingredient id that is neither a part, `BASE` nor `NONMETAL` raises at import. `hammering` and the four Fabrication dirs are READ from the JSON. `cheapest(item)` = fewest nuggets over every route, other metal results (Offcuts) subtracted at their `chance`; `baseline(item)` = crafting-style routes and hammering only (not the saw, not the bulk crafting recipes), the reference of the ladder. Pitfalls found while writing it: the tiered pipe recipes are 8 lower pipes + 1 sheet for 8 (not 4 pipes), so the Extruder's "4 lower pipes + sheet" needs re-deriving from the 8-pipe batch; the two bulk Mechanical Crafting recipes (24 Brass Funnels, 12 Brass Tunnels, a Logistics Mechanism instead of electron tubes) are cheaper than crafting, so those parts' `cheapest` is below their baseline; Create's saw makes shafts at 6 per alloy, so `cheapest(shaft)` is 1/6 nugget although the ladder measures against crafting's 4.
- **Generator and checker** `tools/fabrication/gen_fabrication_recipes.py`: one `Machine` table per recipe type (`STAMPING` 1.5, `EXTRUDING` 2, `HOBBING` 2.25, `DIE_CASTING` 2.5), each a list of `Part(out, inputs, nonmetal, fluid, offcut, extra, target)` filled by the machine's stage (its hook comment names the spot). `pick_batch` picks the smallest batch k (up to 64) whose ratio is <= the target and >= 90% of it, scaling non-metal inputs with the parts made (rounded up) and subtracting the expected Offcut. It writes `recipe/<dir>/<name>.json` (type `createevenmorerecipes:<dir>`, machine keys from `extra`, repeated ingredient entries for counts), deletes stale files, then checks: (1) every Fabrication route's ratio vs the baseline is <= 2.5; (2) no loops: every recipe in the data dir that takes a costed part and returns metal returns strictly less per metal than its inputs are worth (for the Salvager exactly the part's cheapest cost); (3) Fabrication outputs and Offcuts are not inputs of `recipe/*/{ore,refinery,alloy,gem}/` and no Offcut is in a nugget tag. Exit 1 on a violation. `--yields` prints the part table, `--selftest` tests the picker on sample parts.
- **Run order**: `python3 tools/fabrication/gen_fabrication_recipes.py`, then `python3 tools/gen_salvage_recipes.py` (its 75% is now taken from the cheapest route via `part_costs`; the Trip Hammer made Bucket, Cauldron, Minecart and Shears cheaper than crafting, which made the old returns loop), then the first script again. All three leave `git status` clean on a rerun.
- Stage 0 changed these Salvager returns (full durability, iron nuggets): Bucket 20 -> 13, Cauldron 47 -> 33, Minecart 33 -> 23, Shears 13 -> 10.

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

## Extruder (Bronze, built)

Package `fabrication/extruder/`: `Extruders` (holder: recipe type `EXTRUDING`, block/item/BE `EXTRUDER`, arm point, 8 SU per RPM; hooked into `Fabrication` and `FabricationClient`), `ExtruderBlock` (shaft on the TOP, `neighborChanged` asks for a heat scan), `ExtruderBlockEntity`, `ExtrudingRecipe`, client `extruder/client/ExtruderClient` (renderer + Flywheel visual), JEI `compat/jei/ExtrudingCategory` (hooked into `FabricationJEI`: category, and an info page `createevenmorerecipes.info.fabrication.extruder` whose numbers are copied by hand from the code and the table below).
- **Machine**: Workshop base (`WorkshopMachineBlockEntity`), layout 3 input slots, 4 output slots, no tanks of the base; `processing_time` is in ticks at 16 RPM (every recipe 80). Powered from the top like the Pressure Forge, with a heater directly below: it needs **Heated or hotter** (`AutoclaveHeat.of(below).satisfies(HEATED)`: Blaze Burner, Lava Heater, Extreme Blaze Burner, scanned on lazy ticks and neighbour changes). Without it the state is `NEEDS_HEAT` ("Needs a heater below", via the base's `needsHeatText()` hook), `speedMultiplier()` is 0, a finished cycle waiting for room cannot complete, and nothing is consumed. It implements `HeatDemander` (`heatDemand()` = HEATED while it has a recipe, is not stalled and turns), so a **Lava Heater** under it burns lava only then; the Lava Heater asks any `HeatDemander` above it (a change to `LavaHeaterBlockEntity.findWork`, which also stops the Autoclave and Crucible being heated for free by a Lava Heater). Display Sources are not hooked yet (the Workshop one would say "Needs Ultra heat"; stage 6).
- **Lubricant tank** (`lubricantTank()`): 1000 mB, fill only, accepts only `createevenmorerecipes:gear_oil` (`KineticTier.GEAR_OIL`) and `createevenmorerecipes:plant_oil` (`WorkshopFluids.PLANT_OIL`); the capability is on every side but the bottom (the heater). A run drains 1 mB in `consume` (so a run that does not fit its output never pays). A lubricated run gives +12.5% items: `rollItemResults` adds `count / 8` extra items to every result plus one more with chance `(count % 8) / 8` (a run of 8 shafts always gives 9, a run of 1 lightning rod gives 2 once in 8), so the expected yield is exactly 1.125x. Gear Oil also makes `speedMultiplier()` 1.25 (80 ticks become 64). `onRunsCompleted` awards `fabrication/well_lubricated` (via `FanAdvancements.awardNear`, impossible criterion). Goggles: name/state/stress (base), heat, lubricant (mB and fluid) or "Not lubricated", and what the filter is set to.
- **Filter slot** (Create `FilteringBehaviour`, on any horizontal face): `matches(recipe)` also requires the filter to pass the recipe's FIRST result (empty filter = any); `recipes()` is sorted by recipe id (cached per recipe manager, like the Loom's), so with no filter the lowest id that matches runs (1 iron ingot makes Iron Nails before Iron Rod). The filter callback forgets the current recipe and re-stores slot 0 so the base searches again.
- **Recipe type** `createevenmorerecipes:extruding` (`ExtrudingRecipe`, standard processing JSON via `WorkshopRecipeType.create`): repeated item ingredient entries for counts (up to 128 entries), item results, no fluids. Written by the generator; never hand-edit `recipe/extruding/`.
- **Recipes** (generator `EXTRUDING` table, target 2x, picked batches; lubricated they count 2.25x against the 2.5x cap: `BONUS = {"extruding": 9/8}` in `gen_fabrication_recipes.py` multiplies every extruding route's ratio before the cap check, and the recyclers still return strictly less than the unlubricated cost, 75% against 89%):

| Product | Inputs | Makes | Ratio |
|---|---|---|---|
| Shaft | 1 Andesite Alloy | 8 | 2.0 |
| Piston Extension Pole | 1 Andesite Alloy + 4 planks | 16 | 2.0 |
| Fluid Pipe | 2 Copper Ingots | 5 | 1.875 (the smallest batch within 10% of 2x) |
| Iron / Bronze / Steel / Blazesteel Fluid Pipe | 8 pipes of the tier below + 1 ingot of the metal | 16 | 2.0 (crafting is 8 + 1 sheet -> 8) |
| Iron / Bronze / Steel Rod | 1 ingot | 4 | 2.0 |
| Steel Wire | 1 Steel Ingot | 8 | 2.0 |
| Iron Nails | 1 Iron Ingot | 24 | 2.0 |
| Bronze Rivets | 1 Bronze Ingot | 12 | 2.0 |
| Chain | 4 Iron Ingots | 9 | 2.0 |
| Lightning Rod | 1 Copper Ingot | 1 | 2.0 |
| Tripwire Hook | 1 Iron Ingot + 2 sticks + 2 planks | 4 | 2.0 |
| Belt Connector | 3 Dried Kelp | 1 | 2.0 (compared by its kelp: crafting takes 6) |

  Nothing was dropped. Re-pricing side effects: the Tripwire Hook is cheaper now, so the Salvager's crossbow return went 10 -> 8 iron nuggets (`gen_salvage_recipes.py`). Run order: fabrication generator, salvage generator, fabrication generator again.
- **Crafting** `recipe/crafting/fabrication/extruder.json`: 2 Bronze Gears + Thermal Mechanism (top row), Bronze Sheet Block + Copper Casing + Bronze Sheet Block, Bronze Sheet Block below the casing. It is in the Thermal-gated list (`thermal.md`, CLAUDE.md).
- **Advancements** `fabrication/extruder` (place it, child of `fabrication/root`) and `fabrication/well_lubricated` (child of it); the block is in the tag `createevenmorerecipes:fabrication_items`.
- **Assets**: `tools/fabrication/gen_extruder.py` writes `models/block/extruder/{block,ram,item}.json` (footing, four corner posts round a glowing billet chamber, lintels, top plate and collar, a die nozzle on the south face, a lubricant port on the west face; the ram is a plunger head and two stems that press down 5 px once per shaft turn, `ExtruderClient.drop`) and the bronze textures under `textures/block/extruder/` (recoloured from Create's copper casing and the Bronze Sheet Block). Blockstate, item model, loot table, mineable tag and the block's name/tooltip lang keys are plain assets. Rendering has not been looked at in a client.
- **Testing**: a temporary game test (Extruder on an Extreme Blaze Burner or a Lava Heater, `create:creative_motor` above it at 16 RPM): 17 recipes parse; no progress and state `NEEDS_HEAT` on stone; 1 Andesite Alloy -> 8 Shafts; the filter picks Iron Rod over Iron Nails, no filter gives Nails; Plant Oil (water and Gear Oil refused, no draining) 16 alloys -> 144 shafts and 16 mB used; Gear Oil 9 shafts in 65 ticks; a Lava Heater burns no lava while the Extruder is idle and burns it while it works.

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

One at a time, each merged into branch `fabrication` before the next: 0 foundation (holders, cost model, loop checker, salvage fix), 1 Stamping Press + Dies + Offcuts, 2 Parallel/Routed Stamping Press, 3 Extruder (built), 4 Gear Hobber + Hobs, 5 Die Caster, 6 Display Sources, Ponder, JEI Part Yields + info, docs and version bump.
