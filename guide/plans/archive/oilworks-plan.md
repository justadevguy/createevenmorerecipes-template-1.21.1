---
name: oilworks-plan
description: "Oil Works (\"refinery update\", v1.0.43): scope decisions, build status, worktrees merged into main 2026-12-09 (7fa27c56)"
metadata:
  node_type: memory
  type: project
---

Started 2026-12-09. Builds on [[fluid-expansion-plan]] and [[maintenance-update-plan]]. Spec: `guide/systems/oilworks.md` (agents append "Sn as built").

User decisions:
- Name **Oil Works** (package `oilworks/`, advancement root `oilworks/root`). "refinery" is Ore Refining, never reuse it.
- Taken: FCC + Reformer baseline, Coker, Desalter, Vacuum Segment, Amine Treater, Fuel Blending Tank; Tar Sands + Natural Gas, Offshore Platform, Pipeline kit; Fuel logistics + Gas Turbine, Materials from oil, Safety mechanics. DECLINED: Weapons and tools (Molotov, Napalm, incendiary ammo, flamethrower).

Status (2026-12-09): ALL BUILT on branch `oilworks` (worktree `.worktrees/oilworks`, HEAD f6b3175a, version 1.0.43): O0, O1, S1-S4 merged, O8 done (recipes, advancements, JEI info, Ponder tag + 6 scenes, guide). `check_all.py` passes, build jar ok, headless game-test server boots and all recipes parse (only the old Titanium reacting parse errors remain, from main). Nothing checked by eye in a client; no mixins added.
**Merged** into main as 7fa27c56 (also brought in the Uses update). Branches oilworks / fluid-expansion-uses and the oilworks worktree are deleted. The other session's dirty drivetrain / catwalk / hardware work was committed first as WIP 7ca00f25. Main does NOT boot: `Duplicate registration steel_catwalk` (HardwareStructural.STEEL_CATWALK vs SteelDecor.STEEL_CATWALK), from that WIP, not Oil Works; left for the user / that session.
Open points: Routed Fuel Blending Tank is inert (no item path); Sour Crude desalting skips Hydrotreater; Hydrant foam reach is x1.5 (12), not 8; Road Paint uses White Dye (no Titanium Dioxide exists); LNG column gives LPG/Fuel Gas/N2/He (not Natural Gas: fluid-loop check).

**Why:** user wants "more uses and machines tailored to oil"; favours many features.
**How to apply:** Dry Hydrogen is Reactor-acid-drying only (a Reformer outputs Crude Hydrogen); `fluids/blender/` is the Inline Fluid Mixer, so the new one is the Fuel Blending Tank; Uses renamed its block `oxygen_injector` (Maintenance owns `oxygen_lance`).
