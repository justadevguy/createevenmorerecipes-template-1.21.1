# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## QUICK REMINDER
When creating/modifying/adding files, make a new git worktree and tell the user that you are, so that parallel Claude agents can run.

## What this is

"Create: Even More Recipes!" (`mod_id` `createevenmorerecipes`): a NeoForge 1.21.1 add-on for Create 6.0.11. It adds data-pack recipes (Create processing recipes) and blocks that extend Create's machines: Encased Fan Extension, tiered fluid sets in Iron, Bronze, Steel and compressed Copper/Iron/Bronze/Steel (tank, pipes, pump, smart pipe, valve, steam engine; higher tiers hold, pump and generate more), Bronze and Steel alloys (ingot, sheet, sheet block), Copper/Iron/Bronze/Steel Fluid Canisters (handheld bulk fluid containers), an ore refining line (Ore Dust → Slurry → Crystal on Create's machines, for vanilla, Create, netherite and modded metals), compressed kinetic machines (millstone, press, mixer, deployer, crushing wheel, water wheel, windmill bearing), Create 6 logistics add-ons (Compressed Packager + Packager Drive, Compressed Frogport, Advanced Factory Gauge), TaCZ gun automation (Mechanical Gunsmith, a Create ammo line, Deployers that load and fire guns), plus the Extreme Blaze Burner, Copper/Iron/Gold/Bronze/Steel Sheet storage blocks, and Ultra Glue. Hard dependencies: Create, JEI, TaCZ (see `src/main/templates/META-INF/neoforge.mods.toml`).

## Commands

```bash
./gradlew build            # compile + jar -> build/libs/createevenmorerecipes-<mod_version>.jar (what CI runs)
./gradlew compileJava      # quick compile check
./gradlew runClient        # dev client; logs at DEBUG, mixin application is visible ("Mixing X from createevenmorerecipes.mixins.json")
./gradlew runServer
./gradlew --refresh-dependencies   # if IDE libraries go missing
```

`--offline` works once dependencies are cached. There are no unit tests, no game tests, and no linter. The `data` (datagen) run is configured but unused: all JSON assets/data are hand-written. Verify changes by building, then launching the client and grepping the log for `/ERROR]`, `InvalidInjection`, `Missing textures`, `Unable to`. The `minecraft:placeable` tag error comes from TaCZ and is expected.

For logic that needs a real server world, a temporary game test works (delete it before committing): a class annotated `@GameTestHolder(MODID)` + `@PrefixGameTestTemplate(false)` (NeoForge registers it automatically), an empty structure `.nbt` under `data/createevenmorerecipes/structure/` as its template, then `./gradlew runGameTestServer` (no EULA needed). The game-test server ticks much faster than real time, so anything on a wall clock (TaCZ's draw and fire cooldowns) needs a long `timeoutTicks`.

Version lives in `gradle.properties` (`mod_version`), as do dependency versions and the ranges expanded into `neoforge.mods.toml` (`create_version_range` is capped at `[6.0.10,6.1)` because the mixins target Create internals).

## Architecture

**Registration** is plain `DeferredRegister` (not Registrate) in `CreateEvenMoreRecipes.java`: blocks, items, block entity types, creative tab entries (Create's base tab). Things Create does through Registrate `onRegister` hooks must be done by hand in `commonSetup` inside `enqueueWork`: `BlockStressValues.IMPACTS/CAPACITIES/RPM`, `BoilerHeater.REGISTRY`, `MountedFluidStorageType.REGISTRY`, `MovementBehaviour.REGISTRY`, `DisplaySource.BY_BLOCK`, `EncasingRegistry.addVariant`, and `TooltipModifier.REGISTRY` (Create's kinetic stats item tooltip). Capabilities are registered via `RegisterCapabilitiesEvent`.

**Client** (`CreateEvenMoreRecipesClient.java`, `@Mod(dist = CLIENT)`):
- Block entity renderers in `EntityRenderersEvent.RegisterRenderers`.
- Flywheel visuals via `SimpleBlockEntityVisualizer` in `FMLClientSetupEvent`. Kinetic renderers return early when Flywheel is active, so moving parts need a visual.
- Baked-model wrappers (connected textures, pipe attachments, tank CT model) through `CreateClient.MODEL_SWAPPER.getCustomBlockModels()`. Multiple functions registered for one block are chained.
- `PartialModel`s and sprite shifts are created in static holders (`*Partials.init()`) called from the client constructor, because they must exist before models/atlases load.

**Pattern for extending Create blocks**: subclass Create's block, give it **its own `BlockEntityType`** (often reusing Create's BE class, e.g. `FluidPipeBlockEntity`, `SmartFluidPipeBlockEntity`). The distinct type is what keeps behaviour separate: Create's `ConnectivityHandler` only merges tanks of the same BE type, renderers are per type, and mixins test `instanceof` on our subclasses. Override Create methods that hard-code `AllBlocks.X` / `AllBlockEntityTypes.X` where they are overridable. Where they aren't, use a mixin.

