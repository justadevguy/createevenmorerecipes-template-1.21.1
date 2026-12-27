# Progression

The intended path from the first Workshop machines to the end game, and what gates each tier. Most tiers are gated by recipe inputs, not by advancements. The advancement tree under `advancement/` is tracking for the player, so a player can reach most machines earlier by hand if they have the materials. When a tier, gate or advancement root changes, update this file in the same change.

## Stage 1: Early game (Workshop and basic Create)

The entry point is the Workshop update, built on one shared machine base. Advancement root: `workshop/root`.

- **Seed Oil Press** (`oil_press`), which leads to the Bellows and the Coke Oven.
- **Mechanical Loom**, which leads to the Fisher, Rope and Waterproof Canvas.
- **Composter Drum**, which leads to the Honey Extractor, Rich Compost and Apiary Frame.
- **Sifter** and **Item Vacuum**, plus **Bulk Drying**.
- **Trip Anvil**, then **Trip Hammer**, then Forging, Grinding Wheel and Belt Anvil.
- **Coke Oven**, then Coke and Treated Wood.
- **Stamping Press** (Fabrication, Iron tier): Iron Sheets, a Mechanical Press and an Andesite Casing; stamps bars, plates, doors, rails and hollow parts at about 1.4x the yield of crafting, with four swappable Dies. No mechanism is needed. Advancement root: `fabrication/root`.

- **Hardware parts** (Hardware update, advancement root `hardware/root`): Iron Nails and Iron Gears are hand-craftable, and the Trip Hammer makes Rods, Wire, Springs, Bolts, Bushings, Ball Bearings and Brass Gears from sheets and ingots. Andesite-tier Workshop machines now need Iron Nails or Iron Gears, and Bronze-tier ones Bronze Bushings (the Trip Hammer itself is exempt). Part storage blocks (kegs, spools, rod bundles, crates), the **Nail Guns** (Nail Gun with Iron Nails, then the Rivet Gun with Bronze Bushings, then the Bolt Driver with Steel Ball Bearings) and the first **Machine Upgrades** (Bronze Bearing Kit, Spring Loader) come with them, and optional "hardware" crafting alternatives at about 1.5x yield for Create and vanilla blocks. See `guide/systems/hardware.md`.

The **Fan Extension** is also early. Its types are Sweetening, Growing, Sanding and Melting, under `fan/root`.

**Ore refining** starts here as well. Metals run Ore → Dust → Flotation Concentrate → Slurry → Ingot. Bronze is iron plus copper in a heated Mechanical Mixer; there is no tin. The **Flotation Cell** has its own advancement (`refinery/flotation_cell`).

## Stage 1.5: Frontier (pre-Bronze)

The Frontier update fills the gap between the Workshop machines and the Thermal gate with Create's own early tiers. Advancement root: `frontier/root`. Details in `guide/systems/frontier.md`. Nothing here needs Bronze or a Thermal Mechanism; only the four Compressed versions (Jaw Crusher, Pottery Kiln, Pot Still, Glassworks) are Bronze-graded and Thermal-gated.

