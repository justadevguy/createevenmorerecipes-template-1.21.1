---
name: maintenance-update-plan
description: "Maintenance update (building since 2026-12-08): stackable consumable machine buffs in channels (Cooling, Damping, Cutting Fluid, Fuel Economy, Overdrive, Byproduct Recovery) on top of Lubrication; x4 speed cap raisable to x6"
metadata:
  node_type: memory
  type: project
  originSessionId: 762c467b-19d4-47a8-a402-b2b6dee15e10
  modified: 2026-12-08T23:32:43.425Z
---

Planned 2026-12-08; built B0-B12 and merged into main 2026-12-09 as version 1.0.42 (merge ce3aa6fc); worktree and branch deleted. Visuals, the mounted Service Bay, the Stock Link order, generator Damping and the Kit/Tablet UI were never checked in game. B12's Oxygen Lance was my reading of the loose spec item "oxygen-enriched Fuel Economy for Blast Furnace / Bessemer". Spec: `guide/systems/maintenance.md`. Built **now, in parallel with Fluid Expansion, pre-FE materials only**; FE grades come in a follow-up stage after FE merges.

User's decisions:
- Channels ALL taken: Cooling (speed), Damping (stress; generators +capacity), Cutting Fluid (tool wear + x1.15 on cutting machines), Fuel Economy (heater burn time), Overdrive (x2 30 s burst, 2 min cooldown halved by Cooling), Byproduct Recovery (chanced outputs, non-metal recipes only, x1.5 cap shared with Verdant crystal).
- Coverage widened to Encased Fans, Mechanical Arms, pumps, heaters, generators.
- Same-channel rules as Lubrication (faster replaces, same adds, slower refused); channels multiply; no penalty without buffs.
- Speed cap: consumable buffs x4 combined, raised by: Heat Sinks (**Bronze / Cast Iron / Steel**, user's change, +0.25/+0.5/+1), Cryo Coolant (+0.5), Overclock Governor (network, +1, stress cost), Prismatic Tuning Crystal (+0.5); hard ceiling x6. Overdrive counts UNDER the cap.
- Extras ALL taken: Maintenance Kit, Service Bay (+Compressed, + mounted on contraptions/trains), Service Gauge (comparator + Stock Link refill), Fully Serviced +10%, Compressed Jacket/Nozzle, Coolant crystal -> all fluid buffs 2x, spent-fluid loops, Oil Cans carry coolant/cutting fluid, Maintenance Tablet (network scanner), per-channel visuals, JEI "Machine Buffs" category, Ponder, `maintenance/` advancements, FE follow-up stage (Chilled Brine/LN2, Rubber Isolators, Zeolite reagent, catalyst/nozzle wear).

**Why:** user wants more stackable buffs like oil to make machines more efficient.
**How to apply:** Coolant already exists in main (Industry); no infinite metal, speed/stress/wear/fuel only, Byproduct never on metal outputs. Related: [[lubrication-update-plan]], [[hardware-update-plan]] (Machine Upgrades), [[quartz-update-plan]] (Tuning Crystals), [[fluid-expansion-plan]], [[redstone-synthesis-plan]] (Overdrive Charge).
