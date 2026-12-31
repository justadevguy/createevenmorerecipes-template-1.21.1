---
name: frontier-update-plan
description: "Frontier update v1.0.34 (pre-Bronze: Andesite/Copper/Zinc/Brass machines, Galvanized fluid tier, decor, all extras): built + merged into main (8bca52a2), not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: e61225f9-b9f9-4433-8783-21f6c1a8ba60
  modified: 2026-12-06T23:31:47.932Z
---

Planned and built 2026-12-06. Fills the gap between Stage 1 (Workshop) and the Thermal gate (Bronze). Package `frontier/`, guide `guide/systems/frontier.md` (FR1-FR21 sections, all "built"), advancement root `frontier/root`. Merged into main 2026-12-06 at the user's request (fast-forward, head 8bca52a2) after merging main's Infrastructure update (v1.0.35) into it, then the user set the version to **1.0.34** (2b55b90e): Foundry, Infrastructure and Frontier ship together as 1.0.34. All worktrees/branches deleted.

User decisions:
- Scope: ALL groups. Andesite (Jaw Crusher, Debarker + Bark, Tanning Vat, Pottery Kiln, Horse Gin), Copper (Copper Kettle, Pot Still, Bulk Weathering fan type, Irrigation Sprinkler), Zinc (Galvanizing Vat, Galvanized Iron material/casing/decor), Brass (Brass Crafting Bench autocrafter, Glassworks, wood-only Brass Lathe), Andesite Alloy decor.
- Gate: new **Andesite Mechanism** gates the Andesite machines; Brass machines use Create's Precision Mechanism.
- Extras: Compressed Jaw Crusher / Pottery Kiln / Pot Still / Glassworks (Bronze-graded + Thermal Mechanism), Storm Collector, Ponder + JEI + advancements, tiered catwalks; plus "add all the extras": Galvanized Item Vacuum, oxidising Copper Tools (wax/sand), Bark Mulch growing catalyst, Pottery Kiln glazes, Horse Gin saddle/armour boosts.
- Copper Kettle = self-contained generator, not a boiler heater.
- Galvanized Iron is a fluid tier (grade 1.5; `FluidTier.Material.grade` became a double) INSERTED in the chain: Bronze fluid blocks are built from Galvanized ones (pipes excepted, to leave the Fabrication cost model alone).

Fixes made during build: Brass Lathe got a filter (no filter = sticks from logs, bowls from planks); Glassworks filter item now rendered; sprinkler radius text corrected.

Not checked in game: every model, texture, renderer and all 18 Frontier Ponder scenes (Horse Gin rope, Storm Collector strike, Lathe filter box on the west face are the riskiest).

Merge lesson: the JSON union merge keeps OUR value when both branches change the same lang key; rerun `tools/gen_ponder_lang.py` after merging Ponder branches (it restored stale brass_lathe texts).

Related: [[workshop-update-plan]], [[foundry-tier-plan]], [[compressed-materials-plan]], [[thermal-mechanism-plan]], [[parallel-stage-agents]].