**Mixins** (`createevenmorerecipes.mixins.json`; `mixin/` common, `mixin/client/` client-only) use MixinExtras (`@WrapOperation`, `@WrapMethod`, `@ModifyReturnValue`, `@ModifyExpressionValue`, `@Local`) with `remap = false`. `defaultRequire` is 1, so a wrong target crashes on class load. Verify descriptors with `javap -c -p` against the Create jar in `~/.gradle/caches/modules-2/files-2.1/com.simibubi.create/`; a sources jar is cached next to it. Don't put helper classes in the mixin package (Mixin refuses to load them). Inner-class targets use `@Mixin(targets = "...Outer$Inner")`; to read a protected superclass field, the mixin can extend the target's superclass.

### Cross-file systems

- **Fan Extension** (`fan_extension/`): `AirCurrentMixin` sets a static boost (`FanBoost`) at the start of `AirCurrent.tick` and clears it at the end. `FanProcessingMixin` repeats `FanProcessing.applyProcessing` up to that many times. Stress scales with the RPM tier via `calculateStressApplied` + `updateStressFor` on speed change.
- **Tiered fluid sets** (`tiered_fluids/`): Iron, Bronze, Steel, Compressed, Compressed Iron, Compressed Bronze and Compressed Steel versions of Create's tank, steam engine, pipe (plus encased and glass), pump, smart pipe and valve.
  - `FluidTier` is an id prefix (`iron_`, `bronze_`, `steel_`, `compressed_`, `compressed_iron_`, `compressed_bronze_`, `compressed_steel_`), a `FluidTier.Material` and a `compressed` flag. Every stat is the material's grade (Copper/Iron 1, Bronze 2, Steel 4) times the compressed multiplier when compressed: 10x tank capacity, 10x pump pressure for 8x stress, 5x engine output for 10x boiler water. So Steel is 4x everything and Compressed Steel has a 40x tank. The material's base block (copper or iron) gives the block properties. Create's own blocks have no tier (`null`).
  - Recipes: Iron, Bronze and Steel chain (Create block + iron sheet → Iron, Iron block + bronze sheet → Bronze, Bronze block + steel sheet → Steel). Each compressed tier is built from its base tier plus that material's sheet block, like Compressed Iron.
  - `FluidSet` registers one tier's blocks, items and block entity types (ids are prefix + Create's name; the existing `compressed_*` ids are unchanged). It also does that tier's common setup (stress values, contraption storage, Display Links, encasing) and capabilities. The block classes (`Tiered*Block`) take their tier as a constructor argument and find their siblings through `FluidSet.of(tier)`.
  - Pipe networks: `TieredFluidBlock.isOtherNetwork` keeps every tier's network (and Create's) apart. `PipeNetworkSeparationMixin` hooks `canHaveFlowToward` on all five Create `FluidTransportBehaviour` implementations, and `FluidPipeBlockMixin` / `PumpBlockMixin` handle pipe shapes, rims and pump placement. Fluid containers still connect to every network. Pump pressure: `PumpBlockEntityMixin` + `PumpFluidTransferBehaviourMixin`.
  - Tanks and boilers: `FluidTankBlockEntityMixin` scales Create's static `getCapacityMultiplier()` at each call site by the tank's tier. A tank's tier comes from its block entity type, because Create's constructor asks for the capacity before subclass fields exist. The same mixin stores the tier on the tank's `BoilerData` through `TieredBoiler` (implemented by `BoilerDataMixin`). A tiered boiler counts only engines of its own tier. A tiered boiler needs its tier's water multiplier per level, and a compressed one only counts Ultra-heated Extreme Blaze Burners as heat. `SteamEngineBlockEntityMixin` only runs an engine on a tank of its own tier.
  - Client (`tiered_fluids/client/`): `TieredFluidsClient` registers the model swaps, renderers, visuals and connected textures of every set. `TieredFluidPartials` holds each tier's recoloured partials (pipe rims/drains, pump cog, valve pointer, engine parts), and the valve and engine render mixins pick them by tier. Assets live under `block/<prefix><create name>/`. Textures are recolours: Iron and Bronze from Create's copper textures, Compressed Iron and Compressed Bronze from the Compressed ones, Steel from Iron, Compressed Steel from Compressed Iron.
