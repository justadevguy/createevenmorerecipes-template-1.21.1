# Compressed machines

Compressed Spout/Item Drain, compressed kinetic machines and Ultra Glue. Moved verbatim from CLAUDE.md's "Cross-file systems" section; keep it up to date when changing these systems.

## Compressed Spout / Item Drain

**Compressed Spout / Item Drain** (`compressed_spout/`, `compressed_drain/`): subclass Create's block entities. `addBehaviours` (which runs inside the super constructor, so fields it sets must have no initialiser) raises the capacity of Create's `SmartFluidTankBehaviour` and, for the drain, swaps in a `DirectBeltInputBehaviour` that accepts a whole stack. Whole-stack processing overrides `whenItemHeld` / `continueProcessing`, calling Create's per-item `FillingBySpout` / `GenericItemEmptying` in a loop. `compat/jei/` adds them as catalysts to Create's JEI categories.

## Compressed kinetic machines

**Compressed kinetic machines** (`compressed_kinetics/`): a tier above Create's machines.
- Material ladder (the sheet block in each recipe): generators (Water Wheel, Windmill Bearing) Iron; early processing (Millstone, Press, Spout, Item Drain) Bronze; mid (Mixer, Deployer, Crushing Wheel, Centrifuge) Steel; logistics (Packager, Frogport) Brass; Compressed Parallel Blazesteel. The Compressed fluid set keeps Copper because Copper is its material tier. The Bronze- and Steel-graded machines (Millstone, Press, Spout, Item Drain, Mixer, Deployer, Crushing Wheel) also take a Thermal Mechanism; the Compressed Centrifuge gets it through its Centrifuge.
- Processing machines (Millstone, Press, Mixer, Deployer, Crushing Wheel) use 8x the stress, run faster (`SPEED_MULTIPLIER` in each block entity), and work on whole stacks (press/mixer: up to `BasinBatches.BATCHES` basin recipes per cycle).
- Generators (Water Wheel, Windmill Bearing) spin at Create's speed with `CAPACITY_MULTIPLIER` (4x) the stress capacity. They reuse Create's block entity classes under our own types.
- Mixins: `BeltDeployerCallbacksMixin` sends belt deploys of any `CompressedMachine` (see Compressed Parallel machines) to `BulkDeploying.activate`. `CrushingWheelControllerBlockEntityMixin` rolls boosted bonus-output chances. `ContraptionMixin` treats our windmill bearing like Create's when a contraption moves it.
- Compressed Crushing Wheels place their own invisible controller block, `compressed_crushing_wheel_controller`.
- `CompressedArmPoints` registers Mechanical Arm interaction types for our blocks, because Create's types match its own blocks by name.
- Recoloured moving parts are partials in `CompressedKineticPartials`, drawn by our own renderer/visual copies. The Deployer and Windmill Bearing use Create's renderers, so their moving parts keep Create's colours.

## Ultra Glue

**Ultra Glue**: a plain `SuperGlueItem` registered with 20x Create's durability (99). Create's glue code mostly tests `instanceof SuperGlueItem`, so it works unchanged. The two places that test `AllItems.SUPER_GLUE.isIn` (off-hand glue on block place, sticky chassis sides) are widened by `SuperGlueHandlerMixin` and `AbstractChassisBlockMixin`. Schematic requirements still name Super Glue.

## Fluid Expansion Compressed machines (F10a)

Compressed Fermentation Vat, Dip Tank, Pyrolysis Retort, Chemical Reactor, Electrolyzer and Polymerizer (`fluids/<machine>/`, Bronze / Cast Iron / Steel graded sheet block plus Thermal or Chemical Mechanism). 2x speed, 8x tanks, 8x stress on the kinetic ones, up to 16 runs on the Retort, Reactor and Electrolyzer. Details and numbers in `guide/systems/fluid-expansion.md` ("Machine tiers (F10)"); assets from `tools/fluids/gen_compressed_fluids.py`.
