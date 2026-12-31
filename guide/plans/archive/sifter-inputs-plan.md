---
name: sifter-inputs-plan
description: "Kinetic Sifter inputs update (planned 2026-12-05, not built): 10 new rock gravels, organic soils + leaves, sherds, lava hot wash, glowstone allowlist, min-mesh gating"
metadata:
  node_type: memory
  type: project
  originSessionId: 1b3b7476-f2e0-4642-8940-60b7c8ec68ce
  modified: 2026-12-06T03:20:26.439Z
---

Planned 2026-12-05, follows [[sifter-metals-plan]]. Built and merged into main 2026-12-05 (merge 4076d35, v1.0.28; one en_us.json conflict with b4e43a7's percent escaping, resolved keeping the new sifter text). Not pushed. Verified: build, check_assets, all generators clean, temp game test (286 recipes valid, lava run drains lava and gives output, tags/advancements load), client log clean. Not checked by eye: textures in world, Ponder scenes, JEI pages, lava particles, tooltips. User added a Clay block input group (organic, clay balls kept < 4 per block).

User decisions:
- All four input groups: 10 new rock gravels (granite, diorite, andesite, dripstone, limestone, scoria, scorchia, netherrack, basalt, end stone), organic soils (moss, mud, podzol, mycelium, crimson/warped nylium, 10 leaf types), archaeology, lava "hot wash".
- Glowstone dust ALLOWED from Netherrack Gravel via one named allowlist entry in gen_sifter_recipes.py; quartz/redstone stay forbidden (gem line).
- Archaeology = pottery sherds only (no sniffer egg, no trim templates), Steel+ mesh, per-material sherd sets (sand desert, gravel ocean ruins, red sand trail ruins).
- Extras: Shift tooltips on all 18 gravels (lang written by the generator so numbers stay in sync), advancements, Ponder scenes, min-mesh gating (Nether gravels Bronze+, End Stone Steel+). Existing blackstone gravel keeps Iron min. The existing `workshop/rock_collection` advancement (all 8 gravels) is extended to all 18 instead of adding a new one.
- Lava hot wash: Blazesteel Mesh only, nether groups (netherrack, scoria, scorchia, basalt, blackstone, soul soil), heavy metals x3 / rest x1.5, files `<group>_blazesteel_lava.json`.
- Gravels are made by whichever of Millstone / Crushing Wheels Create leaves free (Create mills andesite, granite, dripstone; crushes diorite, netherrack).

**How to apply:** nugget cap 4.0 and the 24-result limit still hold; update CLAUDE.md "eight sifting gravels" wording when built.
