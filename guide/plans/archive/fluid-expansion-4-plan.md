---
name: fluid-expansion-4-plan
description: "Fluid Expansion IV plan, 2026-12-20: four processing lines (cryogenic air, biorefinery, electronics chemistry, glass/ceramics/fibre), 26 features in 5 sequential chats; package fluids4/; chats 1-3 DONE 2026-12-20 (chat 3 merged as v1.0.115), chat 4 merged 2026-12-20 as v1.0.120, chat 5 DONE 2026-12-20 merged as v1.0.123 (plan complete)"
metadata:
  node_type: memory
  type: project
  chat_topic: FluidExpansion
---

Planned 2026-12-20 (`/plan-update More fluids (Fluid Expansion IV), big processing lines`). Builds on FE1-FE3 (`fluid-expansion.md`, `fluid-expansion-2.md`, `fluid-expansion-3.md`), `grand-multiblocks.md`, `industry3.md` (frame machines), Distillation, Supercompressed (`compressed.md`). Package `fluids4/` (holder `FluidExpansion4`, one sub-holder per chat, client `fluids4/client/`, JEI `compat/jei/fluids4/`), generators `tools/fluids4/` (copy the `tools/fluids3/` pattern: `fe4_fluids.py` table -> `gen_fe4_core.py`, `gen_fe4_<line>.py`), guide `guide/systems/fluid-expansion-4.md` (add to `guide/README.md` in chat 1), advancement root `fluids4/root`. Target ~80 fluids.

## User decisions
- All four lines: cryogenic air, biorefinery + oleochemicals, electronics chemistry, glass/ceramics/fibre.
- Form: **mixed** - each line has one Grand Multiblock plant as centrepiece, fed by 3-5 small or frame machines for intermediate steps.
- Plan approved as presented (stretch items 5, 11, 17, 22 droppable).
- Model + effort per chat are my suggestions.

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1 DONE 2026-12-20, merged as v1.0.110 (see guide fluid-expansion-4.md):** (1) FE4 foundation (fluid table, ~20 air / noble-gas fluids, tags, root advancement, guide); (2) Air Intake Compressor (liquid air, Cold Plate boost); (3) Cryogenic Air Separation Plant (Grand Multiblock; N2 / O2 / Ar / Ne / He / Kr / Xe); (4) Noble Gas Adsorber (Kr, Xe); (5) Noble Gas Discharge Lamps (placeable fluids, glow decor; STRETCH).
2. **Chat 2 DONE 2026-12-20 (branch fluids4-chat2; see guide fluid-expansion-4.md "Chat 2 as built"), Biorefinery + oleochemicals:** (6) Oil Expeller; (7) Fermentation Bank (ethanol, with Distillation); (8) Transesterifier (biodiesel + glycerol); (9) Biorefinery Complex (Grand Multiblock chaining 6-8); (10) Saponifier (soap, glycerin); (11) Bioplastic Polymerizer (PLA / bio-PE; STRETCH).
3. **Chat 3 DONE 2026-12-20, merged as v1.0.115 (branch fluids4-chat3; see guide "Chat 3 as built"), Electronics chemistry:** (12) Siemens Reactor (silicon purification); (13) Photoresist Coater + Lithography Cell; (14) CVD / Doping Chamber (uses chat 1 gases); (15) Wet Etch Bench (reuse Acid Etching); (16) Semiconductor Fab (Grand Multiblock); (17) Wafer and Chip items feeding Circuit/Redstone recipes (STRETCH).
4. **Chat 4 DONE 2026-12-20, branch fluids4-chat4, merged as v1.0.120, Glass, ceramics and fibre:** (18) Float Glass Line (Grand Multiblock, Molten Glass -> Float Pane); (19) Glaze Sprayer + Ceramic Kiln line; (20) Fibre Spinneret (nylon / polyester / fibreglass); (21) Dye Vat (Paints -> textile dyes); (22) Composite Press (STRETCH).
5. **Chat 5 DONE 2026-12-20, merged as v1.0.123 (branch fluids4-chat5), Twins, decor, polish (Sonnet medium; haiku agent for bulk decor JSON, sonnet agent for Ponder):** (23) Compressed twins of the main machines (8x pattern from FE3, `fluids3/Tiered`); (24) Supercompressed twins (`check_supercompressed.py` `PENDING` stays empty); (25) Decor sets (glass, ceramic tiles, lamps, line pipework); (26) Ponder (~8 scenes), JEI info pages, advancements audit, guide + `gen_guide_toc.py`, `check_all`, `check_boot --sable`.

## Extras to fold in per chat
JEI info page per line, generic `FluidMachineDisplaySource` on every new machine, a few placeable fluids, 2-3 advancements, lang, guide section, `check_all.py` per chat; Ponder only in chat 5. Event-driven caching, no area scans.

## Rules that bite
No metal output (silicon, chips, glass, fibres only). Thermal gate on Bronze / Cast Iron parts, Chemical Mechanism on Steel chemistry, gated metal tags. Gases need pressure-rated tanks. Liquid Oxygen and Dry Hydrogen keep their single producing recipe (the Plant makes gaseous O2 only). HF steps need PTFE C3 corrosion. Biodiesel is a fuel row, never Ultra heat; Blazesteel / Oxy-Hydrogen gates untouched. Machine-pumped fluids go into `OWN_NATURAL_FLUIDS` in `tools/check_progression.py`. Lang-writing generators append after the ponder block: run `gen_ponder_lang.py` last. Never re-register a fluid id.

