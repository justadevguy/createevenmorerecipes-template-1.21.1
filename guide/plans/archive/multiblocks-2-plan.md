---
name: multiblocks-2-plan
description: "More Multiblocks plan, 2026-12-19: 37 features in 7 sequential chats (Carbon Steel Grand tier, new hatches, efficiency add-ons, 15 new Grand Multiblocks, 6 new Industry III frame machines, Ponder for all); chats 1-6 DONE (v1.0.91, .93, .95, .99, chat 5, chat 6 v1.0.105), next chat 7 (Ponder for Grand Multiblocks, JEI, audit) on Sonnet medium"
metadata:
  node_type: memory
  type: project
  modified: 2026-12-19T00:00:00Z
---

More Multiblocks, planned with the user 2026-12-19 (asked "more multiblocks"). Builds on [[finished-updates]] (Grand Multiblocks `multiblocks/`, guide `guide/systems/grand-multiblocks.md`, generator `tools/multiblocks/gen_multiblocks.py`; Industry III frames `industry3/frame/`, guide `industry3.md`, generator `tools/industry3/gen_industry3_assets.py`). See also [[grand-multiblocks-plan]] (archived).

## User decisions
- **Both families:** new Grand Multiblocks AND new Industry III frame machines.
- **Extras chosen:** new shared hatches/modules, Ponder for all Grand Multiblocks (none exist today), a 6th Grand tier (Carbon Steel), multiblock-to-multiblock links, and "a lot of small improvements to improve efficiency on the new structures (think smokestacks on coke ovens)".
- Carbon Steel tier sits **between Titanium and Blazesteel** (Industry IV order: Titanium < Carbon Steel < Blazesteel), not between Steel and Titanium. Multipliers batch 12 / tank 12 / speed 6; hatch upgrade 6x (Steel 2x, Titanium 4x, Blazesteel 8x).
- Model + effort per chat below are my suggestions, not confirmed.

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, Foundation (Sonnet high) - DONE 2026-12-19, merged as v1.0.91:** (1) Carbon Steel Grand tier (`GrandTier`, `HatchTier`, wall block, Carbon Steel Hatch Upgrade); (2) Parallel Hatch; (3) Relief/Muffler Hatch (vents surplus gas so a structure never stalls, like the frame Relief Hatch); (4) Heat Input Hatch (Heat Pipe feed instead of an adjacent burner); (5) Recipe Lock Hatch.
2. **Chat 2, Links + efficiency add-ons (Sonnet high) - DONE 2026-12-19, merged as v1.0.93:** (6) Link Bus (paired hatches, one structure's output feeds the next; distance via `SableCompat.distanceSqr`); (7) Flue Stack (Smokestack draft above a Grand controller); (8) Lagging Panels (replace wall blocks: less heat/stress or small speed bonus); (9) Economizer Hatch (waste heat out as Hot Water/Steam); (10) Catalyst Basket (consumable, speed only, never yield).
3. **Chat 3, Frontier + Cast Iron structures (Sonnet high):** (11) Salt Pan Flats; (12) Rendering Shed (tallow, bone meal, hides; stretch); (13) Pitch Kiln (logs to tar/pitch); (14) Sawmill Hall (logs to planks + sawdust); (15) Boiler House (Water to Steam, feeds Steam Turbine Hall); (16) Foundry Casting Floor (bulk moulds, strictly 1:1).
4. **Chat 4, Steel + Titanium structures (Sonnet high) - DONE 2026-12-20:** (17) Desalination Plant (Seawater to Water, Brine, Salt); (18) Ammonia Loop (Hydrogen + Nitrogen to Ammonia, chains from the Air Separation Plant); (19) Polymerization Reactor (Ethylene/Naphtha to Plastic Sheet, Polymer Stock); (20) Cleanroom Fab (bulk mechanisms, 1:1); (21) Plasma Vitrifier (slag, sludge, tailings to inert glass/gravel, zero metal).
5. **Chat 5, Carbon Steel + Blazesteel structures (Sonnet high) - DONE 2026-12-20:** (22) Argon Annealing Hall (batch Quench & Temper, 1:1); (23) Hot Isostatic Press; (24) Solar Salt Tower (daytime Superheated Steam for the Turbine Hall); (25) Rocket Assembly Hangar (STRETCH, droppable); (26) Auto-Feeder Hatch (pulls from an adjacent bin); (27) Ash Trap (soot/ash as small byproducts).
6. **Chat 6, Frame machines (Sonnet medium) - DONE 2026-12-20, v1.0.105:** (28) Solvay Soda Tower (TOWER); (29) Contact Sulfuric Line (LINE; stretch); (30) Ostwald Nitric Tower (TOWER); (31) Coal Washery (HALL); (32) Soap Works (HALL); (33) Chlor-Alkali Hall (HALL); (34) Status Lamp (shows a controller's state).
7. **Chat 7, Polish (Sonnet medium):** (35) Ponder scenes for all Grand Multiblocks (about 6 tier scenes + hatch/add-on scenes); (36) JEI info pages for every new hatch/add-on; (37) advancements audit, `check_all.py`, `check_boot.py --sable`, guide + `gen_guide_toc.py`.

## VERIFY before building
- Smokestack draft API and how a Grand controller can read it (`infrastructure.md` I8).
- How the controller scans heat today (for the Heat Input Hatch).
- Whether `HatchTier.canUpgradeTo` depends on enum order (Carbon Steel is inserted before Blazesteel); same for `GrandTier` ordinal uses.
- Cleanroom Fab outputs: no circuit item exists; check `reg_find` for bulk mechanisms (may be limited to Precision Mechanisms).
- Boiler House Steam to Turbine Hall energy must be net lossy (no free SU loop).
- Rocket Hangar vs existing TaCZ rocket machines; Salt Pan Flats vs Evaporation Hall recipes; Rendering Shed vs existing Tallow/hide recipes; Chlor-Alkali Hall vs Electrolytic Tankhouse.
- Re-check every new id with `python3 tools/reg_find.py <id>`.

## Rules and collisions
- Frontier structures: no Bronze, Cast Iron, Steel, Blazesteel or Thermal Mechanism. Cast Iron and up: Thermal Mechanism or a gated input. Carbon Steel/Steel/Titanium recipe inputs use `createevenmorerecipes:gated/<form>/<metal>` tags.
- No infinite metal: Casting Floor, Annealing Hall, HIP, Cleanroom are strictly 1:1, no loops. Efficiency add-ons raise speed only, never output counts, and the total bonus is capped.
- Blazesteel gate: Solar Salt Tower never makes Ultra heat; only Superheated Steam/Molten Salt.
- Sable: any block-position vs entity/distance check through `SableCompat`; run `check_boot.py --sable` in chat 7 and after any mixin (none planned).
- No mixins into Create. `industry3/frame/` is only extended in chat 6 with new `FrameMachine` lines (generator parses them by regex) plus recipes.
- Shared generator/lang/tag/version files, so chats run strictly one after another (no parallel worktrees).
- Frame recipes: Steel-gated, controller contains a Thermal Mechanism, no recipe produces metal, at most 2 fluid outputs.

## Why
User loves extra content and said "more multiblocks" plus "a lot of small efficiency improvements like smokestacks on coke ovens". Grand Multiblocks have no Ponder and only five tiers; the new hatches, add-ons and links make the 18 existing structures better as well as adding 21 new ones.

## How to apply
Run `/chat multiblocks-2` in a new chat for chat 1. Each chat: worktree off main, bump `mod_version`, update `grand-multiblocks.md` / `industry3.md`, run `/finish`.

## Chat 1 notes (done)
- New hatches are extra `HatchRole`s (`gm_parallel_hatch`, `gm_muffler_hatch`, `gm_heat_input_hatch`, `gm_recipe_lock_hatch`), same block/BE classes, 5 tiers each. Muffler vents only the `gases` fluid tag after 100 ticks stalled. Heat Input Hatch reads the block BELOW the hatch; the hatch BE implements `HeatDemander` so a Heat Exchanger chain can end under it. Recipe lock by recipe id (`RECIPE_IDS`).
- Carbon Steel tier exists (`GrandTier`/`HatchTier`, `carbon_steel_hatch_upgrade`, wall `carbon_forge_casing`) but no controller uses it yet; chat 5 must add the `carbon_steel` tier advancement (generator loop in `gen_advancements`/`gen_lang` lists tiers by hand).
- VERIFIED: canUpgradeTo uses ordinals (fine), no GrandTier ordinal uses. Smokestack draft API (Flue Stack, chat 2) NOT yet verified. Not tested in game: parallel/muffler/heat/lock logic, visuals.
- `check_all` full run takes ~3 min on the first run in a fresh worktree (generated check).

## Chat 2 notes (done)
- Link Bus + `gm_link_tool` (Link Tool item), Flue Stack (no block: smokestack column on the shell top via `SmokestackDraft.best`, `MultiblockDef.flueable()`), `lagging_panel` (16th wall, any shell position, +2% x10), Economizer Hatch (5 mB Steam per run of heated structures, drain-only `wasteTank`), Catalyst Basket (tag `gm_catalysts` = Blaze Powder, Glowstone Dust; +25%, 1 item per 8 cycles). Add-on product capped at x1.6 (`ADDON_SPEED_CAP`). Details in `grand-multiblocks.md`.
- VERIFIED: Smokestack draft API (`SmokestackDraft.best/of`, `Draft.pack/unpack`). Not tested in game: link transfer, steam, flue count, visuals. Chat 3 can reuse `HatchRole` additions pattern (3 more roles added same way, generator `HATCH_ROLES` + `hatch_keys` + lang pairs).
- `mod_version` collided with main's 1.0.92 (efficiency-dedup merged meanwhile); sed on macOS needs `sed -i ''`.

## Chat 3 notes (done, merged as v1.0.95)
- Built Salt Pan Flats, Rendering Shed, Pitch Kiln (Frontier) and Sawmill Hall, Boiler House, Foundry Casting Floor (Cast Iron) as plain `MultiblockDef` rows + `gen_multiblocks.py` (4 new walls, recipes = existing machine x4, same ratios). Rocket-style stretch not involved. Pitch is not an item: the kiln makes `tar` fluid.
- FOUND: the fluid `createevenmorerecipes:steam` did not exist (Economizer Hatch and Pressure Cooker Boiler silently produced nothing). Added it as a row in `tools/fluids3/fe3_fluids.py` (gas). Boiler House makes it; Turbine Hall and Cooling Tower condense it back at 90%. Turbine Hall still has no SU output.
- Chat 4 can follow the same recipe: new `MultiblockDef` rows (use `GrandTier.STEEL`/`TITANIUM` and gated tags), walls in `WALLS` + `WALL_IDS`, recipes in `gen_processing_recipes`. Not tested in game.
- Gotcha: `gen_ponder_lang.py` keeps ponder keys at the END of en_us.json, so after `gen_fe3_core.py`/`lang_add` runs the `generated` check fails (gen-drift) until `python3 tools/gen_ponder_lang.py` is run once. First `check_boot` in a fresh worktree logs a harmless server.properties error; run it twice.

## Chat 4 notes (done)
- Built Desalination Plant, Polymerization Reactor (Steel), Ammonia Loop, Cleanroom Fab, Plasma Vitrifier (Titanium) as `MultiblockDef` rows + 5 walls + recipes in `gen_multiblocks.py`. Grand recipes hold at most 9 item entries (repeats count; `check_all` `limits` fails otherwise) and 2 fluids in/out. Cleanroom recipes are copied from `recipe/fabricating/*.json` at generation time (Precision, Logistics, Thermal). No "Polymer Stock" item exists (skipped). Plain Nitrogen gas has no producer (only LNG column), so the Ammonia Loop takes Liquid Nitrogen.
- Chat 5 still must add the `carbon_steel` tier advancement (generator tier lists in `gen_advancements` and `gen_lang` are hand-written; both lack carbon_steel). Not tested in game.

## Chat 5 notes (done)
- Built Argon Annealing Hall, Hot Isostatic Press, plus an EXTRA Cementation Hall (Carbon Steel), Solar Salt Tower (Blazesteel, daylight via `MultiblockDef.requiresSun()`, state `NEEDS_SUN`), Auto-Feeder Hatch, Ash Trap (Wood Ash only; no Soot item exists). Rocket Assembly Hangar DROPPED: a rocket motor alone is 7 item entries, over the 9-entry grand recipe limit. New fluid `superheated_steam` (fe3_fluids.py), Turbine Hall condenses it. `carbon_steel` tier advancement added (33 controllers now).
- New helper `scaled_copy()` in `gen_multiblocks.py` copies a single-machine recipe JSON x4 at generation time (best way to guarantee 1:1); chat 6/7 can reuse it. Not tested in game.

## Chat 6 notes (done, v1.0.105)
- 6 `FrameMachine` rows + recipes in `gen_industry3_assets.py` (MACHINES assert now 24). Frame recipes allow ONE fluid input and 9 item entries: Solvay uses Salt + Ammonia (not brine/CO2); no Ponder scene per machine (shape scenes cover them). Status Lamp = `StatusLampBlock`, no BE, polls neighbours every 10 ticks (frame + Grand controllers), blockstate `status` 0-3. Not seen in game.
