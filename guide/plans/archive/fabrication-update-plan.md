---
name: fabrication-update-plan
description: "Fabrication update (better part yields): Stamping Press / Extruder / Gear Hobber / Die Caster, one per metal tier; user's decisions 2026-12-05"
metadata:
  node_type: memory
  type: project
  originSessionId: 4b50f240-a1b0-4311-9c4a-fa973e1c8128
  modified: 2026-12-06T04:07:11.315Z
---

Planned 2026-12-05. Machines that make "boilerplate" parts (shafts, pipes, cogs, casings, rails...) at better yields than crafting, like Create's saw (6 shafts/alloy vs 4).

User decisions:
- One machine per tier, each a different process with its OWN part families (separate parts per machine; only shafts and pipes appear at two tiers): Iron = Stamping Press, Bronze = Extruder, Steel = Gear Hobber, Blazesteel = Die Caster. Names approved.
- Top yield 2.5x crafting. Parts from Create, this mod, and vanilla.
- Extras: ONLY Parallel + Routed Stamping Press. NO Compressed variants of any of the four.
- Build one stage at a time (sequential, not parallel agents).
- Everything else in the draft is in: dies (wear out), hobs (tiers), Extruder lubrication bonus, Hobber coolant boost, filter slot, 4 recipe types + JEI, yield generator with salvage loop check, offcuts (melt at a loss), Display Sources, Fabrication advancement tree, Ponder, JEI info + yield comparison.

Found while planning: Salvager returns 75% of crafting cost, so salvageable parts loop above ~1.33x; pre-existing loops Trip Hammer -> Salvager on bucket, cauldron, minecart (fixed in stage 0).

Progress 2026-12-05: user switched to parallel agents mid-build (stages 3-5 alongside 1). All stages + Display Sources, Ponder (9 scenes), JEI Part Yields, one yield rule (each recipe vs raw crafting, hammering only where no crafting recipe; chains compound per recipe) merged on `fabrication`. User approved: salvage priced from cheapest route. 2026-12-05: fast-forward merged into main at the user's request (d70279e, v1.0.29); fabrication worktree/branch deleted. Client log clean; never checked VISUALLY in game (models, renderers, Ponder scenes, JEI Part Yields layout) — likely suspects if the user reports rendering problems. Extruder agent made Lava Heater burn lava for any HeatDemander above (affects Autoclave/Crucible) — told user.

Spec lives in guide/systems/fabrication.md on branch `fabrication` (worktree ../cemr-fabrication).

Related: [[workshop-update-plan]], [[industry-line-plan]], [[parallel-stage-agents]].
