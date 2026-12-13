# Guide index

How to use the guides without reading them whole: find a topic with `python3 tools/guide_find.py <regex>` (prints file, line range and section), read a guide's head with `python3 tools/guide_section.py <name>` (title, TL;DR, Contents or part list) and one section with `python3 tools/guide_section.py <name> "<title>"`. A big guide may be split into a hub `<name>.md` plus a folder `<name>/` of parts; the hub stays the entry point. Cross-system rules in full: `guide/rules.md`. Generated files: `guide/generated-files.md`. Adding blocks: `guide/adding_blocks.md`. Tests: `guide/testing.md`.

Guide per system (`guide/systems/<file>`; packages under `com/more_recipes/even_more_recipes/`; each guide lists its mixins):

- `fan.md`: Fan Extension, Nozzles, Bulk Sweetening/Growing/Sanding/Melting/Fluxing (`fan_extension/`, `nozzle/`, `sweetening/`, `growing/`, `sanding/`, `bulk_processing/`)
- `fluids-and-metals.md`: fluid tiers, Bronze/Steel, Blazesteel, Canisters, Extreme Blaze Burner, Smart Pump (`tiered_fluids/`, `blazesteel/`, `canister/`, `extreme_burner/`, `smart_pump/`)
- `compressed.md`: Compressed Spout/Drain/kinetics, Ultra Glue (`compressed_spout/`, `compressed_drain/`, `compressed_kinetics/`)
- `ore-refining.md`: Centrifuge, Flotation, Autoclave, yields (`ore_processing/`, `centrifuge/`, `flotation/`, `autoclave/`)
- `parallel.md`: Parallel / Routed / Compressed Parallel (`parallel/`)
- `logistics.md` (`compressed_packager/`, `compressed_frogport/`, `logistics_node/`, `advanced_gauge/`, `advanced_logistics/`); `network.md` (`network/`); `kinetic.md` incl. Ponder (`kinetic/`); `tacz.md` (`tacz/`); `thermal.md` (`thermal/`)
- `workshop.md` + Bulk Drying (`workshop/`, `drying/`); `industry.md` + Distillation, Bulk Freezing (`industry/`, `freezing/`)
- `fabrication.md` (`fabrication/`); `hardware.md` (`hardware/`); `foundry.md`, Cast Iron (`foundry/`); `frontier.md`, pre-Bronze (`frontier/`)
- `infrastructure.md` (`infrastructure/`); `lubrication.md` (`lubrication/`); `maintenance.md`, Maintenance machine buffs (`maintenance/`); `millworks.md` (`millworks/`); `quartz.md` (`quartz/`); `redstone.md`, Redstone Synthesis (`redstone/`); `sable.md` (`compat/sable/`)
- `nature.md`: Nature: farming area machines (Crop Harvester / Planter, Tree Planter, Cane Cutter, Fertilizer Spreader, Irrigation Pump), animal machines and Apiary, Mushroom Cellar, Kelp Tank, Sawmill and plant materials, fertilizers, Loam, Crop Genetics, the Fertile buff channel (`nature/`)
- `ironworks.md`: Iron Works: Cast Iron expansion (Cupola, Ladle, Rolling Mill, Trip Hammer, Radiator, Ductile Iron, Gunmetal; `ironworks/`)
- `steelworks.md`: Steel Works: Steel expansion (Pressure Vessel, Heat Treatment, Fuel Cell, Hydraulics, Stainless Steel; `steelworks/`)
- `fluid-expansion.md`: Fluid Expansion: crude oil, ~60 fluids, corrosion / viscosity / gases, Oxy-Hydrogen Ultra heat, Bronze / Cast Iron / Steel fluid machines, PVC tier, decor (`fluids/`, `compat/jei/fluids/`)
- `progression.md`: Progression: the intended path from the first Workshop machines to the end game and what gates each tier (`advancement/`)
- `revolution.md`: Industrial Revolution: Bronze-to-Steel continuous processing, mechanisms, Drafting Table, steam / heat recovery, factory control (`revolution/`, `compat/jei/RevolutionJEI`)
- `traps.md`: Traps & Fortifications: defense, area-denial and mob-farm traps across seven metal tiers (`traps/`, `compat/jei/TrapsInfo`)
- `oilworks.md`: Oil Works: FCC, Coker, Desalter, Amine Treater, Blending Tank, Vacuum Segment, gas wells, Tar Sands, Offshore, Pig, Jerrycan / Fuel Pump, Flash Fire, materials (`oilworks/`, `compat/jei/oilworks/`)
- `transport.md`: Transportation and Storage: Bronze to Blazesteel chutes, filtered chutes, funnels, tunnels, belts, vaults and depots, plus routers, Vault Interface / Sorter, Locked Vault, Stack Counter Sensor (`transport/`)
- `industry3.md`: Industry III: expandable framework multiblocks (Coke Battery, Cracking Tower, Halls, Lines; Steel/Compressed segments, caps, Relief Hatch, Control Console; `industry3/frame/`)
- `industry2.md`: Industry II: Heavy Industry: column levels, Compressed Heat Exchanger / Flare Stack, Cast Iron set, world and decor (`industry2/`)
- `fluid-expansion-2.md`: Fluid Expansion II (v1.0.45): ~140 fluids, Brewery, Polymers, Paints, Construction, Agrochemistry and Sewage, Biorefinery, Solvents, Propellants, Noble Gases, Nether/End Alchemy, Pharmacy, Mining Fluids, Hydraulics (`fluids2/`, `compat/jei/fluids2/`)
