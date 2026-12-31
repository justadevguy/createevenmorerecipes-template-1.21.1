---
name: grand-multiblocks-plan
description: "Grand Multiblocks plan, 2026-12-19: 18 distinct 3D structural multiblocks across Frontier, Cast Iron, Steel, Titanium and Blazesteel in package multiblocks/ (do NOT touch industry3/frame/ FrameTier), planned in 5 sequential chats; BUILT and merged into main as one update (v1.0.71, merge e821c9bd4), see guide/systems/grand-multiblocks.md; archived 2026-12-19"
metadata:
  node_type: memory
  type: project
  modified: 2026-12-19T17:47:10Z
---

Grand Multiblocks, planned 2026-12-19 with the user.

## User decisions (2026-12-19)
1. **All 18 multiblocks are in.**
2. **Fresh worktree:** `.worktrees/grand-multiblocks-1` (branch `grand-multiblocks-1`, branched off `main` at `93c1a39d6`, `Merge branch 'industry4-4'`, v1.0.70).
3. **Pressure Autoclave Vat uses Titanium** (do NOT wait on Fortified Steel 5b/5c; optional Fortified hatch upgrade later).
4. **Deep-Core Rig (Orbital/Deep-Core Material Silo) stays 0 metal multiplication** (consumes Drill Heads, Coolant and heavy SU to pull deep rock, slag, mineral water, brine/crude traces; zero free ingots or ore dusts).

## Collisions to avoid (checked 2026-12-19)
- Do **NOT** touch `industry3/frame/` (`FrameTier`, `FrameMachine`, `FrameControllerBlockEntity`): Industry IV chat 7 plans to add Carbon Steel & Titanium frame tiers to the 18 Industry III multiblocks.
- Active worktree `../industry4-4` (branch `industry4-4`): uncommitted WIP for Industry IV chat 4 (`wire_drawing_bench`, `shot_peening_cabinet`, `tube_mill`, `ultrasonic_flaw_detector`, `isothermal_forge`). Expect merge conflicts only in `en_us.json`, `mineable/pickaxe.json`, `gradle.properties`, `CreateEvenMoreRecipes.java`, JEI class — rebase onto `main` before merging.
- Supercompressed `5b` (Fortified parts/decor/Bearing Kit/Gearset) and `5c` (8 Cast Iron Supercompressed machines) remain: do not duplicate them.
- Industry II unbuilt leftovers (`Continuous Caster`, `Blazesteel Tempering Bath`, `Column Controller`, `Heat Pipe/Manifold`, `Smart Flare Stack`): do not duplicate those names.
- Re-check every new block/item id with `python3 tools/reg_find.py <id>` before registering.

## Core architecture (`multiblocks/`)
- **Passive shells, single ticking controller:** frame walls, arches, hatches, glass and coils have NO ticker (most have no `BlockEntity`). Only the Controller ticks, and only while forming or processing.
- **Dirty-flag scanning:** structure validation runs on neighbour change, wrench right-click, or a 20-tick lazy check while unformed. Once formed, caches `Bounds`, hatch positions and tier multiplier.
- **Shared hatches (reused across all structures):** Item Input Hatch, Item Output Hatch, Fluid Input Hatch, Fluid Output Hatch, Kinetic Input Port (accepts shaft rotation directly), Maintenance Hatch (consumes Lubricant / flags wear into Maintenance), Redstone Control Port (comparator + pause/throttle), Structure Projector (ghost preview / missing-block hologram).
- **Extras:** Wrench/Projector ghost preview with exact missing-block counts in goggles; tiered hatch upgrades (Cast Iron -> Steel -> Titanium -> Blazesteel) that upgrade only the hatch/port blocks; Display Source + Comparator on every controller; JEI multiblock layer-by-layer preview category; advancements; Ponder scenes by tier; generator `tools/multiblocks/gen_multiblocks.py`.
- **Cross-system rules:** Thermal gate on Thermal-gated controllers/hatches; `createevenmorerecipes:gated/<form>/<metal>` for gated metal inputs; Blazesteel only via Bulk Fluxing; no infinite-metal loops (10x crushed ore hard cap, no downgrades, no `c:dusts/*` intermediates); Frontier multiblocks use zero Bronze/Cast Iron/Steel/Thermal inputs; `SableCompat` for any player/entity/distance check mixed with block positions.

## The 18 multiblocks

### Tier 1 — Frontier / Early Industrial (Pre-Bronze)
1. **Charcoal Pit Mound** (3x3x3 to 5x5x5 dirt/brick-capped hollow mound): slow fuel-free logs -> Charcoal + Wood Ash + trickle of Creosote.
2. **Brick Lime Kiln** (3x4x3 arched brick chimney): bulk limestone/calcite/shells/marble -> Lime + byproduct gas.
3. **Timber Dry-Kiln Shed** (3x3x5 slatted plank shed + fan port): passive + fan-accelerated drying of logs, mud bricks, clay, kelp, plant bundles.

