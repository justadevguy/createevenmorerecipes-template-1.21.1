---
name: ore-10x-final-plan
description: "Final ore update: raise max yield from 6x to exactly 10x per raw ore via Flotation Cell (x4/3) + Ultra Autoclave Pure growth (x5/4); user decisions 2026-12-04"
metadata:
  node_type: memory
  type: project
  originSessionId: 7aa01bf5-0521-494c-89a4-58baa2d5ad3c
  modified: 2026-12-05T03:30:01.770Z
---

Planned 2026-12-04 as the FINAL ore-processing update: max 10 ingots per raw ore (1 raw ore = 1 crushed ore in Create). Was 6x (molten Pure Crystals).

User decisions:
- Route: Flotation Cell (3 Ore Dust + Frothing Agent -> 4 Ore Concentrate, x4/3 -> 8x) + Autoclave on an Ultra Extreme Blaze Burner (1 Pure Crystal + 1000 mB Pure Slurry -> 6, x5/4 -> 10x). Each step pays off alone.
- Flotation Cell is fan-aerated: runs only while an Encased Fan's air current reaches it; Fan Extension tiers speed it up.
- Extras, all chosen: Compressed Flotation Cell + Compressed Autoclave; gem line boost (gem concentrates + Ultra rough growth, x5/3); netherite (~3.1x -> ~5.2x) and alloys; generated yield check in tools/gen_ore_recipes.py (fails above 10x, writes the JEI ladder numbers).
- Always included: Display Sources, JEI categories + ladder pages, advancements, Production Port and arm support.

10x is meant to be the hard cap: nothing should ever exceed it. Existing rules (no loops, no renewable metal, Blazesteel only via Bulk Fluxing) still apply.

Built in worktree ../cemr-ore-10x (branch ore-10x, rebased on main 79cd0f7), one stage at a time with Sonnet subagents, committed per stage on the branch. Stages 0-3 committed (yield model; concentrates + Frothing Agent; Flotation Cell; flotation recipes = 8x). Autoclave recipe JSON = Create params + optional `"ultra": true` field (HeatCondition can't express Ultra). Compressed variants follow the material ladder ([[compressed-materials-plan]]): Compressed Flotation Cell = Steel Sheet Blocks, Compressed Autoclave = Blazesteel.

Status 2026-12-05: built and merged into main (905458d, v1.0.21, after merging main's Thermal tier); worktree and branch deleted. Core yield exactly 10.000 (netherite 5.21, gems 5.6 rough/ore block). Not yet played in a live world (game tests + Sable client boot only).