- **Bronze and Steel alloys**: plain items registered in `CreateEvenMoreRecipes` (`bronze_ingot`/`steel_ingot`, `_sheet`, `_sheet_block`). Bronze is iron + copper in a heated Mechanical Mixer (there is no tin), Steel is 2 iron + 4 coal in a superheated one (`recipe/mixing/`). Sheets are pressed from ingots, and sheet blocks mirror the Iron Sheet block recipes. They are tagged `c:ingots/<alloy>` and `c:plates/<alloy>` (`data/c/tags/item/`), and recipes use the tags, so other mods' bronze/steel work too.
- **Fluid Canisters** (`canister/`): handheld items holding 16/32/64/128 buckets (Copper/Iron/Bronze/Steel), crafted from a Create Fluid Tank, the material's sheets and its sheet block.
  - The fluid lives in the `createevenmorerecipes:fluid_content` data component (`SimpleFluidContent`), exposed as `Capabilities.FluidHandler.ITEM` through NeoForge's `FluidHandlerItemStack`. Create's spout, item drain and tank clicks therefore treat a canister as an ordinary fluid item. The spout and drain move at most one bucket per pass, because `GenericItemEmptying` drains a fixed 1000 mB.
  - `CanisterItem.onItemUseFirst` runs before the block's `useItemOn`, so clicking any block with a fluid handler moves everything that fits in one click. Right-click empties into the block (or fills from it if the canister is empty); sneak fills from it. This bypasses Create's 1000 mB-per-click emptying, and Deployers call it too. It returns `PASS` when nothing would move, so the block's own click handling still runs.
  - `use` acts like a bucket on the world: right-click scoops a source block through `BucketPickup`, and sneak places one bucket through the fluid's own `BucketItem.emptyContents`, so vaporising and waterlogging behave as usual.
- **Bulk Sweetening** (`sweetening/`): a fifth fan processing type, registered through a `DeferredRegister` on Create's `CreateRegistries.FAN_PROCESSING_TYPE` (no mixins).
  - The catalyst is the block tag `createevenmorerecipes:fan_processing_catalysts/sweetening`, which contains only sugar cane.
  - Recipes have the type `createevenmorerecipes:sweetening` (`SweeteningRecipe`, a `StandardProcessingRecipe` with `Sweetening.TYPE_INFO`). A failed `chance` roll destroys the input, as in Create.
  - The Swiftness potion recipes use NeoForge's `neoforge:components` ingredient and an output with `components`.
  - `affectEntity` reads `FanBoost.current()` (valid inside `AirCurrent.tick`). It gives Speed II at `FanExtensionBlockEntity.MAX_TIER`, otherwise Speed I, and feeds animals every 40 ticks.
