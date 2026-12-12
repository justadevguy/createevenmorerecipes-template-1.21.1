# Industry III: expandable framework multiblocks

Package `industry3/frame/`. 12 machines, each a Controller plus Steel and Blazesteel ("Compressed") segments that you stack to grow the machine. Replaces the fixed 3x3x3 idea: size is whatever you build, up to a hard cap.

## Framework
- `FrameMachine.ALL`: the 12 machines (id, name, shape, body/special names, info). The generator parses the `new FrameMachine(...)` lines by regex, so keep the format. Shapes: TOWER (segments stack up from the controller), LINE (a straight line behind it), HALL (a flat rectangle/area).
- Caps: Steel segments `STEEL_CAP=16`, Compressed `COMPRESSED_CAP=32`. A Compressed segment weighs `COMPRESSED_WEIGHT=4`, Steel weighs 1. A run cycle does up to `MAX_RUNS=64` runs of a recipe, `min(weight, 64)`.
- Tank capacity is 8000 + 2000 * weight mB. Slots: 4 input, 18 output.
- Segments: `FrameSegmentBlock` (roles BODY / SPECIAL / RELIEF). Body adds throughput; Special counts toward a recipe's `special` requirement (1 Steel, 2 Compressed).
- `FrameControllerBlockEntity`: scan every 20 ticks (and on neighbour change) with a BFS by shape, then progress = Smokestack draft heat x console throttle. States IDLE, RUNNING, STALLED, NEEDS_HEAT, NEEDS_STRUCTURE, PAUSED.
- Relief Hatch: when a machine is stalled on full output for 200 ticks (10 s) its output fluids are vented. Items are never vented.
- Control Console: redstone 1-14 slows (14 = 1/15 speed), 15 pauses. Controller gives a comparator signal (progress, 15 while stalled).
- Recipe type `frame_processing` (`FrameRecipe`, `FrameParams`: `machine`, `min_weight`, `special`). Recipes in `recipe/frame_processing/<machine>/`.
- Display Source `frame_controller`, JEI `FrameProcessingCategory` + `FrameInfo`, advancements `industry/frame_<id>`.

## Machines
coke_battery (LINE), cracking_tower (TOWER), reverb_smelter (HALL), float_glass_line (LINE), tunnel_kiln (LINE), evaporation_hall (HALL), recovery_boiler (TOWER), scrubber_tower (TOWER), rotary_calciner (LINE), pickling_line (LINE), sintering_hall (HALL), fermentation_hall (HALL).

Recipes are Steel-gated (`gated/{plates,ingots}/steel`) and the controller contains a Thermal Mechanism. No recipe produces metal (pickling only turns weathered copper into a copper block).

## Generator
`tools/industry3/gen_industry3_assets.py` writes all 62 blocks' assets, crafting and frame recipes, advancements, lang and the item/pickaxe tag entries (sorted, idempotent). Never hand-edit those files.

## Deferred
Checking visuals in game.

## Ponder
Three scenes, one per shape, in `industry3/ponder/scenes/FrameScenes` (`industry3_tower`, `industry3_line`, `industry3_hall`), registered on every controller and segment of that shape (the Line scene also on the Control Console and Relief Hatch) in the `infrastructure` tag. Structures: `tools/ponder/industry3.py`; text numbered by `tools/gen_ponder_lang.py`. The scene text quotes the caps (16 Steel, 32 Compressed, Compressed counts 4, 10 s vent, 64 runs); update it with `FrameMachine`.
