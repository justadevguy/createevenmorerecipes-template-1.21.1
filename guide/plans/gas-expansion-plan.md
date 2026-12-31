---
name: gas-expansion-plan
description: "Gas Expansion plan, 2026-12-21: 60 features, 10 chats of 6 + polish/audit chat 11; pressure levels, light gases, acetylene, gas gear/hazards; chats 1-3 DONE (v1.0.257); oil chats 6-8 moved to oil-expansion-plan 2026-12-22 (left: chats 4, 5, 9, 10, 11); next chat 4 Sonnet medium"
metadata:
  node_type: memory
  type: project
  chat_topic: GasExpansion
  originSessionId: a9f59910-942f-47b8-aa12-cdc67386d350
  modified: 2026-12-22T06:16:36.052Z
---

Planned 2026-12-21 (`/plan-update Gas Expansion (distilling, more recipes, more machines, fluid expansion but focused on gas)`). Approved as presented ("save it").

## User decisions (2026-12-21)
- Themes: gas refining, welding and cutting, gas gear and hazards, plus a lot of oil (crude, heavy crude, tar: more uses for all). No lifting gas / balloons.
- New mechanic: pressure levels (like the heat and cold levels). No leaking gas clouds.
- Size: 60 features, 10 chats of 6, then a polish + audit chat (11 chats).
- 2026-12-22: the oil part (chats 6-8, features 31-48, and feature 52) moved to [[oil-expansion-plan]]. The chat numbers here stay the same.

## Features and chats (sequential, each merged via /finish before the next)
1. **Pressure and light gases (Sonnet medium, new framework):** (1) pressure levels NONE / PRESSURISED / HIGH / EXTREME as an optional recipe field on our own machines (ChemRecipe, distilling), goggles + JEI; (2) Bronze Pressure Booster; (3) Steel and Titanium boosters; (4) Methane, Ethane, Propane, Butane; (5) natural gas and petroleum gas splitting in the Distillation Column; (6) Gas Dehydrator. **DONE 2026-12-22, merged as v1.0.239** (guide `gas-expansion.md`). Added a 5th fluid, Dry Natural Gas. The new gases are not yet engine/burner fuels (chat 2, feature 9). `tags/fluid/lamp_gases.json` is owned by `tools/millworks/gen_gas.py`: add gases there.
2. **Light gas chemistry (Sonnet low):** (7) ethane and propane cracking; (8) Isomerisation Unit; (9) propane / butane as engine, burner, turbine fuel; (10) camp stove + cylinders; (11) Aerosol Canner + spray paint; (12) Carbon Black Furnace. DONE 2026-12-22, v1.0.247 (Carbon Black item is Oil Works'; no hydrogen outputs: fluid loop; spray can reuses the glass bottle texture).
3. **Acetylene and welding (Sonnet medium, new tools):** (13) Carbide Furnace (Calcium Carbide); (14) Acetylene Generator; (15) Cutting Torch; (16) Welding Torch (repairs gear, corroded pipes); (17) Carbide Lamp + helmet lamp; (18) acetylene plastics recipes. DONE 2026-12-22, v1.0.257
4. **Gas gear (Sonnet medium, worn items):** (19) Gas Mask + filters; (20) Gas Suit; (21) wearable gas tanks; (22) Tank Filling Station; (23) gas-powered saw and chisel; (24) handheld Gas Analyser.
5. **Hazards and safety (Sonnet low):** (25) gas grenades; (26) Gas Vent Trap; (27) Flame Jet Trap; (28) fuel-air charge; (29) Extractor Fan clearing vapour; (30) Gas Alarm Siren.
6. **Heavy crude upgrading:** MOVED to [[oil-expansion-plan]] chat 4 (features 31-36); nothing to build here, counts as DONE.
7. **Tar:** MOVED to [[oil-expansion-plan]] chat 5 (features 37-42); nothing to build here, counts as DONE.
8. **Oil products:** MOVED to [[oil-expansion-plan]] chat 6 (features 43-48); nothing to build here, counts as DONE.
9. **Tiers and big builds (Sonnet medium, multiblock):** (49) gas meter + display source; (50) horizontal LPG Bullet Tank; (51) Compressed versions; (52) moved to [[oil-expansion-plan]]; (53) Gas Processing Plant grand multiblock (Titanium); (54) booster upgrade items.
10. **Decor (Sonnet low, generator):** (55) pipeline pieces; (56) refinery catwalks + railings; (57) cylinder and barrel stacks; (58) tar / bitumen building blocks; (59) gas lamp variants; (60) flare and chimney pieces.
11. **Polish + audit (Sonnet low; optional Opus high final review):** Ponder, advancements, JEI pages, performance, Sable run, balance, guide.

## Extras to fold in per chat
- Gates: Thermal Mechanism in Bronze / Cast Iron units, Chemical Mechanism in Steel chemistry; Fire gate on flame items; gated/ metal tags; no metal output, no fluid loops (`gen_fluid_recipes.py` rejects them); Cutting Torch never gives extra metal.
- VERIFY before building (overlaps): existing Gas Compressor, Gas Cylinder, Gasometer, Horton Sphere, Gas Detector, Gas Burner, Gas Turbine, Gas Lamps, Producer Gasifier (syngas), syngas / CO recipes, Welding Station, nail_gun, Pressure Vessel / Pressure Gauge / Relief Valve / Pressure Forge, synthetic crude (FE3), liquid_methane (FE2), creosote timber, wax goods, flame traps. Extend, never rebuild (`oilworks.md` "Already built elsewhere").
- Every new processing recipe: untaken input per machine (`check_recipe_conflicts.py`; natural gas in the Column especially).
- New guide `guide/systems/gas-expansion.md` (+ README) in chat 1.
- Entity / distance checks through `SableCompat`; no per-tick area scans.
- Parallel with [[steel-variants-plan]] and [[dessert-expansion-plan]]: share `en_us.json`, `gates.json`, big tag files, `mod_version`; merge `main` right before `/finish`, never finish two chats at once.
- Auto-mode settings deny Read on `en_us.json`, `mineable/pickaxe.json` and `fabrication/yields.json`; `lang_add.py` / `lang_find.py` / `tag_add.py` open them, so ask the user if a chat gets blocked there.

## Why
Gases, distilling and four Fluid Expansion updates already exist, but light hydrocarbons, acetylene, gas gear and many heavy crude / tar uses are thin, and nothing uses pressure as a recipe condition.
