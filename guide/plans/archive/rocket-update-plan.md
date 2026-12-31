---
name: rocket-update-plan
description: "TaCZ rocket launcher expansion plan (planning 2026-12-10): Rocket Mechanism, launcher tiers, rocket types; decisions made, not built"
metadata:
  node_type: memory
  type: project
  originSessionId: fabae760-2e59-4f7a-b9d9-96057ebe3dc0
  modified: 2026-12-11T01:43:44.434Z
---

Planning 2026-12-10, not built. Expands TaCZ rockets (base TaCZ has RPG-7 with `tacz:rpg_rocket`; we only have `cast_iron_40mm_launcher`, a reskinned M320, in `tools/tacz/gen_tacz_arsenal.py`).

Decisions:
- One launcher per rocket type (data-pack only, no mixins), because TaCZ puts explosion/speed/gravity in the gun data, not the ammo.
- Block destruction only for the Siege Mortar and Demolition rockets; all other rockets hurt entities only.
- A new gated Rocket Mechanism (plus Rocket Motor / Warhead Casing sub-parts) is needed by every rocket and launcher recipe (Thermal-gate family).

Proposed content: ~8 launchers (Bronze Tube, Cast-Iron Bazooka, Steel Multi-Launcher, Tool Steel Guided, Blazesteel Thermal, Titanium Carbide Anti-Armor, Red Alloy Cluster, Siege Mortar), matching rocket types (HE, incendiary, cluster, AP, smoke/flare, Fan, firework), attachments (sight, blast shield, bipod), Rocket Assembly Table / Deployer + turret ties, Ponder, JEI, advancements.

**Why:** user loves extra content; wants more rockets, launchers and a mechanism.
**How to apply:** build via guide/systems/tacz.md "TaCZ Arsenal"; follow [[finished-updates]] conventions, update guide + lang, run check_all.py --fast.

## Progress (2026-12-10)
- Worktree `../createevenmorerecipes-rocket`, branch `rocket-update`. Stage 1 (parts + Thermal-gated Rocket Mechanism) committed 95193076.
- User decided: Guided and Cluster rockets are real Java projectiles (mixin steering of EntityKineticBullet; mixin on ExplodeUtil.createExplosion spawning own bomblet entities). Stages run one at a time: 2 launchers+rockets, 3 Java behaviors, 4 attachments, 5 Create integration, 6 JEI/Ponder/advancements/guide/v1.0.45.
- Generator: `tools/tacz/gen_rockets.py` (add launcher/rocket functions there).

## Built (2026-12-10) — all stages committed on branch `rocket-update` (d7a845e3), NOT merged
- 9 launchers + 9 rockets, 4 attachments, Guided (mixin steering) + Cluster (mixin + bomblet entity), JEI info, 2 advancements; boot test passes, mixins applied. Not checked by eye (RPG-7 model has no attachment slots).
- Skipped: Ponder, Rocket Assembly Table, turret, Multi-Launcher Java drum (data-only). Pre-existing generator drift on main (gen_ponder_lang, gen_blast_furnace) fails `check_all.py` generated step.
- Merge into main pending user OK (main tree shared with other sessions).
- MERGED into main 2026-12-10 (eaf6c097); worktree and branch deleted. CLAUDE.md gate-list note left as uncommitted edit on top of other session's CLAUDE.md edit.
