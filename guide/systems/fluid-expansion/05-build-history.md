# Fluid Expansion update: build stages and agent brief (historical)

Part of `guide/systems/fluid-expansion.md` (the hub holds the TL;DR and the part list).

## Stages and agents

Dependency graph (run every stage whose inputs are done; each agent gets its own worktree from `fluid-expansion` and registers in its own sub-holder; lang as one contiguous block per stage):

| Stage | Content | Needs | Agent |
|---|---|---|---|
| F0a | `FluidExpansion` holder, `ExpansionFluids` (all ~60 fluids, buckets, `SealedBucketItem`, `ExpansionLiquidBlock` + effects), tags, client tints, JEI info pages, `FluidHazards` | — | Sonnet |
| F0b | `tools/fluids/gen_fluid_textures.py` (Kind textures, buckets, item models, liquid block states) | ids from this spec | Sonnet |
| F0c | Lang block for fluids / buckets / blocks / JEI info | ids | Haiku |
| F1 | Corrosion, Gases, Viscosity, Pipe Heater, Cold (`ColdLevel`, Cold Plate, distilling `cold`, chilling `cold`) | F0a | **Opus** (mixins) + Sonnet (Pipe Heater, Cold Plate BEs) |
| F2 | Oil deposits, seeps world gen, Surveyor, Pumpjack + Wellhead | F0a | Sonnet (Java), Sonnet (assets script) |
| F3a-c | Bronze machines B1-B12 split in 3 agents (B1-B4, B5-B8, B9-B12) | F0a | Sonnet each |
| F4a-b | Cast Iron C3-C9 + C11 (2 agents) | F0a | Sonnet |
| F5a-c | Chemical Mechanism + Reactor + Electrolyzer; Hydrotreater + Steam Cracker + Polymerizer + Prilling + Cooling Tower; Loading Arm + Rail Tank | F0a | Sonnet |
| F5b | PVC tier | F1 (melting hook), F5a (Plastic items) | Sonnet; Haiku for the hand-copied asset set |
| F6 | Air Intake, Gas Compressor, Gas Cylinder, Horton Sphere, Argon Lamp | F1, F5a | Sonnet |
| F7 | Oxy-Hydrogen Burner, Ceramic Nozzle, Blazesteel gate rewording | F5a, F6 | Sonnet + Opus review |
| F8 | `gen_fluid_recipes.py` + `ExpansionFuels` | F3-F6 types exist | Sonnet |
| F9 | Thermal Store, Bulk Freezing boost, Cooling Tower loop numbers | F1, F5 | Sonnet |
| F10 | Machine tiers (2-3 agents) | F3-F5 | Sonnet |
| F11 | Decor generators (3 agents) | F4 (Formwork), F5 (Plastic) items | Sonnet scripts, Haiku lang |
| F12 | Ponder (3 agents) + advancements (Haiku from a listed brief) | all | Sonnet / Haiku |

Every agent: `./gradlew compileJava`, `python3 tools/check_assets.py`, rerun its generators (git clean), and a temporary game test for machine logic (delete before committing). Opus: merge, full build, client launch log grep, CLAUDE.md generator bullets and the system table row.

## Agent brief (common to every build stage)

Every stage agent follows this on top of its own brief.

