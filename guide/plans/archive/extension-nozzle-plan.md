---
name: extension-nozzle-plan
description: Extension Nozzle + Pressurized Nozzle (fan air hub spreading a fan's current and its processing type out of every other side); built + merged into main (3c66a38, v1.0.30)
metadata:
  type: project
---

Planned and built 2026-12-05; merged into main as 3c66a38 (v1.0.30, after Fabrication took 1.0.29). Spec + implementation notes: "Extension Nozzle" section of guide/systems/fan.md.

User decisions:
- Outlet range = range left (fan range minus blocks travelled, min 3); Pressurized tier loses no range.
- Two tiers: Extension Nozzle (early, andesite casing + propellers) and Pressurized Nozzle (Thermal Mechanism gated, bronze), hop limits 3 / 8.
- A reversed (pulling) fan makes the nozzle a suction hub: no type carried.
- All extras (vents, redstone, chaining, goggles, JEI, Display Source, advancements, Flotation/hive support) EXCEPT no Ponder scene.

**Why:** carry bulk blasting (and every fan type) from one fan out in several directions.
**How to apply:** verified by 3 game tests (also with Sable) and a clean client log; vent models, particles, goggle/Display Source text never looked at by eye in a world, so check those first if the user reports visual problems.

Related: [[bulk-growing-sanding-plan]], [[thermal-mechanism-plan]], [[fabrication-update-plan]].
