---
name: industry-v-plan
description: "Industry V plan, 2026-12-25: 32 features, 4 chats of 8, all Sonnet medium; scrapyard and sheet shop, boiler shop and steelwork, balancing and precision, carbon composites"
metadata:
  node_type: memory
  type: project
  chat_topic: IndustryFive
---

Planned and approved 2026-12-25. Finishes the industry-side leftovers of `fluid-industry-plan.md` (chats 1-3 built) and adds new content.

## User decisions
- 32 features in 4 chats ("Save it: 4 chats, 32 features"). Sonnet medium for every chat.
- Split with Fluid Expansion V (planned in parallel): it takes leftovers 22-28, 31-33, 37-51 and 54 of the old plan (drains, boiler plant, hoses, hydraulics, cutting and quench fluids, Parts Washer, water treatment, water power, water cannon). Industry V takes 29, 30, 34-36, 52, 53, 55-60.
- Old leftovers 19 (Ladle), 20 (Core Oven) and 21 (Shot Blaster) already exist in the repo: not rebuilt.

## Features and chats (sequential, each merged via /finish before the next)
"(old N)" is the number in `fluid-industry-plan.md`; the rest is new.

1. DONE 2026-12-25 **Scrapyard and sheet shop (Sonnet medium):** (1) Log Splitter (old 29); (2) Scrap Baler (old 30); (3) Alligator Shear; (4) Plate Bending Rolls (old 35); (5) Press Brake; (6) Phosphating Bath + dark steel finishes (old 34); (7) sheet metal decor (ducts, vents, lockers); (8) offcut and parts bins.
2. DONE 2026-12-25 **Boiler shop and steelwork (Sonnet medium, line shaft is custom):** (9) Riveting Press; (10) Rivet Gun; (11) boiler shells and dished ends; (12) Boiler Shop multiblock (old 36); (13) riveted columns and beam decor; (14) welder and rigger armour; (15) Line Shaft with drop pulleys; (16) work lights and warning beacons.
3. DONE 2026-12-25 **Balancing and precision (Sonnet medium, custom turbine hook):** (17) Balancing Machine (old 52); (18) Steel, Titanium and Carbon Steel rotors; (19) rotor upgrades for existing turbines (old 53); (20) rotor wear + Vibration Monitor; (21) Wheel Press + grinding wheels; (22) Surface Grinder; (23) Calibration Bench; (24) balanced machine upgrades.
4. DONE 2026-12-26 **Carbon composites (Sonnet medium):** (25) precursor fibre from Acrylic Monomer (old 55); (26) Carbonising Oven (old 56); (27) carbon fibre (old 57); (28) Filament Winder (old 58); (29) composite tank + parts (old 59); (30) Composite Works multiblock (old 60); (31) prepreg + Curing Oven; (32) carbon composite armour and glider.

## Extras to fold in per chat
- Compressed and Supercompressed machines, JEI info, advancements, Ponder for anything not obvious.
- Chat 1 also adds the missing Ponder scenes of the old plan's Lost-Wax Bench, Bell Casting Pit and Centrifugal Caster.
- Chat 4 ends with an audit of the update (performance, balance, Sable run, guide).
- Templates cover most: `machines_table.py`, `multiblocks_table.py`, `items_table.py`, `storage_table.py`, `gear_table.py`, `armor_sets_table.py`, `upgrades_table.py`, `tools/decor/gen_decor.py`. More templates were being added when this was planned: check CLAUDE.md first. Custom Java: line shaft, rotors fitted to turbines, rotor wear.
- VERIFY before building: existing `steel_i_beam`, `steel_girder`, `grinding_wheel`, riveted items, the autoclaves (extend, never rebuild); how the turbine block entities (GasTurbine, SteamTurbine, CompoundTurbine, HydroTurbine, BinaryTurbine, BoilOffTurbine) can take a rotor (our code, no mixin expected).
- Gates and rules (`guide/rules.md`): Thermal gate on Cast Iron and higher machines; gated metal tags; no metal gain or loop from scrap, offcuts or bales (nothing goes back into dust).
- New guide `guide/systems/industry5.md` (+ README) in chat 1. Entity and distance checks through `SableCompat`; no per-tick area scans.
- Parallel with Fluid Expansion V and Culinary III: share `en_us.json`, `gates.json`, big tag files; sync with `main` before finishing.
- At the end of the update, report what templates covered and the top 3 places that needed a lot of custom work.

## Why
The old update left the industry side thin after Bronze: sheet working, scrap, boiler making, balancing and composites were never built.
