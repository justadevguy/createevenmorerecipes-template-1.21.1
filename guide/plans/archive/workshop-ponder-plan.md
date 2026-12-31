---
name: workshop-ponder-plan
description: "Workshop Ponder update (2026-12-05): 20 scenes in workshop/ponder/, built + merged into main (3f17e34, v1.0.26); visuals not yet checked in game"
metadata:
  node_type: memory
  type: project
  originSessionId: 3bf7f8c7-d5df-4b16-b9f9-7d633dd12c50
  modified: 2026-12-05T23:27:36.642Z
---

Workshop Ponder update, planned and built 2026-12-05, fast-forwarded into main at 3f17e34. The visuals have not been checked in game yet: the user still has to open the scenes. A temporary smoke test played all 20 scenes to the end with no exceptions. It also fixed Bulk Drying, which never worked before: hay blocks were added to `create:fan_transparent`. The user's decisions:
- All 19 planned scenes (20 built: the Compressed Coke Oven got its own), in four groups: A Oil and fuel (Seed Oil Press, liquid Blaze Burner fuel, Bellows, Coke Oven, Treated Wood), B Textiles and farming (Loom, Rope, Bulk Drying, Composter Drum, Rich Compost and Composted Soil), C Metalwork (Trip Anvil, Trip Hammer, hammer tiers, Grinding Wheel), D Collection (Sifter, Honey Extractor, Apiary Frames and hive Sweetening, Item Vacuums, Fisher).
- Also register scenes on the Create and vanilla items they explain: Blaze Burner, Furnace, Hay Block, Beehive.
- Renderer bugs the scenes turn up are only NOTED in the guide, not fixed in this update.
- Bump the version to 1.0.26. 1.0.25 is already taken by the uncommitted bump on the `progression-guide` branch.
- Layout: a `workshop/ponder/` package hooked into KineticPonderScenes and KineticPonderTags with one line each, as Industry is. One scene class per group. Structure modules per group under `tools/ponder/`, read by gen_ponder_structures.py. A `WorkshopSceneKit` for setting state by hand.
- Stages: Opus scaffolding plus the Seed Oil Press as a reference scene, then 4 parallel Sonnet agents (one worktree each), then an Opus merge and review, then the user checks the scenes in game with screenshots.

Related: [[workshop-update-plan]], [[parallel-stage-agents]]
