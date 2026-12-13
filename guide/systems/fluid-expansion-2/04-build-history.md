# Fluid Expansion II update: open decisions, stages, agent brief (historical)

Part of `guide/systems/fluid-expansion-2.md` (the hub holds the TL;DR and the part list).

## Open decisions (defaults chosen; tell me to change)

1. **Coffee Bean source (decided 2026-12-10: new Nature crop)**: a **Coffee Bush** crop (`coffee_cherries` item planted like Beetroot seeds on farmland / Loam, 4 growth stages, drops Coffee Cherries; Cherries are roasted in the Campfire / Smoker into **Coffee Beans**), handled by the Crop Harvester / Planter like any crop (read `nature.md` Crop Harvester and Genetics, add the crop to its crop list and Genetics if cheap).
2. **Painted families**: default = vanilla colour families plus our Painted Steel Plating / Plaster / Epoxy Floor / Brick / Tile / Planks.
3. **Liquid Experience rate**: 10 mB per XP, repair 2 durability per XP. Easy to retune in one table.
4. **Fracking**: 2x drain, 1.5x yield, -25% budget (Proppant: 2x, no budget loss).
5. **Hydraulic efficiency**: 85% / 92% base, network max 64 / 160 blocks.
6. **Blasting Charge** ore handling: normal drops only; `charge_immune` tag.

## Stages, agents and worktrees

One branch `fluid-expansion-2` (worktree `../cemr-fe2`, tell the user). Stages with their own worktree `.worktrees/fe2-<stage>` only when run in parallel; each agent registers in its OWN holder (`fluids2/<machine>/` sub-holders) with ONE hook line in `FluidExpansion2` / `FluidExpansion2Client` / `FluidExpansion2JEI`, writes its lang keys as one contiguous block and its generator as `tools/fluids2/gen_<stage>.py`. Agent brief = `fluid-expansion.md` "Agent brief" (substitute `fluids2/`, `tools/fluids2/`, `FluidExpansion2*`; the Opus commit trailer rule there becomes the session's attribution line).

| Stage | Content | Needs | Agent |
|---|---|---|---|
| X0 | `FluidExpansion2` holder + client + JEI hooks, `Fluids2` (140 fluids, `ExpansionFluid` temperature / light fields), tags, `gen_fe2_core.py` (textures, buckets, models), lang block, `ExpansionFuels` / Cold Plate / Tree Tap rows, hazards | this file | main (Java) + Haiku (lang / tags / bucket assets from the table, run `check_assets.py`) |
| X1 | Line 1 Brewery: Kettle, Juice Press, Carbonator, Casks, Tap, drink items and effects, decor + tiers | X0 | Sonnet |
| X2 | Lines 2 + 4: Injection Molder, Layup, Foam Sprayer, Sprayer modes, Polymers, Construction decor + tiers | X0 | Sonnet |
| X3 | Lines 3 + 9: Spray Painter, paint families, Dip Tank dyeing generator, Neon Tubes, Floodlight, Dewar, Noble Gas Column rows | X0, X2 (Sprayer base) | Sonnet |
| X4 | Lines 5 + 6: Digester, Osmosis, Fertigation, Septic Inlet, Algae Bioreactor, Hydrolyzer, agro Sprayer modes + tiers | X0, X2 | Sonnet |
| X5 | Lines 8 + 10 + 11 + 12: Nitrator, Propellant Mixer, throwables, Soul Still, Mending Bath, Pharmacy Reactor + items, Charge Loader, fracking hook, Tree Tap species + tiers | X0 | Sonnet (two agents if too big: 8 + 12, then 10 + 11) |
| X6 | Hydraulics (own network, Unit, Line, Motor, Accumulator, Press), Ponder scene | X0 | Sonnet, main reviews (Opus if the power maths needs it) |
| X7 | `gen_fe2_recipes.py` (balance, loop and metal checks), gates in `tools/gates.json`, tags, `generated-files.md` | X1-X6 | main |
| X8 | JEI categories + info pages, Display Sources, Ponder (2 agents), advancements | X1-X6 | Sonnet / Haiku (advancements from a listed brief) |
| X9 | version 1.0.45, CLAUDE.md system list, `thermal.md` gate list, full `check_all.py`, `check_boot.py`, client log grep, `-Pwith_sable=true` run, merge | all | main |

Every agent: `./gradlew compileJava --offline`, `python3 tools/check_assets.py`, `python3 tools/check_gated_tags.py`, rerun its generators (git clean), a temporary game test for machine logic (deleted before commit), and the common brief's "Docs" step (an "S<n> as built" section here).

## Agent brief (common to every build stage)

Follow `fluid-expansion.md` "Agent brief (common to every build stage)" with these substitutions: package `fluids2/<machine>/` (sub-holder per machine or small group), holder hooks in `fluids2/FluidExpansion2` (one line per method: `init`, `register`, `commonSetup`, `registerCapabilities`, `tabItems`), client in `fluids2/client/FluidExpansion2Client` (one `XClient.init(modEventBus)` line), JEI in `compat/jei/fluids2/FluidExpansion2JEI` (your own `XJEI` class, one line per method), generator `tools/fluids2/gen_<stage>.py` (Pillow, deterministic, rerun leaves `git status` clean; it writes your textures, models, blockstates, item models, loot tables, `mineable` tag entries, crafting recipes `recipe/crafting/fluids2/` AND the JSON recipes of YOUR NEW recipe types into `recipe/<type>/fluids2/`; X7's generator owns every recipe of an EXISTING type under `recipe/<existing type>/fluids2/` and the `filling` / paint / dip recipes, so do not write those), commit trailer `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`. The stages run one after another in the same worktree: do not touch another stage's files.

Also: read the "Rules" section and "X0 as built" below, copy the sibling named in your brief (read its guide Contents block, then the line range), add your lang as ONE contiguous block via your generator (`lang.setdefault`, appended), add the generator's bullet to `guide/generated-files.md`, add the machines to `tools/gates.json` / `tools/check_gates` lists if the gate checker needs them (run `python3 tools/check_all.py --fast`, it must pass), and update this file: an "S<n> as built" section at the end (what exists, ids, numbers, deviations, what is NOT verified). Run `./gradlew compileJava --offline -q`, `python3 tools/check_all.py --fast`, then a temporary game test per machine if cheap (`guide/testing.md`; delete it before committing). Never edit generated files by hand; never add a recipe naming an unregistered item.
