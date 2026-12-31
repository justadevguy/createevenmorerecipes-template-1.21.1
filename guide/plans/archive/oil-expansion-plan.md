---
name: oil-expansion-plan
description: "Oil Expansion plan, 2026-12-22: 60 features, 10 chats of 6 + polish/audit chat 11; production lines from drilling to rubber, plastics, fuel and refinery control; chats 4-6 moved here from Gas Expansion; all 11 chats built"
metadata:
  node_type: memory
  type: project
  chat_topic: OilExpansion
---

Planned 2026-12-22 (`/plan-update Expansion on oil industry`). Approved as presented ("Save the plan").

## User decisions (2026-12-22)
- Themes: drilling and wells, refinery scale and control, fuel logistics and power, petrochemical products; above all **lots of production lines** ("this feeds into that, that feeds into there"). A feature that neither takes from nor feeds another step is wrong for this plan.
- Size: 60 features, 10 chats of 6, then a polish + audit chat.
- Drilling is an **upgrade path**: a Pumpjack on a Wellhead keeps working unchanged on any chunk with oil. Drilled wells give more (rate, deep reservoirs, longer life).
- The three unbuilt oil chats of [[gas-expansion-plan]] (its chats 6-8, features 31-48, and its feature 52) **moved here** as chats 4-6.

## The lines
- **Well:** Derrick + mud -> Live Crude -> Three-Phase Separator -> Crude Oil (Desalter, Column), Petroleum Gas, Produced Water -> treater -> Injection Well -> the same reservoir. Drill cuttings -> Shale Shaker -> mud back + gravel and sand.
- **Heavy:** Bitumen -> Propane Deasphalter -> deasphalted oil -> Hydrocracker -> Jet Fuel / Diesel; Asphaltene -> Bitumen Oxidiser, Asphalt Batch Plant.
- **Tar:** Tar -> Tar Still -> light oil, naphthalene (-> Plasticizer -> PVC and foam), creosote (-> Pressure Treating Cylinder), pitch.
- **Lube:** Lube Cut -> Dewaxing Unit -> Motor Oil -> engines / Turbocharger -> Spent Oil -> existing Spent Oil distilling; slack wax -> petroleum jelly, crayons, waxed paper.
- **Rubber:** Butadiene + Styrene -> latex -> Crumb Rubber -> Banbury Mixer (+ Carbon Black, sulfur, oil) -> Calender (+ Synthetic Fabric) -> Tyre Press -> tyres -> Tyre Shredder -> crumb, Carbon Black, Fuel Oil, always at a loss.
- **Sulfur:** Hydrocracker / Hydrotreater / Amine Treater -> Hydrogen Sulfide -> Sulfur Recovery Unit -> Molten Sulfur -> Vulcanizer, Banbury, Contact Sulfuric Line.

