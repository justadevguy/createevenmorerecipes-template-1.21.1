---
name: fluid-expansion-plan
description: "Fluid Expansion update (planning 2026-12-08): ~55 fluids, ~40 Bronze/Cast Iron/Steel machines, ~80 recipes on existing machines; user's decisions on crude source, fluid form, mechanics, extras"
metadata:
  node_type: memory
  type: project
  originSessionId: a2dd8790-b7fa-45ad-af43-2533c7e185f2
  modified: 2026-12-08T22:42:15.634Z
---

Planning started 2026-12-08 (not built; Smart Pump v1.0.39 was being built on `smart-pump` branches, Redstone Synthesis on `redstone-synthesis`). Target v1.0.41; the spec is `guide/systems/fluid-expansion.md` (NOT `fluids.md`; the 3 planning Explore agents' findings went into it).

User decisions (round 1):
- Crude Oil source: **both** hidden per-chunk oil deposits (Seismic Surveyor + Cast Iron/Steel Pumpjack, trickle when drained) AND renewable routes (Oil Shale -> Retort -> Shale Oil, biomass).
- Fluid form: **every new fluid gets a bucket; ~8 key ones placeable** with effects (oil flammable, acid hurts, LN2 freezes, surface oil seeps). Existing tank-only fluids unchanged.
- Mechanics, ALL taken: **Corrosion** (acids/Chlorine/Brine eat Copper/Iron/Bronze pipes; Galvanized/Cast Iron/Steel/Blazesteel/rubber hose resist), **Viscosity** (Bitumen/Crude/Tar slow unless heat-traced), **Gases + liquefaction** (Gas Cylinders, Compressor, Horton Sphere), **Fluid Ultra heat** via Oxy-Hydrogen.
- Oxy-Hydrogen rule (user's words): must NOT need a major boss fight, but must be very hard otherwise = a long processing line (seawater -> brine -> purify -> electrolysis -> dry H2; liquid air -> cryogenic column -> LOX; costly burner with wearing nozzles).
- Extras, ALL taken: decor packs (varnished wood, 16 concrete + reinforced, 16 plastic, salt, rubber floor, cladding), Compressed/Parallel/Routed tiers of key machines, Ponder + `fluids/` advancements, coolant tiers (Coolant -> Chilled Brine -> LN2) + Molten Salt thermal store tied to the Solar Tower.

Round 2 (2026-12-08):
- Oxy-Hydrogen Ultra counts for **machines above a Heat Exchanger AND Bulk Fluxing** (a hard-earned second Blazesteel route; Blazesteel gate wording must be updated: "Ultra heat" not "Extreme Blaze Burner").
- Corrosion: **degrade -> leak (stage 2) -> break (stage 3, drops Corroded Pipe)**, rare random checks for performance.
- Oil deposits: **finite (50-500 B) + slow trickle** when drained.
- Extra extras TAKEN: **PVC pipe tier** (cheap, corrosion-proof, low pressure, melts with hot/molten), **Rail tank cars** (filled by Fluid Loading Arm). DECLINED: Rubber Hazmat Suit, Leak Detector.
- Stages F0 foundation -> F1 mechanics (Opus mixins) / F2 crude / F3 Bronze / F4 Cast Iron / F5 Steel -> F6 gases -> F7 oxy-hydrogen; F8 recipe generator, F9 coolant+thermal store, F10 tiers, F11 decor, F12 Ponder+advancements. Branch from main after Smart Pump merges, parallel with Redstone.

Build state (2026-12-08): user said "go". Version is **1.0.41** (Redstone merged as 1.0.39, Smart Pump = 1.0.40). Spec dbbebf5a = `guide/systems/fluid-expansion.md` on branch `fluid-expansion` (worktree `../cemr-fluids`, from main 865d1b81). Gases get NO bucket (Gas Cylinders instead). Pyrolysis Retort (not "Retort": Redstone has a Cinnabar Retort). Chemical Mechanism must not need PVC/Plastic (loop). F0a/b/c/d merged into fluid-expansion (client loads clean). Soap already exists (Millworks KitchenWorks.SOAP): never re-register. Spec has an "Agent brief (common...)" section that every stage brief points to. Wave 2 running in worktrees `../cemr-fe-<stage>`: f1b (Pipe Heater, Cold Plate, distilling/chilling `cold`), f2 (oil), f3a/b/c (Bronze), f4a/b (Cast Iron; Thermal Store moved into f4b), f5a/b/c (Steel). F1 (219b5952), F1b, F2 merged into fluid-expansion (bcf7e82a), worktrees removed. Opus did f1 (corrosion/gas/melt random-tick mixins, viscosity FluidNetwork mixin, Pipe Patch, corroded items) in `../cemr-fe-f1`. Electrolyzer/Polymerizer have `coldBoost()` stubs for Opus to wire to ColdLevel after merge. F8 notes: wood_ash sources, glass casts are the Fabrication generator's (sand_casting), corroded item salvage is gen_salvage_recipes'.

Wave 2 (2026-12-08): F1, F1b, F2, F3a/b/c, F4a/b, F5a/b/c ALL merged into `fluid-expansion` (head ~4a25b885+), all worktrees removed; build + check_assets clean. Cold boosts wired (Electrolyzer x1.5, Polymerizer x1.25 at CHILLED+). Merge gotcha: every stage edits the holders `FluidExpansion`, `FluidExpansionClient`, `FluidExpansionJEI` and `CreateEvenMoreRecipesJEI`; git keep-both breaks them (duplicate methods, doubled `FluidExpansionJEI.addCategories` = JEI duplicate category crash). Fix = take ours + only the branch's added hook lines, then check every branch's hook line is present. Wave 3 (2026-12-08): F5p PVC, F6a/b gases, F7 Oxy-Hydrogen Burner, F8a recipe generator, F8b fuels/boosts, F10a/b/c tiers, F11a/b/c decor ALL merged; main (Smart Pump) merged in + PVC Smart Pump; kiln generator now spares `kiln_firing/redstone/`; client + Sable load clean (0aee39ee). Left: Compressed Gas Compressor (F6a left `COMPRESSED_LAYOUT`), F12 Ponder + advancements, version 1.0.41, CLAUDE.md system table row, merge to main. Oxygen boost for Blast Furnace/Bessemer skipped (no fluid input).
Final wave (2026-12-08, after the user's new CLAUDE.md rule: main agent by default, 2-4 subagents): main (token diet) merged into fluid-expansion (FE generator bullets now live in `guide/generated-files.md`, CLAUDE.md table row added); Opus did the 22 `advancement/fluids/` advancements + `FluidExpansionAdvancements` (4 code triggers: corroded, chlor_alkali, oxy_hydrogen, blazesteel_by_torch = fan current through a lit burner), Compressed Gas Compressor, version 1.0.41; two Sonnet agents wrote Ponder (fe-f12a `Fluid*` tag `fluids`, fe-f12b `Chem*` tag `fluid_chemistry`, package `fluids/ponder/`). Merged into main 2026-12-09 (fdd4333f, v1.0.41), worktree and branch deleted; visuals, Ponder framing and JEI pages not checked by eye.

**Why:** user wants "a lot more fluids, a lot more bronze/cast iron/steel blocks and machines, and more recipes with existing machines (like distillation column)".
**How to apply:** existing `createevenmorerecipes:sulfur` tag (Brimstone) is the sulfur to use; coordinate with [[redstone-synthesis-plan]] (Sulfur/Quicksilver) and [[smart-pump-plan]]. Blazesteel gate + no-infinite-metal still hold. Related: [[distillation-update-plan]], [[industry-line-plan]], [[foundry-tier-plan]], [[quartz-update-plan]].
