---
name: industry-2-plan
description: "Industry II (Heavy Industry) plan, 2026-12-12: 20 features, 70% Steel/Blazesteel + 30% Cast Iron stepping stones; branches off Iron Works + Steel Works; BUILT and merged into main (Merge industry-2, b0905da0a); archived 2026-12-19"
metadata:
  node_type: memory
  type: project
  originSessionId: 6a66218c-30f1-46b6-92de-e8f750ad38a1
  modified: 2026-12-12T13:05:43.668Z
---

Industry II: Heavy Industry. Expands `industry/` (guide `guide/systems/industry.md`). Decided with the user 2026-12-12: 70/30 = share of new features (14 Steel/Blazesteel, 6 Cast Iron); nothing that Iron Works or Steel Works already has; branch off after both (see [[finished-updates]]). Built and merged (see git log, guide/systems/industry2.md).

**Why:** the user wants more Industry content and a Cast Iron on-ramp so the Industry line is reachable before Steel.

**How to apply:** before each item grep the Iron Works / Steel Works / Oil Works / Revolution guides for the same block id (a duplicate registration crashes boot, as with `steel_catwalk`). Verify first: Heat Pipe vs Revolution heat recovery; how much of Iron Works is really built (its guide status line looks stale).

## Steel / Blazesteel (14)
Column levels (each a `DistillationLevel` implementer): 1 Side-Draw Tray (filtered tap), 2 Pump-Around Segment (reflux loop bonus), 3 Packed Bed Segment (chance of bonus fluid), 4 Reboiler Segment (Superheated cracking on Heated fuel at a speed penalty), 5 Column Controller (comparator/redstone pause + throttle).
Heat/cold: 6 Heat Pipe + Manifold, 7 Compressed Heat Exchanger (serves up to 4), 8 Compressed Cryo Chiller + Cryogenic Trap.
Metal: 9 Continuous Caster (90 mB per ingot rule, no infinite metal), 10 Blazesteel Tempering Bath (Tempered Blazesteel grade; Blazesteel gate stays Bulk Fluxing only), 11 Compressed + Smart Flare Stack (lossy waste Fuel Gas into a Heat Exchanger).
World: 12 Asphalt Paver + Road Markings + Road Roller, 13 Enchantment Press, 14 Steel decor II (door, hatch, pipe rack, industrial lamp, hazard stripes, chimney, water tower).

## Cast Iron (6)
15 Pot Still (3 levels max, Heated only), 16 Cast Iron Heat Exchanger (coal/coke/charcoal, Heated only), 17 Cast Iron Smelter Pot (non-steel alloys), 18 Cast Iron Flare + Smokestack set, 19 Cast Iron decor set, 20 Sluice + Settling Tank (early Tar/Slag separator).

## Rules
Thermal gate (Cast Iron items contain plates/flanges via gated tags), no infinite metal, hand-copied numbers in lang/JEI/guide change together, Ponder + JEI page + advancement per machine, Display Sources. Run `check_all.py` (no `--fast`) and `check_boot.py`.

## Build plan (CLAUDE.md model rules)
Large update: worktree, 2-4 subagents. Main agent/Opus: Heat Pipe, Column Controller, Reboiler (mixin/cross-system). Sonnet agents: independent BE/renderer/JEI/Ponder chunks. Haiku: bulk asset JSON + `check_assets.py`. Package `industry2/`, holder `Industry2`, client `industry2/client/Industry2Client`, advancement root `advancement/industry2/root`.

## Status 2026-12-12
Branch `industry-2` (worktree .worktrees/industry-2) holds A (column levels, Compressed Heat Exchanger / Flare Stack, root + advancements), B (Cast Iron set) and C (world/decor) merged; NOT merged into main. check_boot passes; check_all fails only mixins (known FluidTankItemMixin false positive) and generated (gen_rockets missing run dir, gen_ponder_lang drift: not confirmed pre-existing). Not built: Column Controller, Heat Pipe/Manifold, Continuous Caster, Tempering Bath, Smart Flare Stack, Ponder. Worktrees industry-2-b / -c still exist. Not checked by eye.
