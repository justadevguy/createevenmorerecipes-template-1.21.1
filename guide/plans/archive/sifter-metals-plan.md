---
name: sifter-metals-plan
description: "Kinetic Sifter metal update (planned 2026-12-05): nuggets only from sifting, 8 new gravels, Steel/Blazesteel Mesh, wet sifting, modded nuggets via tag results"
metadata:
  node_type: memory
  type: project
  originSessionId: 9a96a044-a28c-4dbb-b11c-8680918df7ef
  modified: 2026-12-06T01:28:21.722Z
---

Built and merged into main 2026-12-05 (fast-forward to 172d2fc, v1.0.27; includes per-mesh tray visuals on the sieve). Not pushed. A temporary game test confirmed recipes/advancements load and wet red sand gives gold; the client log is clean. Not checked by eye: the per-mesh trays (and Blazesteel glow, Flywheel swap), Ponder scenes, gravel textures, JEI layout, and the sifted_gold / wet_sifting advancement triggers (game tests can't place a real player).

- The rule changes: sifting may give metal **nuggets only** (never raw/crushed ore, dust, crystals, gems), and no nugget may become an input to the ore line. Nuggets don't currently feed the ladder (checked). The user accepts renewable metal because the mod already makes Veridium/Asurine renewable (`compacting/veridium`, `compacting/asurine`) and mills them into copper/zinc nuggets.
- Features: metal on Iron Mesh and better (String/Netting stay organic); red sand split from sand (gold); soul soil gold; 8 new gravel blocks (Tuff, Deepslate, Blackstone, Calcite, Ochrum, Veridium, Asurine, Crimsite); Steel Mesh + Blazesteel Mesh; wet sifting (water tank, heavy metals x2); modded nuggets (tin, lead, silver, nickel, aluminum, uranium, osmium) via a Java `tag_results` field; Unbreaking/Mending on meshes; generator check; advancements; JEI info; Ponder.
- Decided (user): renewable Veridium/Asurine used to reach the 10x line through Create's `crushing/veridium` (80% crushed raw copper). Fix: our `compacting/veridium` and `compacting/asurine` now make 2 Veridium/Asurine GRAVEL instead of the stone, and new matching compacting recipes make Ochrum (yellow dye) and Crimsite (red dye) gravel. Mined stone keeps Create's crushing and our milling; no Create overrides. The gravels must never become stone again. Veridium Gravel copper goes up to 2x at 50%, so Bronze matches the old 3-nugget route.
- Gravels come from: Tuff and Deepslate/Blackstone through milling (Create's tuff crushing stays for the wheels), Calcite through crushing (Create's calcite milling stays), the 4 Create stones only through compacting.
- Build started 2026-12-05: feature branch `sifter-metals` (from main), worktrees in `.claude/worktrees/`. Round 1 = A (Sifter Java: wet tank, tag_results, steel/blazesteel mesh, steel wire) and B (gravel blocks in `workshop/gravel/Gravels`, `tools/workshop/gen_gravels.py`). Round 2 = C recipes/generator/rule text, H Haiku asset JSON, D1 advancements + JEI info. Round 3 = D2 Ponder. Then review, game test, v1.0.27.

**Why:** the user wants an endless but slow metal source; mining plus the 10x line must stay far better per item.
**How to apply:** branch from main (it holds the v1.0.26 Workshop Ponder work, including the `kinetic_sifter` scene). Update the rule text in CLAUDE.md, `ore-refining.md`, `workshop.md` and `gen_sifter_recipes.py`. Related: [[workshop-update-plan]], [[ore-10x-final-plan]], [[parallel-stage-agents]].
