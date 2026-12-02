# Compressed kinetic machines

A tier above Create's kinetic blocks. Each one is crafted from Create's version surrounded by 4 Blocks of Copper Sheet (the same recipe as the Compressed Spout).

Shipped in 1.0.5 and tested in-game.

## Decisions

- Blocks: Millstone, Mechanical Press, Mechanical Mixer, Deployer, Crushing Wheel, Water Wheel, Windmill Bearing.
- Processing machines get both a speed boost and whole-stack processing, for 8x Create's stress.
- Generators keep Create's speed and get 4x the stress capacity.

## What each one does

| Block | Stress | Bonus |
|---|---|---|
| Compressed Millstone | 8x | 4x faster; grinds up to 64 items per cycle (stops when the output slots are full) |
| Compressed Mechanical Press | 8x | 2x faster; presses a whole stack per stroke on a belt, depot or the ground; up to 8 compacting batches per stroke |
| Compressed Mechanical Mixer | 8x | 2x faster mixing; up to 8 batches per mix |
| Compressed Deployer | 8x | 2x faster; on a belt or depot, applies its item to the whole stack (as far as the held item lasts) |
| Compressed Crushing Wheel | 8x | 2x faster; bonus outputs miss half as often (75% becomes 87.5%). Pairs only with other Compressed Crushing Wheels |
| Compressed Water Wheel | 4x capacity | same speed as Create's |
| Compressed Windmill Bearing | 4x capacity | same speed as Create's |

All the numbers are constants: `STRESS_MULTIPLIER` / `CAPACITY_MULTIPLIER` on each block, `SPEED_MULTIPLIER` on each block entity, `BasinBatches.BATCHES`, and `CompressedMillstoneBlockEntity.ITEMS_PER_CYCLE`.

## Also wired up

- Stress tooltips, JEI catalysts on Create's categories, and Mechanical Arm support (millstone, deployer, crushing wheels).
- The deployer works on contraptions (at normal speed).
- A contraption carrying a compressed windmill takes its sails along, as with Create's.

## To do / known gaps

- Textures are recoloured placeholders of Create's.
- The Deployer's pole and hand and the Windmill Bearing's top use Create's renderers, so they keep Create's colours.
- No Compressed Large Water Wheel: its structural blocks are hard-wired to Create's large wheel.
- Create's shift-place helper (placing deployers in a row) only recognises Create's deployer.
