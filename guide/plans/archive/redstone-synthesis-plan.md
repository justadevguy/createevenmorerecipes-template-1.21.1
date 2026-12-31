---
name: redstone-synthesis-plan
description: "Redstone Synthesis update (v1.0.39): 22-step renewable redstone line from red rock, 11-rung ladder capped at 2.5/grit; built + merged into main (865d1b81), not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: 1e2c9a4f-203e-4b03-a25e-e6e13b1ff6d9
  modified: 2026-12-08T22:06:08.487Z
---

Redstone Synthesis update: built and merged into main 2026-12-08 (865d1b81, version 1.0.39). Spec and notes: `guide/systems/redstone.md`.

User decisions (2026-12-07):
- Feedstock: **renewable red rock** (Crimsite, Netherrack, Red Sand, plus the existing Granite / Red Sandstone Jaw Crusher recipes). Existing gem-line redstone left untouched.
- Whole progression ladder Frontier -> Thermal -> Foundry -> Industry -> Kinetic; **11 cash-out rungs** (2 per tier, Kinetic 3), max **2.5 redstone per grit**: 0.2, 0.3 | 0.45, 0.6 | 0.8, 1.0 | 1.25, 1.5 | 1.8, 2.1, 2.5.
- Extras TAKEN: byproducts (Sulfur gunpowder, Vermilion dye, Red Silt bricks, Red Vapor fuel), Red Alloy Wire, Compressed / Parallel / Routed tiers, gadgets (Mercury Tilt Switch with Sable, Capacitor Bank, Signal Amplifier), decor, Quartz tie-in, Ponder, `redstone/` advancements.
- Extras DECLINED: Liquid Redstone fluid and Signal Pipe.
- Stabilizing Bath fluid = Refined Quicksilver + Coolant (wears into Spent Quicksilver).

Built choices the user has not reviewed: no Compressed Parallel tier for the five machines; Routed Mercury Still is a per-still wrench-set drain side (fluid-only, no packages); Parallel/Routed Stabilizing Bath shares the master's tanks (6000 mB, agent's own number); R14 = Charged Lattice grows 2 Flawless Rose Quartz with plain heat (alternative route; Ultra route kept) + Electron Tube from iron plate + 100 mB Refined Quicksilver.

Untested: Routed package paths (Infuser, Bath), Routed Still drain filter, Sable tilt on a live sub-level, all visuals (only game tests + client log grep). R8 skipped the Advanced Redstone Link hardware alternative (Logistics Mechanism has no price in the cost model).

**Why:** user wanted an "extremely long processing line to create redstone".
**How to apply:** Quicksilver stays fluid-only and out of the ore line (no infinite metal). Any new recipe consuming a line item must be added to `scan_datapack`'s allow-list in `tools/redstone/gen_redstone_recipes.py`. Related: [[quartz-update-plan]], [[ore-refining-expansion-plan]], [[frontier-update-plan]], [[smart-pump-plan]].
