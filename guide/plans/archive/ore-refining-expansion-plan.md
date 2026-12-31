---
name: ore-refining-expansion-plan
description: "Ore refining expansion (16 features, 8 stages): Pure tier + Centrifuge, molten casting, forced Tailings, alloy slurries, gem line; user decisions from 2026-12-04"
metadata:
  node_type: memory
  type: project
  originSessionId: 3284de8c-9b80-4e41-8e2c-3a0e0cce078e
  modified: 2026-12-04T22:49:27.073Z
---

Ore refining expansion, planned 2026-12-04. User's complaint: the line is hard to automate but once done "there's nothing left".

User decisions:
- All 16 features, built in stages.
- Tailings MUST be piped out (machines stall when the tailings tank is full; no voiding).
- Add the Centrifuge as a real kinetic block (plus a Compressed Centrifuge).
- Include the gem line.
- Yield only from mined ore: NO infinite/renewable metal source. The original "Sediment" idea was replaced by Tailings Reclamation (recovers traces from tailings, which come from ore).

Key constraints carried in: Blazesteel slurry/crystal may only become ingots through Bulk Fluxing (the Ultra gate); no recipe may let a product loop back into its own input (no gem → dust, crystal → dust).

Stages: 0 committed recipe generator, 1 Brimstone/Etching Acid/Tailings/Slag uses/coal byproduct, 2 Centrifuge, 3 Pure tier + traces + Flawless, 4 molten metals + molds, 5 settling + reclamation, 6 alloy slurries, 7 gem line, 8 advancements/Production Port/JEI ladder/docs.

Related: [[blazesteel-tier-plan]], [[network-tier-plan]]

Status 2026-12-04: all stages built, merged into main as 70997d9, version 1.0.17. Not yet checked in a live client (the runClient launch was blocked by the permission check); models/textures only verified by tools/check_assets.py and previews.
