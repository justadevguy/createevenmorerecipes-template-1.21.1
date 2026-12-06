# Coil Winder + Compressed Coil Winder (Hardware, stage A)

Package `hardware/coil/` (holder `CoilWinders`, client `hardware/coil/client/CoilWinderClient`). JEI `compat/jei/CoilingCategory` (hooked in `HardwareJEI`). Assets by `tools/hardware/gen_coil_winder.py` (models, textures; a rerun leaves `git status` clean).

## Classes
- `CoilWinders`: recipe type `COILING` (`createevenmorerecipes:coiling`, `WorkshopRecipeType`), the two machines, constants `STRESS_IMPACT = 8` (Compressed x8 via `WorkshopMachines.stress`), `INPUT_SLOTS = 4`, `OUTPUT_SLOTS = 6`, `LAYOUT = MachineLayout.items(4, 6)`, `COMPRESSED_LAYOUT = LAYOUT.compressed()`. Display Source: generic `Workshop.MACHINE_DISPLAY_SOURCE` (the Fabrication source is Hob/Coolant-specific). Arm points `coil_winder`, `compressed_coil_winder`.
- `CoilWinderBlock(props, compressed, Supplier<BlockEntityType>)` and `CoilWinderBlockEntity(type, pos, state, compressed[, layout])`: neither hard-codes its block or type, so Parallel / Routed winders reuse them (pass their own type supplier, and a layout).
- `CoilingRecipe`: hobbing's JSON (`processing_time` at 16 RPM, up to 128 counted ingredients, up to 4 results, no fluids, no filter). Recipe JSON is written by the Fabrication generator into `recipe/coiling/`.

## Behaviour
Shaft from below, 8 SU per RPM, no tank, no Hob, no filter. Compressed: 2x speed, 64 SU per RPM, 16 runs per cycle. Production Ports work through the base.

## Crafting (Thermal gated)
`recipe/crafting/hardware/coil_winder.json` and `compressed_coil_winder.json`. The Trip Hammer pattern has only ONE free slot (bottom right), so the Compressed recipe holds ONE Steel Bolts (`c:bolts/steel`), not two.

## Visuals
Frame (footing ring, casing body, posts, back wall with feed eye) is the block model; the spool (shaft, two flanges, wire windings) is the partial `block/<id>/spool` spun by `SpinningPartRenderer` (renderer + Flywheel visual). Casing is the Bronze Sheet Block recoloured (dark copper for Compressed). Not checked in game.

## Lang
`block.createevenmorerecipes.{coil_winder,compressed_coil_winder}` (+ `.tooltip.*`), `createevenmorerecipes.recipe.coiling`, `createevenmorerecipes.coil_winder.jei_time`, `createevenmorerecipes.info.hardware.coil_winder` (copies 8 SU, 4/6 slots, 64 SU, 16 runs: update with the code), advancement keys `hardware.coil_winder` ("Wound Up") and `hardware.compressed_coil_winder` ("Tightly Wound").

## Testing
A temporary game test (creative motor below, copper ingots in, 2 -> 9 copper wire at 80 ticks) passed for both tiers; removed. Not checked in game: models, spool turning, JEI page.