## Features and chats (sequential, each merged via /finish before the next)
1. **Drilling (Sonnet medium, new framework) - DONE 2026-12-22, v1.0.275:** (1) Core Sampler (one chunk's oil, depth, pressure); (2) deep reservoirs under some chunks; (3) Derrick + Rotary Table; (4) drill bits in tiers, better bits reach deeper, they wear; (5) drill pipe used up by depth + mud circulation; (6) Shale Shaker (spent mud -> mud + cuttings -> gravel, sand).
2. **Well control (Sonnet medium, pressure rules) - DONE 2026-12-22** (casing by the Rotary Table; choke on the Wellhead in the Pumpjack's place; deep oil now needs casing + Perforating Gun; gusher state in `DeepReservoir`, see the guide): (7) Well Casing + cement job (existing Cement Slurry); (8) free-flowing wellhead with a choke, needs a Pumpjack once pressure falls; (9) Blowout Preventer + gushers without one; (10) Capping Stack; (11) Well Logger + display source; (12) Perforating Gun (opens the deep reservoir).
3. **Well stream and recovery (Sonnet medium, deposit balance) - DONE 2026-12-22**, as built in `guide/systems/oil-expansion.md`: (13) Live Crude from drilled wells; (14) Three-Phase Separator; (15) Produced Water Treater (skims oil, gives injection water or Brine); (16) Injection Well (water or CO2, revives a drained deposit once); (17) steam flood for heavy deposits; (18) Gas Lift Valve (Petroleum Gas back in, faster flow).
4. **Heavy crude (Sonnet medium, pressure recipes; moved) - DONE 2026-12-22:** (19) Hydrocracker (High pressure + hydrogen); (20) Visbreaker; (21) Propane Deasphalter; (22) Asphaltene + uses; (23) Bitumen Oxidiser + blown bitumen; (24) bitumen upgrading to Synthetic Crude.
5. **Tar (Sonnet low; moved) - DONE 2026-12-22, v1.0.299:** (25) Tar Still; (26) naphthalene: mothballs, Plasticizer route; (27) oakum caulking that seals leaking pipes; (28) waterproof tar coating; (29) tar pit trap; (30) Pressure Treating Cylinder (creosotes logs, beams, planks in bulk).
6. **Lube, wax and road (Sonnet low; moved) - DONE 2026-12-22, v1.0.305:** (31) Dewaxing Unit; (32) petroleum jelly + uses; (33) waxed paper + crayons; (34) Bunker Fuel; (35) Asphalt Batch Plant (Asphalt Binder + graded aggregate -> Asphalt for the existing Asphalt Paver); (36) oil-based detergent and solvents. As built: Motor Oil is a lubricant grade only (Turbocharger / engine use left to chat 9); solvents are new recipes for the existing Degreaser and Thinner.
7. **Rubber (Sonnet low) - DONE 2026-12-23, v1.0.309:** (37) latex coagulation -> Crumb Rubber; (38) Banbury Mixer -> rubber compound; (39) Calender -> rubberised fabric, tyre cord; (40) Tyre Press, 3 sizes; (41) tyre goods: contraption wheels, dock bumpers, waders; (42) Tyre Shredder.
8. **Plastics (Sonnet low) - DONE 2026-12-23, v1.0.312:** (43) Blow Moulder (bottles, drums, cans); (44) Film Blower; (45) film goods: greenhouse sheeting, wrapped bales; (46) Thermoformer (Acrylic Sheet -> domes, curved windows, trays); (47) foam boards (Polystyrene Pellets + Butane / Isobutane); (48) Plastics Recycler (regrind, at a loss).
9. **Fuel and power (Sonnet medium, long-distance links) - DONE 2026-12-25:** (49) Drum Filling Line for the Steel Drum and Jerrycan; (50) buried trunk pipeline between two stations; (51) Filling Station with item prices (extends the Fuel Pump); (52) Heavy Marine Diesel on Bunker Fuel; (53) Turbocharger for the Combustion Engine; (54) Motor Oil, gives Spent Oil back.
10. **Refinery scale and control (Opus high, touches ChemCore, Column, frame and Grand controllers) - DONE 2026-12-25:** (55) Petroleum Complex grand multiblock, several cuts at once; (56) Catalyst Regenerator; (57) Sulfur Recovery Unit; (58) Floating-Roof Tank (roof shows the level); (59) Control Room showing which step of a line is starved or blocked; (60) Crude Assay Lab, matched crude blends yield more.
11. **Polish + audit (Sonnet low; optional Opus high final review) - DONE 2026-12-25:** Ponder, JEI pages, advancements, performance, Sable run, balance, guide.

## Extras to fold in per chat
- Compressed twins of the main machines; Parallel / Routed Hydrocracker (chat 4) and Tar Still (chat 5), taken over from Gas Expansion feature 52; JEI info page and advancement per system; a comparator or Display Source where a level matters; Ponder for anything not obvious.
- **Feed the dead ends.** Recipe JSON uses counted 2026-12-22 (uses in Java, such as engine fuel, not counted): 0 Acrylic Sheet; 1 each Alkylate, Lube Cut, Asphalt Binder, Butadiene, Styrene, Hydrogen Sulfide, Helium, Hexane, Plasticizer, Polystyrene Pellets, Synthetic Fabric, Desalted Crude, Synthetic Crude.
- Gates: Thermal Mechanism on Bronze / Cast Iron machines, Chemical Mechanism on Steel chemistry, Combustion Mechanism on engines (52, 53), Fire Mechanism on flame items; bits of a gated metal through `gated/` tags; Titanium and Carbon Steel bits for the deepest oil.
- No metal output anywhere: cuttings give gravel and sand only (sifting gravels are off limits, only sifting may use them). Petroleum Coke stays out of `c:coal_coke`. Dry Hydrogen stays Reactor-only: no new unit outputs it.
- No fluid loops (`gen_fluid_recipes.py` rejects them): check Live Crude, Produced Water and Synthetic Crude especially. Injection restores a limited share of a deposit, once per chunk (store it like `FrackedChunks`), never more than was pumped.
- Every new recipe needs an input its machine does not take yet (`check_recipe_conflicts.py`).
- Name rule: "refinery" is Ore Refining, never use it in an id or a name; use "petroleum" or "oil". "Casing" alone means Create casings: use `well_casing`.
- Block position vs entity or distance checks through `SableCompat` (derrick, trunk pipeline, Control Room links); no per-tick area scans, reuse the claims and 10-tick cycles of the wells.
- New guide `guide/systems/oil-expansion.md` (+ README line) in chat 1. New generators import `tools/genlib.py`.
- Parallel with [[gas-expansion-plan]], [[fluid-industry-plan]], [[steel-variants-plan]], [[sifting-industry-plan]], [[fast-travel-plan]]: share `en_us.json`, `gates.json`, `ExpansionFluids`, big tag files and `mod_version`; sync `main` right before `/finish`, never finish two chats at once.

## Checked while planning (read in the code)
- `WellheadBlockEntity` has overridable `depositChunk()`, `rateMultiplier()` and `canPump()`; the Pumpjack tests `instanceof WellheadBlock`, so a subclass works without a mixin (the Offshore Wellhead does it).
- `OilDeposits.roll` is seeded and must keep its draw order: give deep reservoirs their own roll (another salt) and their own chunk attachment, so existing deposits do not change.
- Fracking (Fracking Fluid, Proppant) and Drilling Mud (x1.5) already exist on the Wellhead: chats 1-3 stack on them, set one cap on the combined rate.
- `GrandMultiblockRecipe` and `FrameRecipe` allow 2 fluid outputs (Grand 2 fluid inputs, frame 1); the Distillation Column allows 1-8. Feature 55 needs a controller with more output tanks, riskiest feature of the plan. A Fractionation Column grand multiblock exists with one recipe (`fractionate_crude`): decide whether 55 extends it.
- Already built, so three moved features changed: Asphalt Paver (35), Tarred Rope and Canvas Tarp (27), Treated Planks (30).

## VERIFY before building
- (6, 15) Settling Tank and Centrifuge recipes near mud and brine; (3) `pneumatic_drill_rig`, `deep_core_rig`, `derrick_steel_frame` (decor); (9) reuse the Offshore blowout, Oil Slick and `VapourField`, no block damage by default.
- (27) the leak and corrosion code in `fluids/mechanics/` (the Welding Torch already clears corrosion); (29) `napalm_pit` and the traps package.
- (33) Wax Press, candles; (36) Soap, Degreaser and the `soap_works` frame; (37) `synthetic_rubber_blend` made from Acetylene; (42) Pyrolysis Retort.
- (43, 46) Injection Molder, Micro Moulder and Extruder; (47) Foam Sprayer and Foam Insulation; (45) `vacuum_sealing` and the Greenhouse.
- (49) Bottler, Container Packager, Tank Port; (50) Pumping Station and Hose Reel, what happens when one end is unloaded; (52-54) the five Pyro engines, `CombustionFluidFuel`, Fuel Stabilizer, Throttle Valve, Lubricator grades.
- (56) which machines wear a Zeolite Catalyst and which only hold it; (57) `reacting/claus_sulfur`; (58) Horton Sphere and tank multiblocks; (59) Control Console, Andon Tower, Status Lamp, Dispatch Core.

Stretch goals, drop first if a chat runs long: (50), (51), (59).

## Why
Oil Works, Fluid Expansion and Gas Expansion filled the process units, but a well is only a Wellhead plus a Pumpjack, many oil products have a single use, and nothing shows or balances a whole line.
