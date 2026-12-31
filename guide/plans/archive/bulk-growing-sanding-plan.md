---
name: bulk-growing-sanding-plan
description: "Two new fan types, Bulk Growing (sapling catalyst) and Bulk Sanding (dead bush catalyst): built and merged into main (011a2ed) 2026-12-04"
metadata:
  node_type: memory
  type: project
  originSessionId: dab7e5f4-2f99-4fb4-a82e-be61053a2704
  modified: 2026-12-05T02:57:10.921Z
---

Built and merged into main (011a2ed), game-tested (freeze, sanding, growing items all pass); not yet tried in the client. Kelp/sugar cane excluded (their position makes the current Splashing/Sweetening). User's decisions:

**Bulk Growing**: catalyst tag `fan_processing_catalysts/growing` = `#minecraft:saplings` + potted saplings.
- Only the FIRST sapling in the stream (the one that starts the Growing segment) is frozen: never ages (BlockStateRandomTickMixin cancels its random ticks; bone meal still works).
- Saplings further along the stream get 2x growth (extra random ticks at the gamerule rate) × half the Fan Extension boost.
- Half boost: extension tiers 2/4/6 map to 1.5x / 2x / 3x for Growing (1.5 = 50% chance of an extra step). Top = 6x total growth.
- Baby animals (AgeableMob, incl. villagers) and tadpoles age at the same 2x–6x.
- Also speeds every random-tick plant in the stream: crops, stems, cactus, bamboo, berries, nether wart, cocoa, vines, chorus (tag `fan_growable`).
- Item recipe type `createevenmorerecipes:growing`: stone → mossy variants, dirt → grass block, seeds → crops.

**Bulk Sanding**: catalyst = dead bush + potted dead bush. Dead bush craftable: leaves center, 4 sticks around (plus shape).
- Recipe type `createevenmorerecipes:sanding`: rose quartz → polished rose quartz; copper oxidation back one stage; unwaxing. Full fan boost.
- ALSO runs Create's `sandpaper_polishing` recipes (user accepted that this lets rough gems be polished in bulk).
- Light abrasion damage to entities. Advancements for both types.

Both: JEI categories, distinct air particles, Fan Extension goggle tooltip shows the Growing boost.

**Why:** user wants more fan processing types; loves extras (see [[blazesteel-tier-plan]] for the pattern).
**How to apply:** build in a worktree with Sonnet subagents; mixin work (sapling freeze, block ticking in AirCurrent) on Opus.
