# Industry III: expandable framework multiblocks

Package `industry3/frame/`. 36 machines, each a Controller plus Steel, Blazesteel ("Compressed") and Cast Iron segments that you stack to grow the machine. Replaces the fixed 3x3x3 idea: size is whatever you build, up to a hard cap.

## Framework
- `FrameMachine.ALL`: the 36 machines (id, name, shape, body/special names, info). The generator parses the `new FrameMachine(...)` lines by regex, so keep the format. Shapes: TOWER (segments stack up from the controller), LINE (a straight line behind it), HALL (a flat rectangle/area).
- Tiers (`FrameTier`, mirrored in the generator's `TIERS`): Steel cap 16 / weight 1 / special counts 1; Compressed cap 32 / weight 4 / special 2; Cast Iron cap 24 / weight 8 / special 3 (128 runs); Titanium cap 24 / weight 6 / special 2 (96 runs); Carbon Steel cap 20 / weight 12 / special 4 (192 runs; Industry IV chat 7); Cryosteel cap 16 / weight 16 / special 5 (256 runs; Cryosteel chat 2, recipes in `cryosteel.md`). A cycle does `min(weight, maxRuns)` runs: `MAX_RUNS=64`, or the highest `maxRuns` of any tier present (`Structure.maxRuns`, stored in the synced Structure array). Block ids `<id>_body|special`, `compressed_<id>_...`, `cast_iron_<id>_...`, `titanium_<id>_...`, `carbon_steel_<id>_...`, `cryosteel_<id>_...`. Cast Iron recipe: the Compressed segment + Cast Iron Sheet Block + 2 gated Cast Iron plates (Thermal gate kept through the Compressed input); Titanium and Carbon Steel recipes are in `industry4.md` (Chat 7). A non-Steel tier counts as 'compressed' for the Smokestack draft.
- Casings: `insulated_casing` and `glass_roof` (role CASING, weigh nothing, count for nothing): they only let a scan walk through (at most `CASING_CAP=64` per scan) so a machine can be wrapped. Glass Roof is translucent.
- Goggles show what a blocked recipe needs vs has (`needWeight`/`needSpecial`, synced).
- Tank capacity is 8000 + 2000 * weight mB. Slots: 4 input, 18 output.
- Segments: `FrameSegmentBlock` (roles BODY / SPECIAL / RELIEF). Body adds throughput; Special counts toward a recipe's `special` requirement (1 Steel, 2 Compressed).
- `FrameControllerBlockEntity`: scan every 20 ticks (and on neighbour change) with a BFS by shape, then progress = Smokestack draft heat x console throttle. States IDLE, RUNNING, STALLED, NEEDS_HEAT, NEEDS_STRUCTURE, PAUSED.
- Relief Hatch: when a machine is stalled on full output for 200 ticks (10 s) its output fluids are vented. Items are never vented.
- Control Console: redstone 1-14 slows (14 = 1/15 speed), 15 pauses. Controller gives a comparator signal (progress, 15 while stalled).
- Recipe type `frame_processing` (`FrameRecipe`, `FrameParams`: `machine`, `min_weight`, `special`). Recipes in `recipe/frame_processing/<machine>/`.
- Display Source `frame_controller`, JEI `FrameProcessingCategory` + `FrameInfo`, advancements `industry/frame_<id>`.

## Machines
coke_battery (LINE), cracking_tower (TOWER), reverb_smelter (HALL), float_glass_line (LINE), tunnel_kiln (LINE), evaporation_hall (HALL), recovery_boiler (TOWER), scrubber_tower (TOWER), rotary_calciner (LINE), pickling_line (LINE), sintering_hall (HALL), fermentation_hall (HALL), spray_dryer_tower (TOWER), paper_mill_line (LINE), hydroponics_hall (HALL), water_treatment_tower (TOWER), gasifier (TOWER), fischer_tropsch_reactor (LINE), then (More Multiblocks chat 6) solvay_soda_tower (TOWER), contact_sulfuric_line (LINE), ostwald_nitric_tower (TOWER), coal_washery (HALL), soap_works (HALL), chlor_alkali_hall (HALL), then (Fluid Expansion IV chat 2) oil_expeller (LINE), transesterifier (TOWER), bioplastic_polymerizer (LINE), siemens_reactor (TOWER), photoresist_coater (LINE), lithography_cell (LINE), doping_chamber (TOWER), wet_etch_bench (HALL), then (Fluid Expansion IV chat 4) glaze_sprayer (LINE), fibre_spinneret (LINE), dye_vat (HALL), composite_press (LINE). These are bulk chemistry: a frame recipe has one fluid input, so Solvay uses Salt + Ammonia, and every acid recipe returns less than the powered single machine would (Chlor-Alkali loses 10%, no stress needed). Coal Washery gives the same fuel back plus Sulfur or Wood Ash.

**Status Lamp** (`StatusLampBlock`, no block entity): a scheduled tick every 10 ticks reads all 6 neighbours; frame controller state or Grand controller state maps to block state `status` 0 dark / 1 green (running) / 2 red (stalled, needs heat/structure/kinetic/sun) / 3 blue (paused). Light level 0/12/12/9. Not tested in game.

Industry III-B: the Paper Mill Line makes Cellulose Pulp and Black Liquor (`IndustryFluids.BLACK_LIQUOR`, new); the Recovery Boiler burns Black Liquor back into Lye + Fuel Gas; the Spray Dryer Tower dries it to Wood Ash, fertilizer to Basic Fertilizer, honey to sugar; the Hydroponics Hall grows crops on Liquid Fertilizer, with Growth Hormone recipes needing the Special segment (bamboo from it feeds the Paper Mill). A frame recipe allows at most 2 fluid outputs.

Recipes are Steel-gated (`gated/{plates,ingots}/steel`) and the controller contains a Thermal Mechanism. No recipe produces metal (pickling only turns weathered copper into a copper block).

## Generator
**Own behaviour:** an entry's `"hook"` names a class of `industry3/frame/hook/` implementing `FrameHook` (tick, extra run condition, speed, on completion, goggle lines); one instance per machine, so keep state out of it.

**New machines:** one entry in `tools/tables/frames_table.py`, run `tools/tables/gen_frames.py`; it writes the `FrameMachine` line between the `// <table>` marks and the recipes, then runs the generator below. The older 36 stay as they are.

`tools/industry3/gen_industry3_assets.py` writes all 356 blocks' assets, crafting and frame recipes, advancements (one per machine plus `frame_tier_compressed` / `_cast_iron` / `_titanium` / `_carbon_steel` / `_cryosteel`), lang and the item/pickaxe tag entries (sorted, idempotent). Never hand-edit those files.

## Deferred
Checking visuals in game.

## Ponder
Three scenes, one per shape, in `industry3/ponder/scenes/FrameScenes` (`industry3_tower`, `industry3_line`, `industry3_hall`), registered on every controller and segment of that shape (the Line scene also on the Control Console and Relief Hatch) in the `infrastructure` tag. Structures: `tools/ponder/industry3.py`; text numbered by `tools/gen_ponder_lang.py`. The scene text quotes the caps (16 Steel, 32 Compressed, 24 Cast Iron, 24 Titanium, 20 Carbon Steel, their weights and run limits, 10 s vent); update it with `FrameMachine`.
