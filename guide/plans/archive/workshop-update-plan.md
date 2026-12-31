---
name: workshop-update-plan
description: "Workshop update (v1.0.22): 12 early-mid machines + hammer tiers; built and merged into main (8187990) 2026-12-05, worktree removed"
metadata:
  node_type: memory
  type: project
  originSessionId: f90eaba7-df25-4957-b247-69269095bfc9
  modified: 2026-12-05T14:18:40.686Z
---

Planned 2026-12-04 through an interview; built 2026-12-04/05 in waves of parallel agents (one worktree per stage), merged into main at 8187990 (fast-forward, version 1.0.22) on 2026-12-05 at the user's request. Main already had the Kinetic tier, so the Plant Oil -> Gear Oil recipe (`mixing/workshop/gear_oil_from_plant_oil`) is in.

Built: Seed Oil Press (+C), Plant Oil/Creosote/Biogas, liquid Blaze Burner fuel, Trip Anvil (+ in-belt) / Trip Hammer (repair, merge, Slag reset, `hammering`, rods/nails/rivets/gears, oil lubrication) + Compressed/Parallel/Routed/CP hammers, Grinding Wheel head, Bulk Drying (hay bale), Bellows, Mechanical Loom, Coke Oven multiblock (+C, Coke, Treated Wood), Composter Drum (+C), Kinetic Sifter (+C, 4 meshes, no metal), Mechanical Fisher (+C, lava fishing), Honey Extractor + Apiary Frames, Andesite/Brass Item Vacuums; Display Sources, JEI, `workshop/` advancement tree.

Verified by build, check_assets, data load game test, client (+Sable) menu with a clean log, per-stage game tests. **Never verified visually in game** — if the user reports rendering problems (belt anvil, hammer heads/lanes, grinding wheel, Bellows/Fisher/Sifter animations), those are the likely suspects.

Related: [[kinetic-tier-plan]], [[bulk-growing-sanding-plan]], [[compressed-materials-plan]], [[routed-tier-plan]].
