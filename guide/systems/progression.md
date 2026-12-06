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

The **Fan Extension** is also early. Its types are Sweetening, Growing, Sanding and Melting, under `fan/root`.

**Ore refining** starts here as well. Metals run Ore → Dust → Flotation Concentrate → Slurry → Ingot. Bronze is iron plus copper in a heated Mechanical Mixer; there is no tin. The **Flotation Cell** has its own advancement (`refinery/flotation_cell`).

## Stage 2: Thermal gate (first real milestone)

The **Thermal Mechanism** is made by sequenced assembly from a Precision Mechanism, using Forged Bronze Sheets (lava and water). It unlocks:

- The Lava Heater, the Burner Controller, the Boiler Monitor and the Thermal Fan Extension.
- The Bronze tier of tanks, pumps and steam engines.
- Steel, and later the Blazesteel gate.

Many later recipes need it: the Centrifuge, every Compressed Steam Engine, the Extreme Blaze Burner and the Steel Canister each contain one. The rule is in `guide/systems/thermal.md`.

## Stage 3: Logistics and Parallel

- **Logistics Mechanism**, made by sequenced assembly from a Precision Mechanism. It opens the Logistics Node and Logistics Filter, the Compressed Packager and Compressed Frogport, and the Advanced Factory Gauge.
- **Parallel Mechanism**, made on a Logistics Mechanism. It opens the Parallel Press, Mixer and Deployer, which each work three lanes. Routed machines come after it, then Compressed Parallel.
- Advanced logistics: Advanced Display Link, Advanced Redstone Link, Advanced Mechanical Arm and Advanced Redstone Requester, plus the Portable Stock Ticker.

## Stage 4: Kinetic tier (power grid)

The **Kinetic Mechanism** is built on a Parallel Mechanism. It needs Steel Sheet and **Gear Oil**, a heated slurry made from seeds, coal and water. The line covers:

- Steel Drill, Piston, Saw, Harvester and Plough. The Treadwheel and Steel Sail come from the Combustion Engine.
- Accumulator, Backup Power, Clockwork Spring, Ratio Gearbox and Overload Breaker.
- The Monitor, then Goggles, then the Power Grid.
- Wireless links, the Steel Bearing and Gantry, the Lubricator and the Friction Heater.

## Stage 5: Industry (Steel and mid-game machines)

Steel is made in a superheated mixer. The Industry update adds:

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
- Only Bulk Fluxing may consume Blazesteel Blend or Blazesteel Crystal. The rule is in `guide/systems/fluids-and-metals.md`.

## Stage 7: Ore endgame (10x cap)

- The **Centrifuge**, the **Autoclave** and the **Ultra Autoclave**, with the Flotation Cell from Stage 1.
- The ore yield is capped at 10x per crushed ore. The cap is hard and final.
- Gems have their own line, up to Flawless Gems. Nothing turns a crystal or gem back into a lower step, and no metal is renewable. The rules are in `guide/systems/ore-refining.md`.

## Stage 8: Compressed tiers and late extras

- **Compressed machines** are graded by sheet block: Bronze, Steel and Blazesteel. Each is built from its base machine, three sheet blocks, a Thermal Mechanism and two gears. The Compressed Parallel factory gauge needs four Blazesteel Sheet Blocks. See `guide/systems/compressed.md` and `guide/systems/parallel.md`.
- **Network tier** adds the Smart Logistics Node, which has a route cost and smart filtering. The Dispatch Core is a later phase. See `guide/systems/network.md`.
- **TaCZ automation** (needs TaCZ): the Mechanical Gunsmith, an ammo line (Mechanical Saw, then Sequenced Assembly into cartridge packs), and Deployers that load and fire guns. See `guide/systems/tacz.md`.
- **Fabrication** (planned, stage 0 foundation built): one boilerplate-part machine per metal tier (Stamping Press early, Extruder with Bronze and Heated, Gear Hobber with Steel, Die Caster with Blazesteel and Ultra heat), each at a better yield than crafting and capped at 2.5x. See `guide/systems/fabrication.md`.
- **Sable** (optional): sub-level physics support. See `guide/systems/sable.md`.

## Caveats

- The Industry tier has not been checked in game. Its visuals and behaviour may still need fixes.
- The advancement names here come from the advancement tree, not from a playthrough.
- The stage order is the intended path, not a hard lock.