- **JEI** (`compat/jei/`): `CreateEvenMoreRecipesJEI` builds this mod's own categories with Create's `CreateRecipeCategory.Builder` (title lang key `createevenmorerecipes.recipe.<id>`). It also adds our machines as catalysts on Create's categories.
- **Compressed Spout / Item Drain** (`compressed_spout/`, `compressed_drain/`): subclass Create's block entities. `addBehaviours` (which runs inside the super constructor, so fields it sets must have no initialiser) raises the capacity of Create's `SmartFluidTankBehaviour` and, for the drain, swaps in a `DirectBeltInputBehaviour` that accepts a whole stack. Whole-stack processing overrides `whenItemHeld` / `continueProcessing`, calling Create's per-item `FillingBySpout` / `GenericItemEmptying` in a loop. `compat/jei/` adds them as catalysts to Create's JEI categories.
- **Compressed kinetic machines** (`compressed_kinetics/`): a tier above Create's machines.
  - Processing machines (Millstone, Press, Mixer, Deployer, Crushing Wheel) use 8x the stress, run faster (`SPEED_MULTIPLIER` in each block entity), and work on whole stacks (press/mixer: up to `BasinBatches.BATCHES` basin recipes per cycle).
  - Generators (Water Wheel, Windmill Bearing) spin at Create's speed with `CAPACITY_MULTIPLIER` (4x) the stress capacity. They reuse Create's block entity classes under our own types.
  - Mixins: `BeltDeployerCallbacksMixin` sends belt deploys to `CompressedDeployerBlockEntity.activateBulk`. `CrushingWheelControllerBlockEntityMixin` rolls boosted bonus-output chances. `ContraptionMixin` treats our windmill bearing like Create's when a contraption moves it.
  - Compressed Crushing Wheels place their own invisible controller block, `compressed_crushing_wheel_controller`.
  - `CompressedArmPoints` registers Mechanical Arm interaction types for our blocks, because Create's types match its own blocks by name.
  - Recoloured moving parts are partials in `CompressedKineticPartials`, drawn by our own renderer/visual copies. The Deployer and Windmill Bearing use Create's renderers, so their moving parts keep Create's colours.
