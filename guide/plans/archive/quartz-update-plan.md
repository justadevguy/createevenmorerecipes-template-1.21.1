---
name: quartz-update-plan
description: "Quartz update (v1.0.38): 10 quartz types (+Black Onyx) early/mid/end, Growth Chamber, budding, Tuning Crystals, decor, Dispatch Core; built + merged into main (b436706b), not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: cdd016c9-b851-49e4-9d2b-32103db213d3
  modified: 2026-12-08T01:23:06.575Z
---

Quartz update, planning started 2026-12-07. User decisions so far:
- All nine quartzes: Rose (logic), Smoky (heat), Frost (cold), Citrine (sun), Storm (electric, via Storm Collector `charging`), Ender (range), Verdant (growth), Ember (existing Blazesteel item, gets Cinder Quartz early step), Prismatic (all).
- Every quartz must have an early, in-between and end-game stage (user's explicit ask).
- Uses: ingredients/tubes, own machines, Tuning Crystals (new CRYSTAL Machine Upgrade kind), decor — all four.
- Crystal Growth Chamber: yes. Renewable budding quartz blocks: yes.
- Shared ladder: Infused -> Polished -> Tube -> Grown Crystal -> Flawless Crystal -> Budding block.

Answered 2026-12-07: Solar Concentrator needs a Thermal Mechanism (Citrine early = lamps + Photocell); Solar Tower and Greenhouse are multiblocks; 1 crystal slot (2 on Compressed); BUILD the Dispatch Core in this update (stock goals, port picking, 3-level chain planning, on the Prismatic Mechanism); add a 10th quartz, Black Onyx (Bulk Haunting; Sound Dampener / Onyx Ward + Silent crystal / Null Field Generator), nothing else.
Stages Q0 foundation, then Q1-Q15 in parallel, Q16 integration; branch quartz-update. Q0 built + merged on quartz-update (821e7077, 2026-12-07), datapack + client load checked, not by eye. Next: Q1-Q15 briefs. Note: Agent-tool worktrees start from an OLD commit (76cba20f), so briefs must tell agents to fast-forward to quartz-update first.

**Why:** user wants lots of content; quartz had only the gem line + Ember Quartz.
**How to apply:** keep rules — no quartz gives metal, clusters stay out of gem-line saw recipes, Solar caps at Superheated, Ultra stays Extreme-Burner-only. Related: [[blazesteel-tier-plan]], [[frontier-update-plan]], [[hardware-update-plan]].

2026-12-08: Q1-Q8, Q10-Q15 merged on quartz-update (Opus wrote the Q11 BlazeBurnerEmberLiningMixin, a3f1e4cd; Q14 merge b2d8d3b5). Q9 Ender still building. Q16 split: JEI info (Sonnet), advancements (Haiku), Ponder growth + devices (2 Sonnet); Opus did progression.md, CLAUDE.md summary, mod_version 1.0.37 (9692a9be). Ender JEI/advancement/Ponder are a follow-up after Q9. Version clash: the unmerged millworks branch also planned v1.0.37.
2026-12-08 later: Q9 + Q16a-e (JEI, advancements, Ponder growth/devices/Ender) merged; tip cdf65312. Fixed on the way: QuartzDecor shared Properties (lamp light lambda crashed mod load since Q2), SolarTower was never hooked into the main classes. Full build OK (1.0.37 jar), game-test datapack load OK. Client launch NOT done (no display: Mac screen asleep). Branch not merged into main yet; ask user before merging.
2026-12-08: user said merge into main as v1.0.38 (Millworks kept 1.0.37). Merged b436706b, branch quartz-update deleted; merged main builds and passes the datapack load test (799 blocks). Client never launched (screen asleep).
