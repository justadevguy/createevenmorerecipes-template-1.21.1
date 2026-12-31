---
name: lubrication-update-plan
description: "Lubrication update (built + merged into main bf11153c, v1.0.35): Plant/Gear/Synthetic oil and grease tiers speed up every kinetic machine (Create's + ours)"
metadata:
  node_type: memory
  type: project
  originSessionId: ef396c4d-1529-4887-b7ca-8b3aa1f0ca33
  modified: 2026-12-07T21:55:53.587Z
---

Lubrication update, planned and built 2026-12-07 on branch `lubrication` (worktree ../cemr-lubrication), v1.0.35. Game-tested (machines, oilers, Central Lubricator), client loads clean; merged into main (bf11153c), not checked by eye, mounted-oiler contraption path untested. Guide: guide/systems/lubrication.md.

User's decisions:
- Oil makes ANY machine faster (Create's Millstone/Crusher/Press/Mixer/Saw/Drill/Deployer/Crafter + Compressed/Parallel subclasses, all WorkshopMachineBlockEntity machines, Trip Hammer, Stamping Press, Centrifuge, Autoclave, Fisher, Gunsmith...). Speed only, never yield.
- Grades: Plant Oil 1.25x, Gear Oil 1.5x (lasts 2x longer per mB), NEW Synthetic Lubricant 2x (Gear Oil + Glycerin, Industry tier). Multiplies with Gearset upgrades.
- No dry-running penalty: oil is a pure bonus.
- Delivery (all chosen): Drip Oiler (attaches to one machine), Compressed Drip Oiler (oils all touching machines), Oil Can (handheld; Steel can does an area), Central Lubricator (Kinetic tier, whole network within range), Grease items applied by hand/Deployer, AND "better tiers of grease" (user's own addition).
- Extras chosen: Spent Oil loop (oilers output it; burn or recover), visuals + comparator + Display Source, contraption Drills/Saws sped up by a mounted oiler, JEI Lubricants category + Ponder + advancements.
- Trip Hammer / Extruder built-in oil tanks fold into the shared system (Trip Hammer keeps a bigger bonus: Plant 1.5x, Gear 2x).

**Why:** user wants oil to matter beyond the Trip Hammer; Lubricator ([[kinetic-tier-plan]]) only cuts stress.
**How to apply:** state lives on the machine (mixin on KineticBlockEntity, synced only on start/stop); one hook in WorkshopMachineBlockEntity progress line next to upgrades.speedFactor() ([[hardware-update-plan]]); Create speed mixins on getProcessingSpeed / getRunningTickSpeed / getTimerSpeed / getBreakSpeed / crushingspeed. New guide file guide/systems/lubrication.md.