### Tier 2 — Cast Iron & Brass (Mid Industrial)
4. **Rotary Drum Kiln** (3x3x7 horizontal inclined cylinder + Kinetic Port): continuous cement/clinker, calcination, refractory brick firing.
5. **Cupola Melt Tower** (3x5x3 Cast Iron cylinder with tuyere ports): bulk early-metal scrap remelt & slag tapping (strictly 1:1, no loops).
6. **Cooling Tower** (5x6x5 hyperbolic-tapered concrete/Cast Iron chimney): high-volume Hot Water / Exhaust Steam condenser -> Water/Brine.
7. **Bulk Silo Complex / Grain Elevator** (3x3x6 to 5x5x12 modular tower): huge dry-bulk storage with bottom auger unloading + comparator fill readout.

### Tier 3 — Steel & Chemical (Heavy Industrial)
8. **Vacuum Degassing Chamber** (3x3x4 Steel vessel + Vacuum Pump port): batch degassing & solvent stripping (feeds Degassed Steel Billet at scale + Noble Gas/Solvent recovery).
9. **Multi-Stage Fractionation Column** (3x3x8 to 3x3x16 Steel tower with bubble-cap layers): 4-8 parallel side-draws straight to Fluid Output Hatches.
10. **Electrolytic Tankhouse** (5x3x7 roofed hall of electrode cells + busbars): parallel-cell brine/alumina/copper/water electrolysis.
11. **Industrial Greenhouse Dome** (7x5x7 glass/Steel arch dome + irrigation port): climate-controlled crops/saplings/kelp/mushrooms using Liquid Fertilizer & Fertile channel.
12. **Biological Wastewater Basin** (5x2x7 sunken concrete basin with aerator paddles): Sewage / Black Liquor / Acid Mine Drainage -> clean Water + Sludge + Biogas/Methane.

### Tier 4 — Titanium (High Tech)
13. **Cryogenic Air Separation Plant (ASU)** (5x7x5 insulated cold-box tower): air + power -> Liquid Oxygen, Liquid Nitrogen, Argon (feeds Industry IV VAR), trace Noble Gases.
14. **Rotary Ore Beneficiation Trommel** (3x3x7 sloped Titanium drum + wash spray bar): high-throughput ore washing/sorting (strictly obeys 10x cap, outputs slag/tailings).
15. **Pressure Autoclave Vat** (3x3x5 thick-walled Titanium vessel): large-batch high-pressure leaching, curing, vulcanizing, Tempering Bath scaling (optional Fortified Steel hatch upgrade later).

### Tier 5 — Blazesteel & Endgame
16. **Rotary Fusion Kiln / Sinter Plant** (5x4x9 lined furnace with dual heat ports): high-throughput Bulk Fluxing / Ultra-heat sintering (Blazesteel remains Bulk-Fluxing gated).
17. **Large Steam Turbine Hall** (3x4x9 casing hall with rotor shaft + condenser end): mega SU generator from Steam / Superheated Steam.
18. **Deep-Core Material Silo (Automated Quarry Rig)** (5x9x5 steel derrick frame over bedrock/ore vein): consumes Drill Heads, Coolant & heavy SU for deep rock, slag, mineral water, brine/crude traces (**0 metal multiplication**, no free ingots/ore dusts).

## Sequential chat split
1. **Chat 1 — Core framework & shared hatches:** `multiblocks/` controller/pattern matcher, dirty-flag scanner, shared hatches (item/fluid/kinetic/maintenance/redstone), Structure Projector ghosts, `tools/multiblocks/gen_multiblocks.py`, JEI multiblock preview category.
2. **Chat 2 — Frontier & Cast Iron (7):** Charcoal Pit Mound, Brick Lime Kiln, Timber Dry-Kiln Shed, Rotary Drum Kiln, Cupola Melt Tower, Cooling Tower, Bulk Silo Complex.
3. **Chat 3 — Steel & Chemical (5):** Vacuum Degassing Chamber, Multi-Stage Fractionation Column, Electrolytic Tankhouse, Industrial Greenhouse Dome, Biological Wastewater Basin.
4. **Chat 4 — Titanium & Blazesteel (6):** ASU, Beneficiation Trommel, Pressure Autoclave Vat, Sinter Plant, Large Steam Turbine Hall, Deep-Core Rig.
5. **Chat 5 — Polish & extras:** tiered hatch upgrades, full Ponder scenes, advancements audit, `python3 tools/check_all.py`, `python3 tools/check_boot.py --sable`.

## Related
- [[industry-4-plan]], [[supercompressed-plan]], [[industry-3-plan]], [[industry-2-plan]], [[finished-updates]]