## VERIFY before building
- Chat 1: how the Grand Multiblock hatch API takes new fluid hatches and recipes (`grand-multiblocks.md`); `python3 tools/reg_find.py <id>` for air / noble-gas / glass / fibre ids (helium, argon, neon, ethanol, biodiesel, molten glass, nylon already appear in FE1-FE3 sources; acetylene, lithium, glycerol did not).
- Chat 5: whether Compressed twins reuse `fluids3/Tiered`.
- All: `reg_find.py` on every new id before building (Millworks-style id clashes happened before).

## Why
User wants 15+ features and big processing lines; no mixins and no new gate, so Sonnet throughout (no Opus). Chat 1 first because chats 3 and 4 use its gases. Related: [[fluid-expansion-3-plan]], [[finished-updates]], [[industrial-logistics-plan]].

## Chat 1 as built (facts the guide lacks)
- The Cryogenic Air Separation Plant (Grand Multiblock `air_separation_plant`) and an Air Intake already existed, so chat 1 extended them: 4 new Plant recipes, 8 fluids, Air Prepurifier + Noble Gas Adsorber (non-kinetic `GasBedBlockEntity`, Kind enum). Cold Plate boost, Discharge Lamps (Neon Tubes exist) cut.
- Grand Multiblock recipes allow max 2 fluid outputs and 2 fluid inputs. Chat 3/4 overlap: Float Glass Line already is an Industry III frame machine, Soap Works too; check `FrameMachine.ALL` before planning those. Many things already exist: grep `reg_find.py` before each feature.
- `check_generated`: a generator editing `mineable/pickaxe.json` must leave it exactly as gen_extensions sorts it (copy the throwaway result with `--keep`); run `gen_ponder_lang.py` after any lang-writing generator.

## Chat 2 as built (facts the guide lacks)
- Seed Oil Press, Fermentation Hall, Soap Works, biodiesel and Glycerin already existed, so chat 2 added 3 frame machines (Oil Expeller, Transesterifier, Bioplastic Polymerizer: one `FrameMachine` line each plus rows in `gen_industry3_assets.py` RECIPES), the Biorefinery Complex (Steel Grand Multiblock: `MultiblockDef` + `GrandMultiblocks` wall list + `gen_multiblocks.py` MULTIBLOCKS/WALLS/wall_recipes/recipes), 6 fluids, Press Cake + PLA Pellets (`fluids4/bio/Bio`). Fermentation Bank and Saponifier became extra rows of the Fermentation Hall and Soap Works; Bio-PE cut.
- Limits: a frame recipe has ONE fluid input; an item recipe (frame and Grand) at most 9 item inputs (`check_limits`). Chat 3 / 4 should do the same: a new frame machine is 1 Java line + generator rows, cheaper than a bespoke block entity.

## Chat 3 as built (facts the guide lacks)
- Nothing silicon-based existed, so built from scratch: 5 frame machines (Siemens Reactor, Photoresist Coater, Lithography Cell, Doping Chamber, Wet Etch Bench), Semiconductor Fab (Titanium Grand Multiblock, only source of Microchip / Logic Chip), 7 fluids, 13 items (`fluids4/chips/Chips`, generator `gen_fe4_chips.py`), chips craft Repeaters / Comparators / Observers / Daylight Detectors (feature 17 kept small, no circuit item).
- `gen_fluid_recipes.py` fails on fluid loops: the HCl <-> Trichlorosilane recycle is in its `LOOPS_OK`; do the same for any recycle that loses fluid per pass. Frame item recipes max 9 inputs (hit it with sand reduction). Chat 4: Float Glass Line, Tunnel Kiln (Glaze) already exist as frame machines; reg_find first.
- check_boot prints one benign `server.properties` error in a fresh worktree run dir.

## Chat 4 as built (facts the guide lacks)
- Float Glass Line, Tunnel Kiln, Nylon / Polyester Melt, Fiberglass, Glass Fibre Mat, Optic Lens already existed: chat 4 added 4 frame machines (Glaze Sprayer, Fibre Spinneret, Dye Vat, Composite Press), 3 fluids, 8 items (`fluids4/glass/Glass`), the Float Glass Plant (Steel Grand Multiblock) and extra rows. Dye Vat = Mordant + dye (wool) and paint (carpet), no new textile-dye fluid. Chat 5 can use Composite Panel, Ceramic Tile, Float Pane for Compressed twins and decor (ceramic tile / glass sets).
- Merge conflict hit in lang (en_us.json) when merging main: generated, resolve by taking main's and rerunning the generators.

## Chat 5 as built (facts the guide lacks)
- Frame machines already have Compressed/Cast Iron/Titanium/... tiers and Grand Multiblocks have none, so the only twins were the two gas beds (Compressed via `fluids3/Tiered`, Supercompressed as two `AUTO` rows in `gen_supercompressed.py` + `SupercompressedMachines4b`). Lamps were not built (Argon Lamp, Krypton Glass, Neon Tubes, Xenon Floodlight exist; Cleanroom Panel exists). One Ponder scene only (frame / Grand scenes are registered on every controller; `Fluids3SceneKit` made public).
- Merge conflicts again in en_us.json and slabs/stairs/walls tags: take main's, rerun `gen_fe4_tiers.py`, `gen_supercompressed.py`, `gen_fe4_decor.py`, `gen_ponder_lang.py`.