- **Bulk Melting / Bulk Fluxing** (`bulk_processing/`): two Encased Fan processing types registered in Create's `CreateRegistries.FAN_PROCESSING_TYPE` (no mixin). For each air-current block Create uses the highest-priority valid type: Melting (110) is valid on `#createevenmorerecipes:fan_processing_catalysts/melting` at `HEAT_LEVEL = SEETHING`, Fluxing (120) on `.../fluxing` when `ULTRA` is set. Both sit above Create's Blasting (100), which superheated burners used to trigger, so each falls back: Fluxing → Melting → Blasting when an item has no recipe of its own type. Recipe types `createevenmorerecipes:melting` / `:fluxing` (`BulkRecipeTypes`, an `IRecipeTypeInfo` like Create's `AllRecipeTypes`) use Create's standard processing JSON. JEI pages are `compat/jei/FanBurnerCategory`. Their only ore recipes are the final step of the ore refining line (crystal → ingot); the old raw-block / crushed-ore shortcuts were removed.
- **Ore Refining** (`ore_processing/`): a yield ladder on Create's own machines. All steps are JSON under `recipe/<type>/ore/`, generated (not hand-written) for every metal. Per crushed ore:
  - Grind (`milling`, Millstone or Crushing Wheels): 1 Ore Dust + 50%. Smelted, that is 1.5x with no heat.
  - Leach (`mixing`, heated): 3 dust + 1000 mB water → 1000 mB Dirty Slurry. Clarify (`mixing`, no heat): + 1 `#createevenmorerecipes:flux` (limestone, calcite) → Clean Slurry, the metal's byproducts and 50% Slag. Precipitate (`compacting`): 250 mB → 1 Crystal. Smelted, 2x.
  - Grow (`mixing`, superheated): 1 Crystal + 500 mB → 4 Crystals, so one crystal is looped back as a seed: 3x. Bulk Melting finishes a crystal to 1.25 ingots (3.75x) and Bulk Fluxing to 1.5 (4.5x).
  - Netherite starts from `crushed_ancient_debris` (Crushing Wheels), leaches in lava at superheat, clarifies with blaze powder, and uses flatter numbers (about 1.25x / 1.5x / 2x / 2.6x scrap).
  - Rules: crystals have no grind recipe and nothing turns back into dust, so there are no multiplying loops. Our intermediates stay out of `c:dusts/*` so other mods' ore chains can't feed in and multiply twice.
  - Modded metals (tin, lead, silver, nickel, aluminum, uranium, osmium) start from Create's compat crushed ores. Every recipe carries Create's condition (`neoforge:not` + `neoforge:tag_empty c:raw_materials/<m>`); the ingot-producing ones are repeated per mod with `neoforge:mod_loaded`, using the mod ids and ingot ids from Create's own `blasting/*_compat_*` recipes. `OreMetal.hidden()` hides those metals' items (creative tab) and items + fluids (JEI `onRuntimeAvailable`) when the tag is empty.
  - The 24 slurries (`dirty_<m>_slurry`, `<m>_slurry`) are `BaseFlowingFluid`s with no block or bucket: they live in tanks, pipes, basins and Fluid Canisters. `OreProcessingClient` gives them one grayscale texture pair (`block/fluid/slurry_*`) tinted per metal.
- **Ultra Glue**: a plain `SuperGlueItem` registered with 20x Create's durability (99). Create's glue code mostly tests `instanceof SuperGlueItem`, so it works unchanged. The two places that test `AllItems.SUPER_GLUE.isIn` (off-hand glue on block place, sticky chassis sides) are widened by `SuperGlueHandlerMixin` and `AbstractChassisBlockMixin`. Schematic requirements still name Super Glue.
- **Logistics: shared pattern.** Create identifies its logistics blocks and items with Registrate checks such as `AllBlocks.PACKAGER.has(state)`, `AllBlocks.PACKAGE_FROGPORT.isIn(stack)` and `AllBlockEntityTypes.PACKAGE_FROGPORT.is(be)`. Our versions are subclasses with their own types, so each such check is widened by a `@WrapOperation`. The helpers are `CompressedPackager.isPackager`, `CompressedFrogport.isFrogportItem` and `AdvancedFactoryGauge.isGaugeItem`; they compare the entry, so one wrap can cover a method that checks several entries. `PackagerBlockMixin` passes clicks with our items through to placement, as Create does for its own logistics items.
- **Compressed Packager / Packager Drive** (`compressed_packager/`):
  - The Compressed Packager is a `PackagerBlockEntity` subclass, so Create's links, gauges and frogports work with it unchanged.
  - It can't be kinetic (Java has single inheritance), so a separate Packager Drive does that job. The Drive is a `DirectionalKineticBlock` with FACING pointing at the packager, a stress impact of 8 SU/RPM, and the shaft rendered by `util/BackShaftRenderer` (shared with the Fan Extension).
  - Speed: after Create's tick, the packager counts `animationTicks` down `1 + |RPM|/32` times per tick, never below 1. Create's own final step stays the one that finishes the package and wakes the frogports.
  - Mixins cover the remaining `AllBlocks.PACKAGER` checks: gauge restocker detection, the relocation hint, mechanical arm points, and the tray model.
- **Compressed Frogport** (`compressed_frogport/`): a `FrogportBlockEntity` subclass with a reach of 16. Create's reach is the `packagePortRange` server config, read by `PackagePortPlacementPacket` (server) and `PackagePortTargetSelectionHandler.validateDiff` (client preview, which checks the held item or the placed block). Recoloured partials are swapped in by the renderer and visual mixins.
- **Advanced Factory Gauge** (`advanced_gauge/`):
  - It is not a separate block. The item (a `FactoryPanelBlockItem` subclass that stays out of `Item.BY_BLOCK`, or Create's `FACTORY_GAUGE.isIn`/`asStack` would resolve to it) places Create's gauge block. The new panel's `FactoryPanelBehaviour` is flagged through the `AdvancedPanel` interface (`FactoryPanelBehaviourMixin`, saved as `Advanced` in the panel NBT).
  - Placement marking: Create adds panels in `setPlacedBy`, `useItemOn` and `getStateForPlacement`. `AdvancedFactoryGauge.placing` wraps all three and marks panels that became active.
  - Limits when advanced:
    - 18 inputs (server `addConnection`, client `checkForIssues`).
    - 48-block links (client `FactoryPanelConnectionHandler`; `FactoryPanelConnectionPacket.maxRange` raised).
    - 20-tick request interval.
  - Drops:
    - Single-panel removal is handled by lambdas in `FactoryPanelBlock`, targeted by their compiled names.
    - On a full block break, `FactoryPanelBlockEntity.destroy` pops the right mix of gauges, and the global loot modifier `AdvancedGaugeLootModifier` (on `create:blocks/factory_gauge`) handles the panel the loot table drops.
  - Crafting: Factory Gauge + Logistics Mechanism + Gold Sheet Block. The Logistics Mechanism (plus `incomplete_logistics_mechanism`, a Create `SequencedAssemblyItem`) is made by sequenced assembly from a Precision Mechanism: `recipe/sequenced_assembly/logistics_mechanism.json`.
  - Rendering: inputs 10–18 go in a second grid drawn left of the screen (`FactoryPanelScreenMixin` targets the `inputX`/`inputY` locals by name; Create's jar has local variable tables). Advanced panels use purple partials, chosen through an extra `ModelProperty` in `FactoryPanelModelMixin`.
- **TaCZ automation** (`tacz/`). TaCZ guns, ammo and attachments are all one item each (`tacz:modern_kinetic_gun`, `tacz:ammo`, ...) told apart by custom data, so `TaczCompat.taczKey` compares them by TaCZ id.
  - Mechanical Gunsmith (`tacz/gunsmith/`): a `KineticBlock` powered from below, like the Millstone. The filter slot on top picks the result. Every `tacz:gun_smith_table_crafting` recipe in the recipe manager (any gun pack, plus ours) that makes it is a candidate. The input capability only accepts what a candidate uses, up to two crafts' worth. A craft takes 6400 / RPM ticks. TaCZ builds gun results lazily, so `TaczCompat.output` calls `recipe.init` when needed.
  - Ammo line (`tacz/ammo/`): `CartridgeClass` holds the numbers. A Mechanical Saw cuts a Block of Copper Sheets into casings. Sequenced Assembly turns a casing into a cartridge pack. Generated Gun Smith Table recipes in `recipe/gunsmith/` turn packs into each caliber of TaCZ's group (explosives excluded). They also show up in TaCZ's own table.
  - TaCZ's Ammo Storage registers no item capability; `TaczCompat.registerCapabilities` adds one.
  - Deployer ammo loading: `AmmoLoading.onDeployerRecipeSearch` answers Create's `DeployerRecipeSearchEvent` with the marker `AmmoLoadingRecipe`. `BeltDeployerCallbacksMixin` then loads the held ammo into the gun or Ammo Box on the belt or Depot.
  - Deployer firing (`DeployerGuns`):
    - `DeployerHandlerMixin` fires instead of using the item in use mode. Its `mode` argument is `@Coerce Object`, because Create's `Mode` enum is package-private.
    - Create never ticks its fake player, so `DeployerBlockEntityMixin` runs TaCZ's bolt and heat updates by rebuilding TaCZ's helper classes around the shooter's data holder. The same mixin keeps ammo for the held gun out of Create's overflow sweep.
    - `DeployerItemHandlerMixin` adds an always-empty extra slot that accepts that ammo. Insert helpers skip full slots, and the held slot holds the gun.
    - Reloading refills the magazine directly from the kept ammo. TaCZ's reload state machine isn't used.
- **Extreme Blaze Burner** (`extreme_burner/`): Create's `HeatLevel` enum can't be extended, so Ultra is an extra `ULTRA` boolean blockstate property alongside `HEAT_LEVEL = SEETHING`. Create's machines therefore see Ultra as superheated. Render mixins swap in purple partials and the flame sprite shift when `ULTRA` is set.

### Rendering gotchas

- Textures with transparent pixels need `"render_type": "minecraft:cutout"` (or `cutout_mipped`) in the block model JSON, or the gaps render black.
- A baked-model wrapper that merges several models must only return each sub-model's quads for render layers that model declares. Plain models return their quads for any layer, so see-through parts get drawn again in the solid layer as black. `TieredPipeAttachmentModel.getQuads` shows the fix.
- Most compressed models are child JSONs that `parent` Create's model and override its texture keys (`#0`, `#1`, ...). Textures are recoloured placeholders of Create's.

## Data / assets

- Recipes: `src/main/resources/data/createevenmorerecipes/recipe/<type>/` (`crafting/`, `compacting/`, `mixing/`, `milling/`, `pressing/`, `splashing/`, and our own `sweetening/`, `melting/`, `fluxing/`). `guide/create_recipe_guide.md` documents Create 6 recipe JSON (singular `recipe/` folder; results use `"id"`). `guide/adding_blocks.md` walks through adding a block (models, blockstates, loot, tool tags, render types, connected textures).
- Every block needs a blockstate, models, a loot table, a lang entry, and an entry in `data/minecraft/tags/block/mineable/*.json`.
- The `colorful_block` and `transparent_floor` blocks, `Config`, and the example log lines are leftovers from the MDK/tutorial template.
- `guide/` is also where in-game screenshots get dropped for debugging. They aren't meant to be committed. `guide/refrences.md` is notes from a different mod.
