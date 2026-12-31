---
name: fluid-industry-plan
description: "Fluid and Industry plan, 2026-12-22: 60 features, 10 chats of 6 + polish/audit chat 11; one line per metal (Bronze, Cast Iron, Steel, Titanium, Carbon Steel); chats 1-3 done (v1.0.262), next chat 4 Sonnet low"
metadata:
  node_type: memory
  type: project
  chat_topic: FluidIndustry
  originSessionId: 7a3759ce-2ea1-4258-a4f1-511683a0b948
  modified: 2026-12-22T15:03:39.907Z
---

Planned 2026-12-21/22 (`/plan-update another fluid expansion and industry expansion over bronze, cast iron, steel, titanium, carbon steel`). Approved as presented ("save it").

## User decisions
- One line per metal: each metal has its own theme (2 chats each), later metals use earlier outputs. The fluid tiers (tank, engine, pipe, pump, valve) already exist for all five.
- Content: fluid handling gear, power from fluids, metalworking industry, chemicals and materials. Gases belong to [[gas-expansion-plan]]; crude, heavy crude, tar, rubber and plastics to [[oil-expansion-plan]].
- 60 features, 10 build chats + 1 polish/audit.

## Features and chats (sequential, each merged via /finish before the next)
1. DONE (v1.0.250) **Bronze plumbing (Sonnet medium, new pipe blocks):** (1) River Intake with Silt Water; (2) Strainer filtering it into water, sand, clay / River Silt; (3) Flow Regulator (dial + redstone); (4) Hand Transfer Pump; (5) Safety Shower (washes off fire and effects); (6) Drip Feeder (doses a machine at a set rate).
   - DONE 2026-12-22, merged as v1.0.250. Twins stop at Compressed (listed in `check_supercompressed.py`); `silt_water` is in `check_progression.py` natural fluids. Merge conflicts in `en_us.json` / `mineable/pickaxe.json` need the user to run `git checkout --theirs` (deny rule), then rerun the generators and `gen_ponder_lang.py`.
2. DONE 2026-12-22, v1.0.256 **Bronze foundry and water (Sonnet low):** (7) Lost-Wax Bench; (8) Bell Casting Pit + tuned alarm bells; (9) Centrifugal Caster (rings, sleeves); (10) Tide Mill (power); (11) Bucket Dredge; (12) Fountain Works multiblock. Deviations: (12) is Cast Iron tier (no Bronze Grand tier); Compressed foundry machines and dredge have no Supercompressed twin; no Ponder.
3. DONE 2026-12-22, v1.0.262 **Cast Iron heat loops (Sonnet medium, new heat system):** (13) Thermal Oil; (14) Thermal Oil Heater; (15) Heat Jacket (heats the machine above from piped hot oil); (16) Expansion Tank; (17) Heat Meter + display source; (18) Slag Wool pipe and tank lagging.
4. **Cast Iron foundry floor (Sonnet low):** (19) carried Ladle; (20) Core Oven; (21) Shot Blaster; (22) Floor Drain + gutters collecting into a tank; (23) stove and drainpipe decor; (24) District Boiler Plant multiblock.
5. **Steel flexible lines (Sonnet medium, linking + Sable):** (25) Flexible Hose between two points; (26) Quick Coupling for moving builds; (27) Hose Crimper + reinforced hose; (28) Hydraulic Jack (raises one block); (29) Log Splitter; (30) Scrap Baler.
6. **Steel metalworking chemistry (Sonnet low):** (31) Cutting Oil; (32) Quench Polymer; (33) Parts Washer; (34) Phosphating Bath + dark steel finishes; (35) Plate Bending Rolls; (36) Boiler Shop multiblock.
7. **Titanium separation (Sonnet low):** (37) Membrane Press; (38) Reverse Osmosis Unit; (39) Ion Exchange Column; (40) Crystallizer (salts, decor crystals); (41) Supercritical CO2 Extractor; (42) Dosing Pump (exact ratios).
8. **Titanium water power (Sonnet medium, power balance):** (43) Salinity Power Unit (fresh water + brine -> rotation); (44) underwater Current Turbine; (45) Tesla Turbine; (46) diving air hose; (47) pressure hull + porthole decor; (48) Desalination Plant multiblock.
9. **Carbon Steel high pressure (Sonnet medium):** (49) Intensifier Pump; (50) Waterjet Cutter; (51) abrasive slurry; (52) Balancing Machine (balanced rotors); (53) rotor upgrades for existing turbines; (54) water cannon (pushes mobs, douses fire).
10. **Carbon Steel composites (Sonnet low):** (55) precursor fibre from Acrylic Monomer; (56) Carbonising Oven; (57) carbon fibre; (58) Filament Winder; (59) composite tank + parts; (60) Composite Works multiblock.
11. **Polish + audit (Sonnet low; optional Opus high final review):** Ponder, JEI, advancements, guide, balance check.

## Extras to fold in per chat
- Compressed twins of main machines; Parallel / Routed where a machine processes items; JEI info + advancements; Ponder for anything not obvious.
- Gates: Thermal Mechanism on Bronze / Cast Iron machines, Chemical Mechanism on chemistry, Fire Mechanism on flame heaters; gated/ metal tags; never more metal out than in; no fluid loops.
- VERIFY before building (only block/item names were compared, not behaviour): **River Silt already exists** (reuse the item, no new silt; [[sifting-industry-plan]] plans its uses (23) and a Settling Tank for wash water (24): check what is built first); Hose Reel (25); Hydro Turbine (44) and `hydraulic_ram`; sand caster / reclaimer / casting pit (7, 19, 20); existing water-cannon-like blocks (`foam_cannon`, sprayers) (54); fiberglass (57-59); `dye`/liquid sprayers and `cutting_fluid_nozzle` (31); industry3 multiblock framework for (12, 24, 36, 48, 60); `condensate`, `tank_level_gauge`, `heat_pipe` near (13-17).
- Extend, never rebuild. New guide `guide/systems/fluid-industry.md` (+ README) in chat 1.
- Entity / distance checks through `SableCompat` (hose links especially); no per-tick area scans.
- Parallel with [[steel-variants-plan]], [[dessert-expansion-plan]], [[gas-expansion-plan]], [[fast-travel-plan]], [[sifting-industry-plan]]: share `en_us.json`, `gates.json`, big tag files, `mod_version`; merge `main` right before `/finish`.
- Auto-mode settings deny Read on `en_us.json`, `mineable/pickaxe.json`, `fabrication/yields.json`; `lang_find.py` was blocked in planning. Ask the user if a chat is blocked there; no workaround.

## Why
The five metals have their fluid tiers and Industry I-IV machines, but plumbing gear, moving heat, flexible lines, water-based separation and power, and composites are thin.
