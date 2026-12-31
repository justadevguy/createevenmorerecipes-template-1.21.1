---
name: hardware-update-plan
description: "Hardware update (v1.0.32): uses for nails/rivets/rods/wire/gears/offcuts + 8 new parts, Coil Winder tiers, upgrades, Nail Guns; built + merged into main (e803e28) 2026-12-06, not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: bc684cb3-851b-47a1-9ae5-aa5a41dcff88
  modified: 2026-12-06T05:46:53.721Z
---

Built and merged into main 2026-12-06 (merge e803e28, v1.0.32). Full notes: guide/systems/hardware.md. Visuals (models, textures, Ponder, outlines) NOT checked by eye; dev client loads clean and all 4,604 recipes parse.

User's decisions (keep when changing it):
- Recipes: BOTH. Create/vanilla blocks get OPTIONAL part-based alternatives at ~1.5x (75 built); this mod's own blocks REQUIRE parts (Kinetic, Logistics, Bronze/Steel fluid tiers, Workshop machines by tier). Hand alternatives are never the Fabrication baseline but count as cheapest routes.
- All 8 new parts; mechanism routes = cheaper ALTERNATIVES (originals kept).
- Coil Winder + Compressed + Parallel + Routed; tiered Machine Upgrades (Bearing Kits, Gearsets, Spring Loader + Advanced); Nail Gun / Rivet Gun / Bolt Driver (any fastener, efficiency by type); Dies/Hobs/Meshes repair at the Trip Anvil; 17 storage blocks; "Used in" Shift tooltips.

Decisions made during the build (user was told):
- Trip Hammer recipe NOT changed: Bronze Bushings need the Trip Hammer (deadlock).
- Nail Gun refund only 1 Iron Nail per 4 blocks (a full refund would turn cheap ammo into metal).
- Spring Loader moves items only; no upgrade ever adds output (no-infinite-metal).
- Brass Offcuts -> Brass Gear skipped (no recipe without a metal gain).
- Precision Mechanism hardware route costs MORE metal than Create's (only faster) and drops Crushed Raw Gold from failures.
- Iron Nails / Iron Gear got hand-crafting recipes at Trip Hammer cost so Andesite-tier machines can require them.

**Why:** user loves content; parts needed several sinks each.
**How to apply:** read guide/systems/hardware.md before changing it; run tools/hardware/gen_hardware_recipes.py (chains fabrication + salvage). Related: [[fabrication-update-plan]], [[workshop-update-plan]], [[industry-line-plan]].
