---
name: compressed-materials-plan
description: "Built + merged (79cd0f7, 2026-12-04): Compressed machines use progression-graded materials instead of 4 Copper Sheet Blocks; adds Brass Sheet Block"
metadata:
  node_type: memory
  type: project
  originSessionId: 6ddb71b3-0c61-4a43-ac9a-743b3068a1e6
  modified: 2026-12-05T02:33:44.731Z
---

User decisions (2026-12-04), built and merged into main (79cd0f7):
- Progression-graded mapping (chosen over themed-per-machine and hybrid):
  generators (Water Wheel, Windmill Bearing) Iron; early processing (Millstone, Press, Spout, Item Drain) Bronze;
  mid (Mixer, Deployer, Crushing Wheel, Centrifuge + Flawless Crystal) Steel; logistics (Packager, Frogport, still + Logistics Mechanism) Brass
  (user confirmed Brass over Gold); all 5 Compressed Parallel machines Blazesteel.
- Extras chosen: new Brass Sheet Block; Compressed Parallel recipes also take the matching Compressed machine
  (Dual Arm -> Advanced Mechanical Arm, Assembly Station -> Compressed Deployer); Compressed Parallel Factory Gauge Bronze -> Blazesteel.
- Rejected: a themed key item in every recipe (3 blocks + Grindstone/Anvil/Whisk...).
- The copper-based Compressed fluid set keeps Copper Sheet Blocks (it is the Copper material tier).

**Why:** the user wants the compressed tier to feel tied to progression rather than one flat copper cost.
**How to apply:** recipe JSON + one new block only; update CLAUDE.md lines that say "4 Copper Sheet Blocks" (Compressed Parallel, Centrifuge, gauge crafting).
