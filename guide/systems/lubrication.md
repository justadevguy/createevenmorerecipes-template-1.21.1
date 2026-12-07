# Lubrication update

Oils and greases make machines work faster, any machine, not only the Trip Hammer. Package `lubrication/` (holder `Lubrication`, client `lubrication/client/LubricationClient`, JEI `compat/jei/LubricationJEI` + `LubricantsCategory`, Ponder `lubrication/ponder/`). Version 1.0.35. Keep this file up to date when changing the system. Status: built and merged, game-tested (see Testing); **not checked by eye in game**.

## Rules

- **Speed only, never output.** A lubricated machine's working speed is multiplied; yields, recipes and the Fabrication 2.5x cap are untouched (the Extruder's own +12.5% item bonus from its tank is older and separate).
- **No penalty** without oil.
- **Stacking** (`Lubrications.apply`): a faster grade replaces a slower one (the slower one's time is lost); the same speed adds time up to `MAX_TICKS` 36,000 (30 min) or the single application's own length if longer (Blazing Grease, 40 min); a slower grade is refused while a faster one lasts (a can or grease is not used up then).
- **Cost multiplier** (`Lubrications.costMultiplier`, from the block id): `compressed_parallel_*`, `parallel_*`, `routed_*` 3, other `compressed_*` 2, else 1. Applies to oilers, the Central Lubricator and Oil Cans, not to grease.
- Stacks multiplicatively with RPM, the Compressed speed-ups and Machine Upgrade Gearsets. The Lubricator / Central Lubricator network stress cut is a separate effect.

## Grades (`Lubricant`; numbers hand-copied into lang, JEI info pages, Ponder, this file)

| Grade | Kind | Speed | Trip Hammer | Lasts | Made from |
|---|---|---|---|---|---|
| Plant Oil | fluid | x1.25 | x1.5 | 1 mB / 20 ticks | Seed Oil Press |
| Gear Oil | fluid | x1.5 | x2 | 1 mB / 40 ticks | existing (Plant Oil + sulfur, distilling) |
| Synthetic Lubricant | fluid (new) | x2 | x2.5 | 1 mB / 60 ticks | `mixing/lubrication/synthetic_lubricant` (heated): 500 Gear Oil + 250 Glycerin -> 500 |
| Grease | item | x1.15 | x1.3 | 10 min / item | `compacting/lubrication/grease`: 250 Plant Oil + Honeycomb -> 2 |
| Gear Grease | item | x1.35 | x1.7 | 15 min | `compacting/lubrication/gear_grease`: 250 Gear Oil + Paraffin Wax -> 2 |
| Synthetic Grease | item | x1.75 | x2.25 | 20 min | `compacting/lubrication/synthetic_grease` (heated): 250 Synthetic Lubricant + Paraffin Wax + Coal -> 2 |
| Blazing Grease | item (fire resistant) | x2 | x2.5 | 40 min | `mixing/lubrication/blazing_grease` (superheated): 2 Synthetic Grease + Blaze Powder -> 2 |

**Spent Oil** (new fluid, `LubricationFluids.SPENT_OIL`): oilers and the Central Lubricator give back `SPENT_OIL_FRACTION` 0.5 of what they use (fraction carried in NBT); a full Spent Oil tank stops them. Uses: Blaze Burner / Bellows fuel (100 mB = 160 ticks, `Lubrication.commonSetup`); `distilling/spent_oil` (heated, 1,000 mB -> Tar 200 L1, Fuel Oil 300 L2, Gear Oil 300 L3); `mixing/lubrication/spent_oil_filtering` (heated, 500 mB + Charcoal -> 250 Plant Oil). Both fluids are bucketless slurries tinted by `LubricationClient`.

## State and hooks

- **State** lives on every `KineticBlockEntity` (`KineticBlockEntityLubricationMixin`, interface `Lubricated`): the lubricant and the game time it lasts until; NBT `CemrLubricant` (id) + `CemrLubricatedUntil`, also in client packets. `Lubrications.apply` calls `sendData()`; oilers grant 240 ticks at a time, so a machine is synced about once per 12 s at most. Expiry needs no packet (the client compares game time). The mixin also adds the goggles line (`createevenmorerecipes.lubrication.goggles`) and an occasional `DRIPPING_HONEY` particle under a lubricated, turning machine (client tick; a null check when not lubricated).
- **What counts as a machine** (`Lubrications.isMachine`): Create's Millstone, Mechanical Press, Mixer, Saw and Drill (`BlockBreakingKineticBlockEntity`), Deployer, Mechanical Crafter, Crushing Wheel, their subclasses (Compressed, Parallel, Steel), and anything implementing `LubricatedMachine`. `LubricationProxy` (side parts / Parallel lanes) points at the block entity doing the work; `Lubrications.resolve` follows it.
- **Create speed mixins** (verified with `javap` against 6.0.11): `MillstoneLubricationMixin` (`@WrapOperation` on `getProcessingSpeed()` in `tick`, fraction carried), `PressingBehaviourLubricationMixin` (`getRunningTickSpeed()` in `PressingBehaviour.tick`, fraction carried, runs on both sides so the head stays in step), `DeployerLubricationMixin` (`getTimerSpeed` return), `MechanicalCrafterLubricationMixin` (`getCountDownSpeed` return), `BlockBreakingLubricationMixin` (`getBreakSpeed` return), `SawLubricationMixin` (`Mth.clamp(FFF)F` in `tick`, the item-processing step), `MixerLubricationMixin` (`Math.max(II)I` in `tick`: processing ticks / factor, rounded up, at least 1; the fixed head animation is not shortened), `CrushingControllerLubricationMixin` (the controller is not kinetic: second `GETFIELD crushingspeed` in `tick` x the best factor of its 6 neighbours, cached for 20 ticks).
- **Our machines**: `WorkshopMachineBlockEntity` progress line (`* Lubrications.speedFactor(this)`, next to `upgrades.speedFactor()`), so all 22 Workshop-base machines; the others are listed in the hooks section below.
- **Contraptions**: `ContraptionLubricationMixin` (interface `LubricatedContraption`, server only, not saved) and `BlockBreakingMovementLubricationMixin` (`getBlockBreakingSpeed(MovementContext)` x the contraption's lubricant speed; Drills, Saws, Steel Drill / Saw). A mounted Drip Oiler or Compressed Drip Oiler (`contraption/DripOilerMovementBehaviour`, registered in `DripOilers.commonSetup`) tops the contraption up while it moves, one machine's cost per grant however many actors, reading and writing its tanks in the carried block entity data (`Oil`, `Spent`, `SpentRemainder`), so the levels survive disassembly.

## Blocks and items

- **Drip Oiler** (`oiler/`, `DripOilers`, `DripOilerBlock`, `DripOilerBlockEntity` with a `compressed` flag): `facing` = away from the machine (machine at `pos.relative(facing.getOpposite())`), placed on the clicked face. Tanks: 1,000 mB lubricant (fill only, `Lubricant::isLubricant`), 2,000 mB Spent Oil (drain only); no fluid handler on the machine side. Every `CHECK_INTERVAL` 20 ticks (staggered by position) it calls `Lubrications.topUpCost`: a turning machine whose lubrication ends within `TOP_UP_BELOW` 100 ticks gets `GRANT_TICKS` 240 more for `ceil(240 / ticksPerMb) x costMultiplier` mB (Plant 12, Gear 6, Synthetic 4). Comparator = oil level; Display Source `drip_oiler` (oil, Spent Oil, time left); buckets / Fluid Canisters interact. Recipe `crafting/lubrication/drip_oiler` (Glass, 2 Copper Sheets, Fluid Pipe, Iron Nails -> 2; pre-Bronze).
- **Compressed Drip Oiler**: full block, 8,000 / 16,000 mB, oils every machine on its 6 faces (deduplicated). Recipe: Drip Oiler + 3 Bronze Sheet Blocks + Thermal Mechanism + 2 Bronze Gears + 2 Bronze Rivets (Thermal-gated).
- **Oil Can / Steel Oil Can** (`can/`, `OilCans`, `OilCanItem`; fluid in `Canisters.FLUID_CONTENT`, item fluid capability so Spouts fill it): 1,000 / 4,000 mB, lubricants only, one fluid. Right-click a machine: `APPLY_TICKS` 6,000 (5 min) for `ceil(6000 / ticksPerMb) x costMultiplier` mB (300 / 150 / 100), less time if the can holds less; Steel: every machine in the 3x3x3 cube, each paying its own. Right-click another fluid-holding block: fill. A HIGH-priority `RightClickBlock` listener beats machines' own `useItemOn` (as Machine Upgrades do). Recipes: `crafting/lubrication/oil_can` (Fluid Pipe + 4 Copper Sheets), `steel_oil_can` (Oil Can + 4 Steel Sheets).
- **Greases** (`GreaseItem`, registered in `Lubrication`): right-click a machine (or a Deployer in Use mode) for `greaseTicks`; refused while a faster grade lasts.
- **Central Lubricator** (`central/`, `CentralLubricators`): a Lubricator on a shaft (`axis`, `oiled`), 4 SU/RPM, 8,000 mB lubricant / 16,000 Spent Oil, every 40 ticks oils up to 64 machines of its kinetic network (`members`) within 16 blocks. With Gear Oil or Synthetic Lubricant it also does the Lubricator's network-stress job (1 mB per 10 ticks, no Spent Oil). Display Source `central_lubricator`. Recipe: Lubricator + Kinetic Mechanism + 2 Steel Fluid Pipes + Steel Sheet.

## Integration

- JEI: category `createevenmorerecipes.recipe.lubricants` (one entry per grade, catalysts the oilers, cans and greases), info pages `createevenmorerecipes.info.lubrication.*` on both fluids, the greases, oilers, cans and the Central Lubricator.
- Advancements `advancement/lubrication/`: `root` (any of Grease, Oil Can, Drip Oiler), `drip_oiler`, `compressed_drip_oiler`, `oil_can`, `steel_oil_can`, `blazing_grease` (goal), `central_lubricator` (goal).
- Ponder (`lubrication/ponder/`: `LubricationPonderScenes`, `LubricationPonderTags`, `scenes/LubricationScenes` + `LubricationSceneKit`, hooked with one line each in `KineticPonderScenes.register` / `KineticPonderTags.register`): tag `createevenmorerecipes:lubrication` (icon Drip Oiler) and 5 scenes, `drip_oiler`, `compressed_drip_oiler`, `oil_can_grease` (Oil Cans and all greases, a Deployer applying grease), `central_lubricator`, `mounted_oiler` (Drill on a bearing contraption). Ponder has no server logic, so `LubricationSceneKit` writes the lubrication, tanks and the Deployer's held grease by hand. Structures from `tools/ponder/lubrication.py` (via `tools/gen_ponder_structures.py`), lang from `tools/gen_ponder_lang.py`. Numbers in the scene text are hand-copied.
- Assets: `tools/lubrication/gen_lubrication_assets.py` writes every texture, model and blockstate of the update (the Central Lubricator's are children of the Lubricator's models); a rerun leaves `git status` clean. Loot tables, the pickaxe tag and lang are hand-written.

## Testing

Temporary game tests (deleted again; all passed): every Create machine accepts oil and the stacking rules hold (faster replaces, slower refused), a shaft is not a machine; an oiled Millstone (Synthetic) finishes before a dry one; a Drip Oiler oils a turning Millstone with Gear Oil (994 mB left, 3 mB Spent Oil); a Central Lubricator under a Millstone oils it with Plant Oil (988 / 6). Not tested: the mounted oiler on a moving contraption, the Ponder scenes, anything by eye.
