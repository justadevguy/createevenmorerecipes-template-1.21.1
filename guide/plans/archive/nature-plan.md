---
name: nature-plan
description: "Nature update (v1.0.44, planned 2026-12-09): full scope + build stages; BUILT and merged into main (Merge nature, 2ad584452, v1.0.44); archived 2026-12-19"
metadata:
  node_type: memory
  type: project
  originSessionId: 24006a96-8a8b-45d7-bb8d-923d05c62e41
  modified: 2026-12-10T01:40:07.565Z
---

Planning 2026-12-09, nothing built. ONE update (user declined a split), after Oil Works v1.0.43 ([[finished-updates]]). Package `nature/`, holder `Nature`, advancement root `nature/root`, guide `guide/systems/nature.md` (check names don't clash with fan `growing/`).

User decisions:
- Pillars ALL: Automated farming, Fertilizers & soil, Timber & plant materials, Animals & bees. Plus extras: Crop Genetics, Irrigation Pump, Ponder, advancements, Display Sources, decor (Scarecrow, Bird Bath, Beehive decor).
- Tiered like other updates: Andesite/Brass base, Compressed versions Bronze/Thermal-gated (gated tags, Thermal gate rules).
- Synergy: Fan Growing booster (Greenhouse fan segment for crops), Fluid Expansion/Oil Works fluids (ethanol, biodiesel, nutrient slurry, plant oil, honey, milk), Maintenance buff channel ("Fertile").
- "No infinite" spirit: Compressed Harvester multiplies speed, never yield per crop.

Scope:
1. Farming: Crop Harvester/Planter (base + Compressed, wrench area), Greenhouse Glass multiblock (sky light, water, optional Grow Lamp), Crop Sprinkler, Tree Feller/Planter (replant), Mushroom Cellar, Kelp Tank, Cane/Bamboo Cutter, crop Greenhouse fan segment (Verdant Quartz booster).
2. Soil: Compost Press, fertilizer tiers (Basic/Nitrate/Phosphate/Guano), Fertilizer Spreader, Nutrient Slurry fluid, soil blocks (Loam, Peat, Humus) with crop modifiers.
3. Timber: Sawmill (planks, sawdust, bark), Resin Tap (sap -> Rubber/PVC precursor), Charcoal Kiln, Plant Fibre -> Rope/Paper/Bioplastic, Ethanol + Biodiesel (feed Oil Works blending).
4. Animals/bees: Apiary + Bee Frames (honey, wax, royal jelly, tiers), Animal Pen controller (Feeder, Milker, Shearer, Egg Collector, Breeder), Tannery, Honey/Milk fluids.
5. Extras: Seed Sorter + Crop Genetics (cross-breeder, mutations, small bad-mutation chance), Irrigation Pump (windmill-powered water channels).

**Why:** user favours many features over few.
**How to apply:** Build on a feature worktree (tell user); per CLAUDE.md use 2-4 subagents only for large asset/Java chunks; main agent keeps cross-system work and balance. Next step: write guide/systems/nature.md skeleton + staged build order, then ask user to confirm before building. Existing Fan Growing (`growing/`) covers saplings/blocks only; Sweetening covers sugar cane.

**Status 2026-12-09:** worktree `.worktrees/nature` (branch `nature` from main e4b7182d) created; guide skeleton `guide/systems/nature.md` written there, uncommitted. Oil Works still unmerged, so Ethanol/Biodiesel last.

**Overlap audit 2026-12-09 (important):** much of the first scope already exists (Composter Drum/Rich Compost/Composted Soil/Peat, Irrigation Sprinkler, Liquid Fertilizer, Tree Tap/Rubber, Debarker/Tanning Vat, Greenhouse Controller, Honey Extractor/Apiary Frame, Pyrolysis/Coke Oven). Dropped: Compost Press, Crop Sprinkler, Nutrient Slurry, Resin Tap, Tannery, Charcoal Kiln, Greenhouse Glass, Greenhouse fan segment. Table is in guide/systems/nature.md. Always grep guides/lang before planning new machines.
**Stage 1 built 2026-12-09** in `.worktrees/nature` (branch `nature`): fertilizers (basic 3 / nitrate 4 / phosphate 5 / guano 6 bone-meal steps), Loam (growth soil), Fertile channel moved to stage 2. Compiles, asset checks pass, not run in client.
**Stage 2 part 1 built 2026-12-09:** Crop Harvester/Planter + Compressed (nature/farm/, game-tested logic, not seen in a client). Left in stage 2: Tree Planter, Mushroom Cellar, Kelp Tank, Cane Cutter, Irrigation Pump, Fertilizer Spreader, Fertile channel. Then stages 3-6.
**Stage 2 complete 2026-12-09** (commits 907937dd + Fertile channel): 6 area machines (Crop Harvester/Planter, Tree Planter, Cane Cutter, Fertilizer Spreader, Irrigation Pump) + Mushroom Cellar + Kelp Tank, all with Compressed versions, Fertile buff channel (4 packs + Liquid Fertilizer). Game-tested, not seen in a client. Next: stage 3 Timber (Sawmill, Plant Fibre/Rope/Paper/Bioplastic; Ethanol/Biodiesel last, after Oil Works merges). Tree Tap/Rubber/Debarker/Bark Mulch/Pyrolysis already exist.
**Stage 3 built 2026-12-09:** Sawmill (+Compressed), Sawdust/Plant Fibre/Wood Pulp/Bioplastic Sheet, Particle Board, Bioplastic Block + recipes. Ethanol exists already and Oil Works plans Biodiesel, so both dropped. User gave /goal: build ALL remaining stages (4 animals/bees, 5 genetics, 6 polish) back to back without stopping.
**Stage 4 built 2026-12-09:** Animal Breeder, Milker, Shearer, Egg Collector, Apiary (+Compressed, all on the area-machine base), Royal Jelly, Cheese. Next: stage 5 (Seed Sorter + Cross-breeder genetics, no mixin needed since Greenhouse fan segment was dropped), stage 6 polish (JEI info, Ponder, advancements, Display Sources, decor, CLAUDE.md guide list, Maintenance guide Fertile entry).
**Stage 5 built 2026-12-09:** Crop Genetics (vigor component + chunk attachment, Seed Sorter, Cross-breeder, Planter/Harvester hooks). Only stage 6 (polish) left.
**Stage 6 built 2026-12-09 - ALL STAGES DONE** on branch `nature` (worktree .worktrees/nature), version 1.0.44, NOT merged (Oil Works unmerged; user decides merge order; Oil Works is 1.0.43). Never run in a client. 2 Titanium recipes fail validation on main (not Nature). Ponder for beds/pump/packs not written.
**2026-12-10:** Oil Works was already merged into main by another session (7fa27c56, v1.0.43, incl. the Titanium recipe fix 80d27f6c). Nature rebased onto main (a9f87126) cleanly with scripted JSON/md conflict resolution; backup branch `nature-pre-rebase`; check_all.py passes; server boot shows no recipe errors. Nature still NOT merged into main (user asked only for rebase + recipe fixes). mod_version on nature is 1.0.44.
**2026-12-10: Nature MERGED into main** (2ad58445, v1.0.44) after rebase; check_all + check_boot (6 smoke tests) passed. Worktree/branches deleted. Also merged check_limits.py (static recipe limit check). Still never run in a client.
