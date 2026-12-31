---
name: fluid-expansion-2-plan
description: "Fluid Expansion II v1.0.45: 12 content lines + Hydraulics, ~140 fluids; BUILT on branch fluid-expansion-2 (worktree .worktrees/fe2), NOT merged into main, not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: 7835c31c-90df-461e-b9ba-867528ba9880
  modified: 2026-12-11T01:48:13.996Z
---

Spec written 2026-12-10 in `guide/systems/fluid-expansion-2.md` (read its Contents block), not built. Second fluid expansion, builds on [[fluid-expansion-plan]], [[oilworks-plan]], [[nature-plan]]. Package `fluids2/`, advancement root `fluids2/root`, 9 stages X0-X9. Spec: 140 new fluids (14 placeable), ~60 machines + tiers, ~70 items, ~300 recipes. Open decisions are listed at the end of the spec (Coffee Bean source etc.). First expansion already has ~100 non-slurry fluids (check the `fluid_type.*` lang keys before adding any id).

Proposed content lines (all 12 accepted as the baseline): Brewery & Cellar (drinks, Brewing Kettle, Juice Press, Wooden Cask aging), Polymers & Resins (Injection Molder, Fiberglass Layup, Foam Sprayer), Paints & Glazes (16 dye paints, 8 glazes, Paint Mixer, Spray Painter), Construction Chemistry (lime, plaster, cement), Agrochemistry & Sewage (phosphoric acid, urea, NPK, Sewage Digester, Reverse Osmosis, Fertigation), Biorefinery (Algae Bioreactor, enzymes, butanol), Solvents & Coolants (acetone, glycol, antifreeze), Propellants & Fire (liquid hydrogen, hydrazine, hypergolics, perchlorate, nitroglycerin, napalm), Noble Gases & Neon (16-colour neon tubes, Cryo Dewar), Nether & End Alchemy (soul oil, liquid XP + Mending Bath, ender vapor), Pharmacy (Medkit, Bandage, Antidote, Stim), Mining Fluids (fracking boost for Oil Works).

User decisions (2026-12-10):
- **Ship as one version (1.0.45), staged merges** (like Fluid Expansion 1 / Oil Works).
- **Optional big system included: Hydraulics (fluid power) only** (Hydraulic Power Unit / Motor / Hydrostatic Press / Accumulator on own Hydraulic Lines, no mixin; names avoid Millworks' Hydraulic Ram / Hammer). **NOT included: Flow Battery + Fuel Cell, Unstable (explosive) fluids, Radiation/nuclear.** So Nitroglycerin etc. are plain fluids, with no explosion mechanic.
- **Propellants: fluids built here, the Rocket update ([[rocket-update-plan]]) requires them later** in its Rocket Mechanism / rocket recipes.
- Extras proposed (no objection, treat as accepted): ~14 more placeable fluids, Compressed/Parallel/Routed tiers of Brewing Kettle / Injection Molder / Pharmacy Reactor / Sewage Digester (Keg + Fluid Crate dropped as duplicates of Canisters / Hardware kegs; Paint Mixer replaced by the existing Mixer; the 16 glaze items already exist), Display Sources, Ponder, JEI info pages, `fluids2/` advancements.

**Why:** user wants "a LOT more content", favours many features over few.
**How to apply:** before building, write the spec in `guide/systems/`, branch/worktree from main, follow CLAUDE.md's large-update agent split (Haiku assets, 1-2 Sonnet Java chunks, main agent keeps mixins/balance). Rules that still hold: no metal outputs (no-infinite-metal), gated metal tags, thermal gate, Blazesteel gate. Check overlap with Nature (`plant_oil`, `mash`, `liquid_fertilizer`, `tannin`) and Millworks KitchenWorks before registering.


## Status 2026-12-11
Built (stages X0-X9, Ponder A/B/C, advancements, Display Sources, version 1.0.45) on branch `fluid-expansion-2`, worktree `.worktrees/fe2`. Full `check_all.py` (12 checks), `check_boot.py` and `check_boot.py --sable` pass. NOT merged into main (main has other sessions' changes; merge only when the user asks). Nothing checked in game (visuals, Ponder scenes, JEI layout, Sable).
**Known gaps:** Motor feeding a Power Unit on the same hydraulic network loops (no loop guard); Cold Plate drains a fixed 10 mB; Hydrolyzer has no Compressed tier; Septic Inlet standalone; Fertigation Manifold is a free-standing tank; Algae Oil comes from the Centrifuge (no Oil Press recipe).

**Merged into main 2026-12-11 (05e9f099)**, after committing the other sessions' Homestead WIP (e0cf72cc). Worktree and branch deleted. check_all: only `mixins` fails (mix-at-target on pre-existing FluidTankItemMixin partAt descriptor, checker false positive: generic erasure). FE2 generators now write lang with ensure_ascii=True to match the other generators.
