---
name: fluid-expansion-5-plan
description: "Fluid Expansion V: finishes the fluid-side leftovers of Fluid and Industry and adds new water, hose, power and pressure content; 35 features in 5 chats of 7"
metadata:
  type: project
  chat_topic: FluidExpansion
---

Planned 2026-12-25 (`/plan-update`). Builds on `fluid-industry-plan.md` (chats 1-3 built) and FE I-IV. Industry V is a separate plan written at the same time.

## User decisions
- Build off the incomplete Fluid and Industry update: finish what it started and add a lot more.
- One plan each for Fluid Expansion V and Industry V.

## Split with Industry V (old feature numbers from fluid-industry-plan)
- **Claimed here:** 23-28, 32-33, 37, 39-51, 54.
- **Left to Industry V:** 19-21, 29-30, 34-36, 52-53, 55-60.
- **Already in the mod, not rebuilt:** 22 (Floor Drain, Galvanized Gutter), 31 (Sulfurized Cutting Oil, Cutting Fluid Nozzle), 38 (Reverse Osmosis Unit). 24 and 48 exist in part (Boiler House, Desalination Plant) and are extended.
- **Judgement calls:** 29-30 (hydraulic-driven, but solids processing) and 53 (rotor upgrades for turbines) went to Industry V; 24 and 33 came here. 59 (composite tank) stays with its composite chain in Industry V.

## Features and chats (sequential, each merged via /finish before the next)
Model for every chat: Sonnet, medium effort.
Marks: [T table] = written from that `tools/tables/` entry, [C] = custom Java, [old N] = leftover number.

1. DONE 2026-12-25 **Clean water:** (1) Membrane Press making Membranes [old 37, T machines]; (2) Ion Exchange Column [old 39, T machines]; (3) Crystallizer: salts and decor crystals [old 40, T machines + decor]; (4) Alum, Flocculant and Flocculator [T items, fluids, machines]; (5) inline Chlorinator and UV Steriliser [T pipe_devices]; (6) water dials and tank alarms [T instruments, sensors]; (7) Drinking Fountain and Water Cooler with water buffs [C].
2. DONE 2026-12-25 **Lines and storage:** (8) Braided and Reinforced Hose tiers, longer and faster than the Hose Reel [old 25 and 27, T links]; (9) Quick Coupling between two moving builds [old 26, T links]; (10) Hose Crimper [old 27, T machines]; (11) Dosing Valve / exact-ratio dosing [old 42, T pipe_devices]; (12) Water Main long-reach conduit [T networks]; (13) overflow, void and low-level tank plates [T attachments]; (14) Cistern, Brine Tank and Gas Holder [T towers].
3. DONE 2026-12-25 **Water power:** (15) Salinity Power Unit, fresh water + brine [old 43, C]; (16) Current Turbine, underwater [old 44, C or T generators]; (17) Tesla Turbine [old 45, T generators]; (18) Desalination Plant extension [old 48, T multiblocks / existing generator]; (19) Pumped Storage reservoir, stores spare rotation as raised water, always at a loss [C]; (20) Chain Pump, a tall-lift pump without pipes [C]; (21) pressure hull, porthole and drainpipe decor [old 23 and 47, decor table].
4. DONE 2026-12-25 **Pressure and hydraulics:** (22) Intensifier Pump [old 49, C]; (23) Abrasive Slurry [old 51, T fluids]; (24) Waterjet Cutter [old 50, T machines]; (25) Water Monitor cannon [old 54, T area_devices]; (26) Hydraulic Jack, raises one block [old 28, C, stretch]; (27) Quench Polymer and Parts Washer [old 32 and 33, T fluids, machines]; (28) Pressure Washer and backpack tank [T gear].
5. DONE 2026-12-26 **Living water and finale:** (29) Fish Hatchery and raceways [C or T farm]; (30) Supercritical CO2 Extractor [old 41, T machines]; (31) diving helmet, flippers and air hose [old 46, T gear + C for the hose]; (32) Item Flume, a water channel that carries items [C, stretch]; (33) District Heating from thermal oil or steam [old 24, C on the Boiler House]; (34) Snow Gun and Ice Maker [C, T machines]; (35) Municipal Waterworks Grand Multiblock [T multiblocks].

## Extras to fold in per chat
- Compressed (and Supercompressed where the table gives it) twins; advancements [T advancements]; JEI info; Ponder for anything not obvious [T scenes]; guide `guide/systems/fluid-expansion-5.md` + README line in chat 1.
- Gates: Thermal Mechanism on Bronze / Cast Iron machines, Chemical Mechanism on chemistry, `gated/` metal tags.
- No metal out of water: salts, ion exchange and crystals give no metal, ore or dust. No fluid loops (`gen_fluid_recipes.py` `LOOPS_OK` only for lossy recycles).
- Power balance: brine and seawater are free, so the Salinity Power Unit and Pumped Storage must never net more SU than making their input costs.
- Positions of players and entities (hoses, jack, monitor, flume, diving) through `SableCompat`; no per-tick area scans.
- VERIFY before building: `reg_find.py` on every new id; whether the generators table's `water` source can require submersion (16); the Settling Tank and Sewage line outputs (4, 5); how the Heat Jacket and Boiler House can feed (33).
- Runs beside Industry V and other plans: shared `en_us.json`, `gates.json`, tag files and table files; merge `main` right before `/finish`.

## Why
The leftover chats were mostly water separation, water power, flexible lines and pressure work. Several of them have since been built by other updates, so the plan drops those and spends the room on new water content, using the new table templates for about two thirds of the features.