- **Andesite** (gate: the **Andesite Mechanism**, crafted by hand from Andesite Alloy, Iron Gears, Iron Nails and a Cogwheel, or by sequenced assembly): Jaw Crusher (1 crushed ore per raw ore, no bonus), Debarker (Bark: Tannin, Bark Mulch for Bulk Growing, fuel), Tanning Vat (leather from Rotten Flesh, saddles), Pottery Kiln (bulk firing, glazes, charcoal + Creosote; Bellows-boosted), Horse Gin (animal power, harness bonuses), Andesite Alloy decor.
- **Copper**: Copper Kettle (a one-block steam generator, 2048 SU), Pot Still (Mash -> Ethanol, Distilled Water), Bulk Weathering (fan through an oxidized copper grate), Irrigation Sprinkler (Liquid Fertilizer), Storm Collector (lightning charge, un-oxidising, Fulgurite), Copper Tools (oxidise unless waxed).
- **Zinc**: the Galvanizing Vat dips iron in a Molten Zinc bath -> Galvanized Iron: casing, roofing / gutters / ducts / bars / chain / lamp, and the **Galvanized fluid tier** (1.5x). The fluid chain is now Iron -> Galvanized -> Bronze for tanks, valves, pumps, smart pipes and steam engines (pipes still go Iron -> Bronze).
- **Brass** (Create's Precision Mechanism): Brass Crafting Bench (kinetic autocrafter), Glassworks (bulk glass work on a heater), Brass Lathe (wood turning), Galvanized Item Vacuum (third vacuum tier with a filter).
- Catwalks in Andesite, Copper, Brass and Galvanized run through every stage.

## Stage 2: Thermal gate (first real milestone)

The **Thermal Mechanism** is made by sequenced assembly from a Precision Mechanism, using Forged Bronze Sheets (lava and water). It unlocks:

- The Lava Heater, the Burner Controller, the Boiler Monitor and the Thermal Fan Extension.
- The Bronze tier of tanks, pumps and steam engines (built from the Galvanized ones of Stage 1.5).
- The **Extruder** (Fabrication, Bronze tier): shafts, rods, pipes, nails and chains at about 2x crafting. It needs a Heated burner below it, and Plant Oil or Gear Oil lubricates it.
- The **Coil Winder** (Hardware, Bronze tier: Thermal Mechanism, Copper Casing, Bronze Gears and Bushings): wire and springs at 2x. Its Compressed tier takes Steel; the Parallel Coil Winder (three Coil Winders + a Parallel Mechanism) and the Routed one follow the Parallel and Logistics Mechanisms (stage 3).
- Cast Iron (Stage 2.5), then Steel, and later the Blazesteel gate.
- The **Chemical Mechanism** (Fluid Expansion F5a, built on a Thermal Mechanism with a Rubber Gasket, Steel Bolt, Glass Pane and Cast Iron Flange; no Plastic or PVC) gates the Steel chemistry machines: the **Chemical Reactor** (acids, soda ash, dry hydrogen, sulfur, formaldehyde, phenol, synthetic lubricant, smokeless powder) and the **Electrolyzer** (Purified Brine and Distilled Water into chlorine, hydrogen, lye and oxygen).

Many later recipes need it: the Centrifuge, every Compressed Steam Engine, the Extreme Blaze Burner and the Steel Canister each contain one. The rule is in `guide/systems/thermal.md`.

## Pyro gates (Fire and Combustion)

The **Fire Mechanism** (Precision Mechanism + Flint + Pine Pitch, no Bronze or Thermal) is the Frontier-safe mid gate for fire machines: rollers, mortars, detonators, mid engines, heat conduits, candle and fire-safety tools. The **Combustion Mechanism** (a Fire Mechanism + a Thermal Mechanism + Steel Sheets + Diesel) is the late gate for gas engines, gas burners, heat storage, upgrades and Compressed twins; it sits after Stage 2 because it holds a Thermal Mechanism. Details in `guide/systems/pyro.md`.

## Stage 2.5: Foundry (Cast Iron)

The middle heat step, between the Thermal gate and Stage 3. Create's heat levels stop at Heated and Superheated, so the Foundry adds a **temperature** inside its own machines (Cold 0, Warm 400, Hot 800, Blasting 1100, White-hot 1400, top 1700). Advancement root: `foundry/root`. Details in `guide/systems/foundry.md`.

- **Firebricks and Coke.** Fireclay Balls (clay, sand, gravel) bake into Firebricks. The Coke Oven (Stage 1) makes the Coke, and now also Coke Oven Gas. A **Coke Firebox** burns Coke as a Heated heater; it only goes Superheated with a hot blast.
- **Blast Furnace** (Thermal Mechanism, Firebricks, Bronze Plates): a 3x3x4 shell of Firebricks with Tuyeres (air in) and Taps (output out). Coke and Bellows heat it toward Blasting; a **Hot Blast Stove** takes it to White-hot. Iron ingots, Coke and flux (Calcite or Limestone) make **Cast Iron**, and only the Blast Furnace makes it: nothing smelts it from ore, so the ore cap is untouched and every Cast Iron item is Thermal-gated through the furnace. Molten output needs a Tap. A **Pyrometer** reads any of these temperatures.
- **Cast Iron** is fluid grade 3 (Bronze 2, Steel 4): Cast Iron tanks, pumps, valves, pipes, Steam Engines and the Canister, and the Cast Iron Casing and decor. It is brittle: the Trip Hammer cracks it into Offcuts instead of parts, so parts are **cast** in the **Sand Caster** (Fabrication, 2.1x, Heated, Casting Sand per run).
- **The hard Steel route.** Steel Fluid blocks are now built from Cast Iron blocks, so Steel sits above Stage 2.5. Besides the Superheated Mixer route (Stage 5), the **Bessemer Converter** (four Bellows at full speed, a Hot Blast Stove, flux and a Refractory Lining that wears out) blows 900 mB of Molten Cast Iron into 540 mB of Molten Steel: 0.6 Steel per iron against 0.75, so it is the hard way, not the cheap one.
- **Extras:** Flywheel Upgrade (Machine Upgrade: keeps a machine working 5 s after the shaft stops), Cast Iron Hobs, Dies and Mesh, Slag Wool insulation for the furnace, Basic Slag (a Bone Meal), the Cast Iron Skillet.

## Stage 3: Logistics and Parallel

- **Logistics Mechanism**, made by sequenced assembly from a Precision Mechanism. It opens the Logistics Node and Logistics Filter, the Compressed Packager and Compressed Frogport, and the Advanced Factory Gauge.
- **Parallel Mechanism**, made on a Logistics Mechanism. It opens the Parallel Press, Mixer and Deployer, which each work three lanes. Routed machines come after it, then Compressed Parallel.
- Hardware parts replace some inputs here: Logistics Node and Filter need Copper Wire, the Advanced Display and Redstone Links Gold Wire. The Mechanisms get cheaper Hardware routes once the parts are made by machine.
- Advanced logistics: Advanced Display Link, Advanced Redstone Link, Advanced Mechanical Arm and Advanced Redstone Requester, plus the Portable Stock Ticker.

## Stage 4: Kinetic tier (power grid)

The **Kinetic Mechanism** is built on a Parallel Mechanism. It needs Steel Sheet and **Gear Oil**, a heated slurry made from seeds, coal and water. The line covers:

- Steel parts (Steel Springs, Steel Ball Bearings, Brass Gears) are required by the Clockwork Spring, Overload Breaker, Steel Bearing and Gantry and Ratio Gearbox. The Steel Bearing Kit, Steel and Hardened Gearsets and the Advanced Spring Loader are the later **Machine Upgrades**.
- Steel Drill, Piston, Saw, Harvester and Plough. The Treadwheel and Steel Sail come from the Combustion Engine.
- Accumulator, Backup Power, Clockwork Spring, Ratio Gearbox and Overload Breaker.
- The Monitor, then Goggles, then the Power Grid.
- Wireless links, the Steel Bearing and Gantry, the Lubricator and the Friction Heater.
- The **Gear Hobber** (Fabrication, Steel tier): a Kinetic Mechanism and a Steel Casing with Steel Sheet Blocks and Steel Gears. It cuts cogwheels, gears and gearboxes at 2.25x with wearing Hobs (Iron to Blazesteel); Coolant from the Cryo Chiller doubles its speed.

## Stage 5: Industry (Steel and mid-game machines)

Steel is made in a superheated mixer (or, the hard way, in the Bessemer Converter from Stage 2.5). Steel fluid blocks (tank, pump, valve, pipe, Steam Engine) are built from Cast Iron blocks plus Steel Sheets, so they sit above the Foundry. The Industry update adds:

- **Steel Crucible**, then the Cheap Steel advancement.
- **Heat Exchanger** and **Flare Stack**.
- **Distillation Column**, which makes Creosote, Tar, Naphtha, Ethanol and Plant Oil.
- **Cryo Chiller**, which makes Coolant from Packed Ice and Distilled Water. It leads to Hardened Steel.
- **Salvager** (Scrap Heap), **Enchantment Extractor**, **Pressure Forge** and **Mechanism Fabricator**.
- **Asphalt** and **Bulk Freezing**.

## Stage 6: Blazesteel and Ultra heat (late game)

- **Blazesteel** is made in a superheated mixer from Steel Ingots, Netherite Scrap, Blaze Powder and an Ignition Core.
- Blazesteel is gated by Ultra heat, which only the **Extreme Blaze Burner** supplies. That burner is also Thermal-gated.
- Compressed Blazesteel is the top fluid tier, with an 80x tank.
- The **Die Caster** (Fabrication, Blazesteel tier): three Blazesteel Sheet Blocks on a Basin on a Steel Casing, powered from the top and working only on Ultra heat from an Extreme Blaze Burner. It casts molten metal into casings, tanks, pumps and 10 shafts per Andesite at 2.5x, the cap of the update.
- Only Bulk Fluxing may consume Blazesteel Blend or Blazesteel Crystal. The rule is in `guide/systems/fluids-and-metals.md`.

## Stage 7: Ore endgame (10x cap)

- The **Centrifuge**, the **Autoclave** and the **Ultra Autoclave**, with the Flotation Cell from Stage 1.
- The ore yield is capped at 10x per crushed ore. The cap is hard and final.
- Gems have their own line, up to Flawless Gems. Nothing turns a crystal or gem back into a lower step, and no metal is renewable. The rules are in `guide/systems/ore-refining.md`.

## Stage 8: Compressed tiers and late extras

- **Compressed machines** are graded by sheet block: Bronze, Steel and Blazesteel. Each is built from its base machine, three sheet blocks, a Thermal Mechanism and two gears. The Compressed Parallel factory gauge needs four Blazesteel Sheet Blocks. See `guide/systems/compressed.md` and `guide/systems/parallel.md`.
- **Network tier** adds the Smart Logistics Node, which has a route cost and smart filtering. The Dispatch Core (Quartz update, Q14) drives its Production Ports from stock goals. See `guide/systems/network.md`.
- **TaCZ automation** (needs TaCZ): the Mechanical Gunsmith, an ammo line (Mechanical Saw, then Sequenced Assembly into cartridge packs), and Deployers that load and fire guns. See `guide/systems/tacz.md`.
- **Fabrication** (built): one boilerplate-part machine per metal tier, each at a better yield than crafting and capped at 2.5x. They sit in the stages above: Stamping Press early (stage 1), Extruder after the Thermal gate (stage 2), Sand Caster with Cast Iron (stage 2.5, 2.1x), Gear Hobber with the Kinetic tier and Steel (stage 4), Die Caster at Blazesteel and Ultra heat (stage 6). The Parallel and Routed Stamping Presses follow the Parallel and Logistics Mechanisms (stage 3). See `guide/systems/fabrication.md`.
- **Transportation and Storage** (built): chutes, funnels, tunnels, belts, vaults and depots in Bronze, Cast Iron, Steel, Titanium and Blazesteel, each gated by its metal's plates (Bronze tier from stage 2, Blazesteel from stage 6), plus routers, Vault Interface / Sorter, Locked Vault and the Stack Counter Sensor. See `guide/systems/transport.md`.
- **Sable** (optional): sub-level physics support. See `guide/systems/sable.md`.

## Stage 9: Cryosteel and Absolute cold (past Blazesteel)

- **Cryosteel** (grade 9) is the cold mirror of Blazesteel: a Cryo Core (Rime Dust, Supercooled Frost Quartz, Liquid Helium, on a Blazesteel Sheet) and 4 Blazesteel Ingots make a Cryosteel Blend, which only the **Cryo Forge** (a Grand Multiblock at **Absolute cold**, a Cold Plate with Liquid Helium) turns into 4 Cryosteel. The **Cryo Mechanism** gates every Cryosteel machine. Nothing turns Cryosteel back into Blazesteel. See `guide/systems/cryosteel.md`.
- Everything in the earlier ladders gets a Cryosteel tier: fluid tank set and Compressed set, Grand/Hatch tier, Frame tier, Overhead Rail, Transport, Trap tier, a Bits & Bobs metal, plus the Cryo Works machines (Treater, Winder, Freeze Dryer, Shatter Mill), four Machine Upgrades, the Cryosteel decor and Frost Glass.

## Infrastructure (across stages 2 to 6)

The Infrastructure update adds working blocks to the metal tiers you already have, not a new tier. Advancement root `infrastructure/root`. Details in `guide/systems/infrastructure.md`.

- **Bronze (with the first Bronze, before or after the Thermal gate):** Bronze Casing, Pressure Gauge, Faucet, Sprinkler, Steam Vent, Bell Alarm, Bronze decor.
- **Cast Iron (Stage 2.5):** Smokestacks (draft for the Blast Furnace, Hot Blast Stove, Coke Oven, Coke Firebox, Steel Crucible and Create boilers), Fire Hydrant, Floor Drain, Cast Iron Anvil, Incinerator, Cast Iron decor.
- **Steel (Stages 4 to 5):** Flow Meter, Relief Valve, Fluid Manifold (Thermal-gated), Steel Sprinkler, Factory Siren, Warning Beacon, Floodlight, Smoke Detector, E-Stop, Blast Door, Steel Scaffolding, Weighbridge, Steel Drum, Steel Silo, Steel and painted decor.
- **Blazesteel (Stage 6):** Compressed Smokestack for the Compressed hosts.

## Quartz (across stages 1 to 8)

The Quartz update adds ten quartz types (Rose, Smoky, Frost, Citrine, Storm, Ender, Verdant, Ember, Black Onyx, Prismatic). Each type climbs the same ladder: infused, then polished, then tube, then grown (Crystal Growth Chamber), then flawless, then budding (renewable). Advancement root `quartz/root`. Details are in `guide/systems/quartz.md`.

- **Early (Stage 1 to 1.5):** infused and polished quartz, decor and lamps, the Frost and Verdant fan boosters, Tuning Crystals (Machine Upgrade CRYSTAL slot, 1 or 2 on Compressed machines), Quartz Oscillator, Heat Sight Glass, Photocell, Piezo Generator, Growth Crystal, Sound Dampener, Prism and Prism Lamp, Crystal Chimes, Quartz Sandpaper, Ender Lens.
- **Mid (Stages 2 to 5):**
  - The Crystal Growth Chamber (Precision Mechanism) grows grown crystals, with its Compressed (Steel-graded) and Parallel tiers.
  - Thermocouple (Foundry, Thermal Mechanism), Solar Concentrator (Thermal-gated), Tesla Coil (Kinetic tier), Verdant Nozzle, Ember Lining, Onyx Ward, Ender Receptacle and Amplifier.
- **End (Stages 6 to 8):**
  - Flawless crystals need Ultra heat, which only the Extreme Blaze Burner gives. Budding blocks are made from flawless crystals.
  - The type end machines: Quartz Sequencer, Quartz Refractory Lining, Compressed Cryo Chiller, Solar Tower (Heliostats and Solar Receiver), Storm Engine, Greenhouse, Ember Core, Null Field Generator.
  - Prismatic Mechanism (on the Network Mechanism), then Ender Relay and the Dispatch Core (Network tier).

## Redstone Synthesis (across stages 1.5 to 8)

Renewable redstone from red rock (Crimsite, Netherrack, Red Sand, Granite, Red Sandstone) through a 22-step line. Every intermediate can be cashed out into redstone, and each rung pays more per Red Rock Grit, up to 2.5 at the end. Advancement root `redstone/root`. Details are in `guide/systems/redstone.md`.

- **Frontier (Stage 1.5):** Jaw Crusher -> grit, wet sifting -> Cinnabar Flakes, Pottery Kiln, washing, drying, milling. Rungs L1 0.2 and L2 0.3. Byproducts: Red Silt bricks, Vermilion dye.
- **Thermal (Stage 2):** heated mixing into slurry, Centrifuge, Flotation Cell. L3 0.45, L4 0.6.
- **Foundry (Stage 2.5):** the **Cinnabar Retort** (needs 800 deg from the Blast Furnace temperature system) makes Quicksilver and Sulfur (gunpowder); the **Mercury Still** refines it. L5 0.8, L6 1.0. Red Alloy (ingot, sheet, wire) and the Mercury Tilt Switch.
- **Industry (Stage 5):** the **Amalgamator** (Signal Amalgam), superheated mixing, Distillation (Charge Distillate, Red Vapor fuel), Cryo Chiller and Autoclave seed crystals. L7 1.25, L8 1.5. Capacitor Bank, Signal Amplifier.
- **Kinetic (Stage 4 to 8):** the **Charge Infuser** (128 RPM), Storm Collector supercharging, the **Stabilizing Bath** (Refined Quicksilver + Coolant), crushing and milling. L9 1.8, L10 2.1, L11 2.5. The Charged Lattice also grows Flawless Rose Quartz without Ultra heat, and Refined Quicksilver fills iron plates into Electron Tubes.
- **Tiers (Stage 3 and up):** Compressed, Parallel and Routed versions of the five machines.

## Frontier + Workshop expansion (across stages 1 to 8)

Advancement root `frontier2/root` (any Flax or Hemp seed); full notes in `guide/systems/frontier-workshop.md`. Everything in the base tier is pre-Bronze (Andesite Mechanism, no Bronze, Cast Iron, Steel or Thermal Mechanism); the Calloy twins use the Calloy Mechanism and the Compressed twins are Bronze-graded and Thermal-gated like every Compressed machine.

- **Early fluids** (stage 1): Linseed Oil, Tannin Liquor, Hide Glue, Molten Beeswax, Molten Tallow, Lamp Oil, Pine Pitch and Retting Liquor, each with a source and a sink in existing machines.
- **Textiles** (stage 1 to 1.5): Flax and Hemp, the Retting Tank, the Spinning Wheel, cloths at the Loom, the Rope Walk, curtains, rugs, Hammock and Bunting.
- **Leatherworks and gear** (stage 1.5): Cobbler's Bench, Hardened Leather armor, Waterskin, Satchel, Quiver, Fletcher's Bench with Copper, Galvanized and Calloy arrows; Galvanized Iron and Brass tools and armor (Zinc and Brass branches of Frontier).
- **Woodworks and masonry** (stage 1.5): Wood Chipper, Planer (Veneer, Plywood), Cooper's Bench and Wooden Barrel, Stone Dresser, Thatch and Timber-Frame decor.
- **Mining** (stage 1.5): Mine Timber, Safety Lamp, Miner's Headlamp, Ore Sounder, Black Powder and Quarry Charges. None of them yields or multiplies metal.
- **Tier twins** (stage 1.5 to 8): Calloy twins of the Seed Oil Press, Mechanical Loom, Honey Extractor and Composter Drum; Compressed and Supercompressed twins of 12 Workshop and Frontier machines (Loom to Stone Dresser).
- **Ponder and advancements**: tag `frontier2` (scenes `frontier2/...`), 74 advancements in `frontier2/` including collection goals (all eight fluid buckets, full armor sets, every curtain and rug colour).

## Caveats

- The Redstone Synthesis update was checked on the game-test server only (recipes, machines and their tiers, datapack load), not by eye: models, textures, renderers, Ponder scenes and JEI layout are unchecked.

- The Cryosteel update (all five chats) was checked on the game-test server only (recipes, gates, machines, datapack load), not by eye: textures, models, renderers, the Cold Plate's Absolute look and its Ponder scenes are unchecked.

- The Quartz update was checked on the game-test server only (recipes, loot, advancements, budding growth, datapack load), not by eye: models, textures, renderers, Ponder scenes and JEI layout are unchecked.

- The Infrastructure update was only checked on the game-test server (placement, E-Stop, mixins, datapack load), not by eye: models, textures, renderers (Blast Door slide, Warning Beacon lens), particles and Ponder scenes are unchecked.

- The Hardware update (Coil Winders, Machine Upgrades, Nail Guns, repairs, storage blocks, hardware recipes, Ponder scenes) has not been checked in game.
- The Fabrication machines (models, Ponder scenes, JEI layout) have not been checked in game.
- The Foundry (Blast Furnace, Hot Blast Stove, Coke Firebox, Bessemer Converter, Sand Caster, Pyrometer: models, JEI layout, advancements) has not been checked in game.
- The Industry tier has not been checked in game. Its visuals and behaviour may still need fixes.
- The advancement names here come from the advancement tree, not from a playthrough.
- The stage order is the intended path, not a hard lock.