- **Worktree**: work only in the worktree and branch named in the brief; commit there with a message ending `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. No mixins (Opus owns `mixin/`), no edits to `createevenmorerecipes.mixins.json`.
- **Read first**: `CLAUDE.md` (all "Rules that cross systems"), this file ("Rules", "Machines" incl. "Siblings to copy", your rows, the "Recipes" entries of your machines), `fluids/FluidExpansion.java`, `fluids/ExpansionFluids.java`, `fluids/ExpansionItems.java` (shared items; Soap is Millworks' `createevenmorerecipes:soap`), and the guide files of any system you touch.
- **Registration**: one package per machine `fluids/<machine>/` with its own sub-holder (blocks, items, BE types, recipe types, `commonSetup` (stress, Display Sources, arm points), `registerCapabilities`, `tabItems`), hooked with ONE line each in `FluidExpansion`'s `init` / `register` / `commonSetup` / `registerCapabilities` / `tabItems`, and one line in `fluids/client/FluidExpansionClient` for client registration. JEI: your own class `compat/jei/fluids/<Stage>JEI` (categories, catalysts, recipes, info pages), hooked with one line per method in `compat/jei/FluidExpansionJEI` (add the method hooks there if missing: `addCategories`, `registerRecipes`, `registerCatalysts`, `register` info).
- **Compressed / Parallel / Routed**: only the base machine is built in its stage; F10 adds the tiers. Design an own-BE machine with a `compressed` flag (like the Pot Still / Stabilizing Bath) or on the Workshop base (`MachineLayout.compressed()`), so F10 only registers.
- **Recipes**: new recipe types via `WorkshopRecipeType.create(...)` (custom params like `industry/distillation/DistillingParams` when a type needs extra fields). Write the spec's recipes for YOUR new types as JSON in `recipe/<type>/` (F8's generator takes these dirs over later, so keep them exactly as specced). Never add recipes to existing types (F8 does), never touch another system's generated dir. Crafting recipes of your blocks go in `recipe/crafting/fluids/<id>.json`. Gates: every Bronze machine recipe has `createevenmorerecipes:thermal_mechanism`; Cast Iron machines use `#c:plates/cast_iron` / `#c:flanges/cast_iron`; Steel chemistry machines (Reactor, Electrolyzer, Hydrotreater, Steam Cracker, Polymerizer, Prilling Tower) have `createevenmorerecipes:chemical_mechanism`. Reference items that don't exist yet only in a way that can't break loading (no recipe JSON naming an unregistered item).
- **Assets**: your own generator `tools/fluids/gen_<stage>.py` (Pillow, deterministic; reuse `tools/fluids/gen_fluid_textures.py`, `tools/workshop/workshop_common.py`, `tools/foundry/gen_fluid_tier_textures.py` ramps: Bronze `BRONZE` ramp, Cast Iron graphite `1E1F22 / 3B3D42 / 55585E / 7A7E86`, Steel greys) writing textures, block/item models, blockstates and loot tables; a rerun leaves `git status` clean; add its CLAUDE.md "Generated files" bullet. `mineable/pickaxe` (or axe/shovel) tag entries. Mind the Rendering gotchas in CLAUDE.md (cutout render types, 3-element display transforms, real property names in blockstates).
- **Lang**: ONE contiguous block appended at the end of `en_us.json` (fix the previous last entry's comma): block/item names, Create-style `.tooltip.summary` / `.condition1` / `.behaviour1`, goggles and status strings, JEI category titles `createevenmorerecipes.recipe.<type>`, info pages. Numbers quoted exactly as coded.
- **Docs**: update your rows / sections of this file to as-built and add `F<n> (built): ...` under Status.
- **Verify**: `./gradlew compileJava --offline`; `python3 tools/check_assets.py` (0 errors); rerun your generator (git clean); a temporary game test per machine (CLAUDE.md "Game tests"; delete it and its structure before committing) run with `./gradlew runGameTestServer --offline`. Report what you built, test results, deviations, and anything not verified.

F8b (built): `fluids/fuels/ExpansionFuels` (Combustion, Heat Exchanger and Burner fuels), `flare_fuels` + `lamp_gases` tags, Cold Plate (CRYOGENIC) Bulk Freezing booster in `quartz/boost/FanBoosters`, Smokeless Powder ammo twins (`tools/tacz/gen_smokeless_ammo.py`); Blast Furnace / Bessemer Oxygen boost skipped (no fluid input). Game-tested (fuels, tags, booster, recipes loaded), test deleted.
F11a (built): `fluids/decor/FluidDecorA` registers 38 blocks (33 varnished wood, Rubber Flooring + slab, Checkered Rubber Mat, 2 cladding); generators `tools/fluids/{gen_varnished_wood,gen_rubber_decor,gen_cladding}.py` share `fluids_decor_common.py`. Game-tested: a Dip Tank with Varnish turns oak planks into varnished oak planks.
