---
name: blazesteel-tier-plan
description: "User's design decisions (2026-12-03) for the Blazesteel metal tier above Steel; built and merged into main"
metadata:
  node_type: memory
  type: project
  originSessionId: 14dc185f-21ae-4028-8a01-6b284b460250
  modified: 2026-12-03T23:13:15.154Z
---

**Blazesteel**, a fifth metal above Steel. The user decided on 2026-12-03:

- Blend recipe (superheated Mixer): 4 Steel Ingots + 2 Netherite Scrap + 4 Blaze Powder + 1 Ignition Core → 1 Blend. The user asked Claude to design N as a complex processing line; it became the Ignition Core line.
- Gate approach A: Blend → 4 ingots only through Bulk Fluxing (Ultra). No new recipe type or mixer mixin.
- Material grade 8. ALL Blazesteel boilers (not just compressed) need Ultra heat.
- Blazesteel is meant as an ingredient in future machine tiers (not done yet).

Status 2026-12-03: all 6 phases built and committed on branch `worktree-blazesteel` (worktree `.claude/worktrees/blazesteel`), version 1.0.14. Merged into main as 6f22a7f; worktree and branch removed 2026-12-04.

**Why:** progression tier gated by Ultra heat.
**How to apply:** check `git log main` for whether it was merged before acting; future machine tiers should use `c:ingots/blazesteel` / `c:plates/blazesteel`.
