---
name: sifting-industry-plan
description: "Sifting Industry plan, 2026-12-22: 54 features, 9 build chats of 6 + polish/audit chat 10; specialty meshes, two mesh upkeep chats, gravel supply, screening machines, treasure, soil, new materials; all 10 chats DONE 2026-12-25"
metadata:
  node_type: memory
  type: project
  chat_topic: SiftingIndustry
  originSessionId: fb7c14d4-9af7-4fa8-8cbd-166bd8fc33fa
  modified: 2026-12-22T14:05:05.910Z
---

Planned 2026-12-22 (`/plan-update More on the sifting industry`). Approved after one change.

## User decisions (2026-12-22)
- All themes: mesh craft, gravel supply, big screening, treasure, soil and life, new materials.
- 54 features, 9 build chats + polish/audit (10 chats).
- Extra focus on mesh upkeep: a second upkeep chat (chat 3).

## Features and chats (sequential, each merged via /finish before the next)
1. **New meshes (Sonnet medium, generator must handle non-ladder meshes):** (1) Coarse Mesh (stone, flint); (2) Fine Mesh (seeds, organics); (3) Magnetic Mesh (iron/nickel nuggets); (4) Silk Mesh (rare finds); (5) Titanium Mesh; (6) Cryosteel Mesh. **DONE 2026-12-22, merged as v1.0.243** (titanium/cryosteel on the ladder, other four are `SPECIALTY` profiles; notes in `guide/systems/sifting.md`; never seen in a client).
2. **Mesh upkeep 1 (Sonnet medium):** (7) Mesh Loom; (8) mesh repair on it; (9) waxed coating (longer life); (10) gilded coating (luck); (11) hand sieve (pre-Bronze); (12) Mesh Rack. DONE 2026-12-22, merged as v1.0.249 (`workshop/meshes/`, `tools/sifting/gen_mesh_upkeep.py`; loom reuses `WeavingRecipe`; repair = 50% per part; no Ponder, not seen in a client; chat 3 reuses `MeshCoatings.wear` for wear hooks).
3. **Mesh upkeep 2 (Sonnet medium):** (13) Mesh Patch Kit (repair by hand); (14) broken mesh leaves a Mesh Frame, rewoven cheaper; (15) mesh tempering (heat treatment, more durability); (16) Mesh Oiler attachment fed by Lubricator oils (slower wear); (17) Auto-Mender upgrade (repairs the fitted mesh from a wire slot); (18) wear alarm: comparator + Display Link. DONE 2026-12-22, v1.0.255 (guide/systems/sifting.md; Oiler and Auto-Mender are Sifter attachments outside upgrade capacity; Sifter has a third input slot).
4. DONE 2026-12-22, v1.0.261 **Gravel supply (Sonnet medium, filter machine):** (19) Rock Breaker (stone to filtered gravel); (20) Gravel Bin; (21) tailings byproduct; (22) tailings bricks/concrete/path blocks; (23) River Silt uses (clay, fertiliser, glaze); (24) Settling Tank recovers wash water. As built: the Settling Tank is the existing bronze one (a wet Sifter beside it sends it Silt Water); Ochrum, Veridium, Asurine and Crimsite gravel are not Rock Breaker outputs.
5. DONE 2026-12-25 **Screening machines (Sonnet medium):** (25) Deck Sifter (3 meshes); (26) Mixed Spoil; (27) Rotary Screen; (28) Shaker Table (belt-fed); (29) Mesh Changer; (30) Yield Monitor. Built: Rotary Screen and Shaker Table are machine-table entries, so (34) and their Supercompressed versions already exist; chat 6 still needs the Deck Sifter twins.
6. DONE 2026-12-25 **Big screening (Sonnet medium, multiblock):** (31) Grand Screening Plant; (32) its Titanium parts; (33) Compressed Deck Sifter; (34) Compressed Rotary Screen; (35) Supercompressed twins; (36) Vibration Motor upgrade.
7. DONE 2026-12-25 **Treasure (Sonnet medium):** (37) fossils + skeleton displays; (38) relics and coins; (39) Appraisal Bench; (40) museum cases; (41) collector trades; (42) treasure maps.
8. DONE 2026-12-25 **Soil and life (Sonnet low):** (43) worms and grubs; (44) Worm Bin; (45) bait for the Mechanical Fisher; (46) Soil Grader; (47) graded soils (faster crops); (48) leaf mould.
9. DONE 2026-12-25 **New materials (Sonnet low):** (49) snow and ice; (50) ash and sawdust; (51) ocean sand and shells; (52) pearls; (53) shell and pearl decor (gen_decor); (54) Slag Gravel screening (aggregate only).
10. DONE 2026-12-25 **Polish + audit (Sonnet low; optional Opus high final review):** Ponder, advancements, JEI pages, performance, Sable run, balance, guide.

## Extras to fold in per chat
- Each chat does its own lang, JEI and advancements. Bronze-and-up machines take a Thermal Mechanism; gated/ metal tags; screening is Bronze up, hand sieve pre-Bronze.
- Nuggets only (cap 4 per item, `gen_sifter_recipes.py` owns all of `recipe/sifting/` and must keep its checks, 24-result limit); no gems, dust or ore; tailings never turn back into gravel; Slag Gravel gives no metal (10x cap).
- Collectors pay in tokens, not emeralds; coins cannot be smelted.
- VERIFY before building: how sifter and generator cope with meshes outside the tier order (tables and minimum mesh are indexes into `MESHES`); Mechanical Fisher bait hook; untaken inputs (`check_recipe_conflicts.py`).
- Extend what exists: Trip Hammer already repairs meshes on the Trip Anvil (`hardware/HardwareRepairs`), meshes take Unbreaking/Mending, Machine Upgrades framework, Composter Drum / Rich Compost / Composted Soil / fertilisers, wood ash, sawdust, Washing Sluice / Sluice Box / Prospecting Pan, red silt.
- Guide: `guide/systems/workshop.md` is big; consider a new `guide/systems/sifting.md` (+ README) in chat 1.
- Parallel with [[gas-expansion-plan]], [[steel-variants-plan]], [[dessert-expansion-plan]], [[fast-travel-plan]]: shared `en_us.json`, `gates.json`, tag files, `mod_version`; merge `main` right before `/finish`, never finish two chats at once.
- Auto-mode settings deny Read on `en_us.json`, `mineable/pickaxe.json` and `fabrication/yields.json`; if a chat gets blocked by that, ask the user.

## Why
Sifting has 7 meshes that only get faster and luckier, clunky gravel supply and little to find beyond nuggets, plants and sherds; River Silt has no use.
