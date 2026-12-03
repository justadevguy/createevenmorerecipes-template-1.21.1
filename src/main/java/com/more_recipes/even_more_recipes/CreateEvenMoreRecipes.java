package com.more_recipes.even_more_recipes;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.more_recipes.even_more_recipes.bulk_processing.BulkFanTypes;
import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlock;
import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedArmPoints;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.waterwheel.CompressedWaterWheelBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.windmill.CompressedWindmillBearingBlock;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.deployer.CompressedDeployerBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.deployer.CompressedDeployerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.mixer.CompressedMixerBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.mixer.CompressedMixerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.millstone.CompressedMillstoneBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.millstone.CompressedMillstoneBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.press.CompressedPressBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.press.CompressedPressBlockEntity;
import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGaugeItem;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedGaugeLootModifier;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlock;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlock;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlockEntity;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedSteamEngineBlock;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedSteamEngineBlockEntity;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedEncasedPipeBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedFluidPipeBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedFluidValveBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedSmartFluidPipeBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedGlassFluidPipeBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedPumpBlock;
import com.more_recipes.even_more_recipes.compressed_pipes.CompressedPumpBlockEntity;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlock;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlockEntity;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlock;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedFluidTankBlockEntity;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlockEntity;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlock;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;
import com.more_recipes.even_more_recipes.sweetening.Sweetening;
import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerMovementBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerMovingInteraction;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankItem;
import com.simibubi.create.content.fluids.tank.FluidTankMovementBehavior;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.level.block.SoundType;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateEvenMoreRecipes.MODID)
public class CreateEvenMoreRecipes {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "createevenmorerecipes";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "createevenmorerecipes" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "createevenmorerecipes" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "createevenmorerecipes" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<ColorfulBlock> COLORFUL_BLOCK = BLOCKS.registerBlock(
        "colorful_block",
        ColorfulBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0f, 6.0f)
                .sound(SoundType.METAL)   // import net.minecraft.world.level.block.SoundType
                .noOcclusion()            // don't hide neighbouring faces
                .requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> COLORFUL_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(COLORFUL_BLOCK);

    // TransparentBlock is the class vanilla glass uses: light passes through without dimming,
    // sunlight reaches the ground below, and touching faces between two of these are hidden.
    public static final DeferredBlock<TransparentBlock> TRANSPARENT_FLOOR = BLOCKS.registerBlock(
        "transparent_floor",
        TransparentBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .strength(1.0f, 6.0f)
                .sound(SoundType.GLASS)
                .noOcclusion()            // don't hide neighbouring faces
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> TRANSPARENT_FLOOR_ITEM = ITEMS.registerSimpleBlockItem(TRANSPARENT_FLOOR);

    // Block entities hold per-block data and logic (here: Create's rotation/stress state).
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    // Encased Fan Extension: a kinetic block that speeds up the Encased Fan it is placed against.
    public static final DeferredBlock<FanExtensionBlock> FAN_EXTENSION = BLOCKS.registerBlock(
        "fan_extension",
        FanExtensionBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.TERRACOTTA_BROWN)
                .strength(1.5f, 6.0f)
                .sound(SoundType.METAL)
                .noOcclusion());              // the back face is recessed around the shaft

    public static final DeferredItem<BlockItem> FAN_EXTENSION_ITEM = ITEMS.registerSimpleBlockItem(FAN_EXTENSION);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FanExtensionBlockEntity>> FAN_EXTENSION_BE =
        BLOCK_ENTITY_TYPES.register("fan_extension",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new FanExtensionBlockEntity(CreateEvenMoreRecipes.FAN_EXTENSION_BE.get(), pos, state),
                    FAN_EXTENSION.get()).build(null));

    // Block of Copper Sheet: storage block for 9 Copper Sheets, used to craft the Compressed Fluid Tank.
    public static final DeferredBlock<net.minecraft.world.level.block.Block> COPPER_SHEET_BLOCK = BLOCKS.registerSimpleBlock(
        "copper_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK));

    public static final DeferredItem<BlockItem> COPPER_SHEET_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(COPPER_SHEET_BLOCK);

    // Blocks of Iron / Gold Sheet: storage blocks for 9 Iron / Golden Sheets (the iron one goes into Ultra Glue).
    public static final DeferredBlock<net.minecraft.world.level.block.Block> IRON_SHEET_BLOCK = BLOCKS.registerSimpleBlock(
        "iron_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));

    public static final DeferredItem<BlockItem> IRON_SHEET_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(IRON_SHEET_BLOCK);

    public static final DeferredBlock<net.minecraft.world.level.block.Block> GOLD_SHEET_BLOCK = BLOCKS.registerSimpleBlock(
        "gold_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK));

    public static final DeferredItem<BlockItem> GOLD_SHEET_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(GOLD_SHEET_BLOCK);

    // Ultra Glue: Create's Super Glue (durability 99) with 20x the durability. Create's glue code checks
    // "instanceof SuperGlueItem" (plus AllItems.SUPER_GLUE in two places, see SuperGlueHandlerMixin /
    // AbstractChassisBlockMixin), so it works everywhere Super Glue does.
    public static final int ULTRA_GLUE_DURABILITY = 99 * 20;

    public static final DeferredItem<SuperGlueItem> ULTRA_GLUE = ITEMS.registerItem(
        "ultra_glue",
        SuperGlueItem::new,
        new Item.Properties().stacksTo(1).durability(ULTRA_GLUE_DURABILITY));

    // Compressed Fluid Tank: a Create Fluid Tank holding 10x as much per block.
    // Same properties Create gives its own tank.
    public static final DeferredBlock<CompressedFluidTankBlock> COMPRESSED_FLUID_TANK = BLOCKS.registerBlock(
        "compressed_fluid_tank",
        CompressedFluidTankBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
                .noOcclusion()
                .isRedstoneConductor((state, level, pos) -> true));

    // FluidTankItem places a whole layer at once when you stack onto a wide tank.
    public static final DeferredItem<FluidTankItem> COMPRESSED_FLUID_TANK_ITEM = ITEMS.registerItem(
        "compressed_fluid_tank",
        properties -> new FluidTankItem(COMPRESSED_FLUID_TANK.get(), properties));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedFluidTankBlockEntity>> COMPRESSED_FLUID_TANK_BE =
        BLOCK_ENTITY_TYPES.register("compressed_fluid_tank",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedFluidTankBlockEntity(CreateEvenMoreRecipes.COMPRESSED_FLUID_TANK_BE.get(), pos, state),
                    COMPRESSED_FLUID_TANK.get()).build(null));

    // Compressed Steam Engine: runs on a Compressed Fluid Tank and gives 5x a normal engine's stress capacity.
    public static final DeferredBlock<CompressedSteamEngineBlock> COMPRESSED_STEAM_ENGINE = BLOCKS.registerBlock(
        "compressed_steam_engine",
        CompressedSteamEngineBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK));

    public static final DeferredItem<BlockItem> COMPRESSED_STEAM_ENGINE_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_STEAM_ENGINE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedSteamEngineBlockEntity>> COMPRESSED_STEAM_ENGINE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_steam_engine",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedSteamEngineBlockEntity(CreateEvenMoreRecipes.COMPRESSED_STEAM_ENGINE_BE.get(), pos, state),
                    COMPRESSED_STEAM_ENGINE.get()).build(null));

    // Compressed pipe network: only connects to other compressed pipe-network blocks (and to any fluid container).
    public static final DeferredBlock<CompressedFluidPipeBlock> COMPRESSED_FLUID_PIPE = BLOCKS.registerBlock(
        "compressed_fluid_pipe",
        CompressedFluidPipeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).forceSolidOff());

    public static final DeferredItem<BlockItem> COMPRESSED_FLUID_PIPE_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_FLUID_PIPE);

    // Made in-world from a Compressed Fluid Pipe (copper casing / wrench), so no items; they drop the pipe.
    public static final DeferredBlock<CompressedEncasedPipeBlock> COMPRESSED_ENCASED_FLUID_PIPE = BLOCKS.registerBlock(
        "compressed_encased_fluid_pipe",
        CompressedEncasedPipeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY));

    public static final DeferredBlock<CompressedGlassFluidPipeBlock> COMPRESSED_GLASS_FLUID_PIPE = BLOCKS.registerBlock(
        "compressed_glass_fluid_pipe",
        CompressedGlassFluidPipeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion());

    public static final DeferredBlock<CompressedPumpBlock> COMPRESSED_PUMP = BLOCKS.registerBlock(
        "compressed_mechanical_pump",
        CompressedPumpBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.STONE));

    public static final DeferredItem<BlockItem> COMPRESSED_PUMP_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_PUMP);

    public static final DeferredBlock<CompressedSmartFluidPipeBlock> COMPRESSED_SMART_FLUID_PIPE = BLOCKS.registerBlock(
        "compressed_smart_fluid_pipe",
        CompressedSmartFluidPipeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW));

    public static final DeferredItem<BlockItem> COMPRESSED_SMART_FLUID_PIPE_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_SMART_FLUID_PIPE);

    public static final DeferredBlock<CompressedFluidValveBlock> COMPRESSED_FLUID_VALVE = BLOCKS.registerBlock(
        "compressed_fluid_valve",
        CompressedFluidValveBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK));

    public static final DeferredItem<BlockItem> COMPRESSED_FLUID_VALVE_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_FLUID_VALVE);

    // Pipes reuse Create's block entity classes; their own types keep them apart from Create's blocks.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> COMPRESSED_FLUID_PIPE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_fluid_pipe",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new FluidPipeBlockEntity(CreateEvenMoreRecipes.COMPRESSED_FLUID_PIPE_BE.get(), pos, state),
                    COMPRESSED_FLUID_PIPE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> COMPRESSED_ENCASED_FLUID_PIPE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_encased_fluid_pipe",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new FluidPipeBlockEntity(CreateEvenMoreRecipes.COMPRESSED_ENCASED_FLUID_PIPE_BE.get(), pos, state),
                    COMPRESSED_ENCASED_FLUID_PIPE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StraightPipeBlockEntity>> COMPRESSED_GLASS_FLUID_PIPE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_glass_fluid_pipe",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new StraightPipeBlockEntity(CreateEvenMoreRecipes.COMPRESSED_GLASS_FLUID_PIPE_BE.get(), pos, state),
                    COMPRESSED_GLASS_FLUID_PIPE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedPumpBlockEntity>> COMPRESSED_PUMP_BE =
        BLOCK_ENTITY_TYPES.register("compressed_mechanical_pump",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedPumpBlockEntity(CreateEvenMoreRecipes.COMPRESSED_PUMP_BE.get(), pos, state),
                    COMPRESSED_PUMP.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmartFluidPipeBlockEntity>> COMPRESSED_SMART_FLUID_PIPE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_smart_fluid_pipe",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new SmartFluidPipeBlockEntity(CreateEvenMoreRecipes.COMPRESSED_SMART_FLUID_PIPE_BE.get(), pos, state),
                    COMPRESSED_SMART_FLUID_PIPE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidValveBlockEntity>> COMPRESSED_FLUID_VALVE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_fluid_valve",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new FluidValveBlockEntity(CreateEvenMoreRecipes.COMPRESSED_FLUID_VALVE_BE.get(), pos, state),
                    COMPRESSED_FLUID_VALVE.get()).build(null));

    // Extreme Blaze Burner: always Heated; fuel -> Superheated; Blaze Cake -> Ultra-heated (runs compressed boilers).
    public static final DeferredBlock<ExtremeBlazeBurnerBlock> EXTREME_BLAZE_BURNER = BLOCKS.registerBlock(
        "extreme_blaze_burner",
        ExtremeBlazeBurnerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
                .mapColor(MapColor.COLOR_RED)
                .lightLevel(state -> 15)
                .requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> EXTREME_BLAZE_BURNER_ITEM = ITEMS.registerSimpleBlockItem(EXTREME_BLAZE_BURNER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtremeBlazeBurnerBlockEntity>> EXTREME_BLAZE_BURNER_BE =
        BLOCK_ENTITY_TYPES.register("extreme_blaze_burner",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new ExtremeBlazeBurnerBlockEntity(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER_BE.get(), pos, state),
                    EXTREME_BLAZE_BURNER.get()).build(null));

    // Bulk Sweetening foods (made by an Encased Fan blowing through sugar cane; see sweetening/).
    public static final DeferredItem<Item> CANDIED_APPLE = ITEMS.registerSimpleItem("candied_apple",
        new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f).build()));
    public static final DeferredItem<Item> SUGARED_BERRIES = ITEMS.registerSimpleItem("sugared_berries",
        new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.2f).build()));
    public static final DeferredItem<Item> SUGARED_GLOW_BERRIES = ITEMS.registerSimpleItem("sugared_glow_berries",
        new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.2f).build()));
    public static final DeferredItem<Item> CANDIED_MELON = ITEMS.registerSimpleItem("candied_melon",
        new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).build()));
    public static final DeferredItem<Item> SWEET_COCOA = ITEMS.registerSimpleItem("sweet_cocoa",
        new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).fast().build()));

    // Compressed Spout: 10,000 mB tank, fills a whole stack per cycle.
    public static final DeferredBlock<CompressedSpoutBlock> COMPRESSED_SPOUT = BLOCKS.registerBlock(
        "compressed_spout",
        CompressedSpoutBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion());

    // Like Create's spout item: placed above a belt or depot, it leaves the one-block gap the spout needs.
    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_SPOUT_ITEM = ITEMS.registerItem(
        "compressed_spout",
        props -> new AssemblyOperatorBlockItem(COMPRESSED_SPOUT.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedSpoutBlockEntity>> COMPRESSED_SPOUT_BE =
        BLOCK_ENTITY_TYPES.register("compressed_spout",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedSpoutBlockEntity(CreateEvenMoreRecipes.COMPRESSED_SPOUT_BE.get(), pos, state),
                    COMPRESSED_SPOUT.get()).build(null));

    // Compressed Item Drain: 16,000 mB tank, empties a whole stack per cycle.
    public static final DeferredBlock<CompressedItemDrainBlock> COMPRESSED_ITEM_DRAIN = BLOCKS.registerBlock(
        "compressed_item_drain",
        CompressedItemDrainBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion());

    public static final DeferredItem<BlockItem> COMPRESSED_ITEM_DRAIN_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_ITEM_DRAIN);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedItemDrainBlockEntity>> COMPRESSED_ITEM_DRAIN_BE =
        BLOCK_ENTITY_TYPES.register("compressed_item_drain",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedItemDrainBlockEntity(CreateEvenMoreRecipes.COMPRESSED_ITEM_DRAIN_BE.get(), pos, state),
                    COMPRESSED_ITEM_DRAIN.get()).build(null));

    // Compressed kinetic machines: a tier above Create's, faster and working on whole stacks, for 8x the stress.
    public static final DeferredBlock<CompressedMillstoneBlock> COMPRESSED_MILLSTONE = BLOCKS.registerBlock(
        "compressed_millstone",
        CompressedMillstoneBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.METAL));

    public static final DeferredItem<BlockItem> COMPRESSED_MILLSTONE_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_MILLSTONE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedMillstoneBlockEntity>> COMPRESSED_MILLSTONE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_millstone",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedMillstoneBlockEntity(CreateEvenMoreRecipes.COMPRESSED_MILLSTONE_BE.get(), pos, state),
                    COMPRESSED_MILLSTONE.get()).build(null));

    public static final DeferredBlock<CompressedPressBlock> COMPRESSED_PRESS = BLOCKS.registerBlock(
        "compressed_mechanical_press",
        CompressedPressBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.PODZOL));

    // Placed above a belt, depot or basin, it leaves the one-block gap the press needs.
    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_PRESS_ITEM = ITEMS.registerItem(
        "compressed_mechanical_press",
        props -> new AssemblyOperatorBlockItem(COMPRESSED_PRESS.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedPressBlockEntity>> COMPRESSED_PRESS_BE =
        BLOCK_ENTITY_TYPES.register("compressed_mechanical_press",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedPressBlockEntity(CreateEvenMoreRecipes.COMPRESSED_PRESS_BE.get(), pos, state),
                    COMPRESSED_PRESS.get()).build(null));

    public static final DeferredBlock<CompressedMixerBlock> COMPRESSED_MIXER = BLOCKS.registerBlock(
        "compressed_mechanical_mixer",
        CompressedMixerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.STONE));

    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_MIXER_ITEM = ITEMS.registerItem(
        "compressed_mechanical_mixer",
        props -> new AssemblyOperatorBlockItem(COMPRESSED_MIXER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedMixerBlockEntity>> COMPRESSED_MIXER_BE =
        BLOCK_ENTITY_TYPES.register("compressed_mechanical_mixer",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedMixerBlockEntity(CreateEvenMoreRecipes.COMPRESSED_MIXER_BE.get(), pos, state),
                    COMPRESSED_MIXER.get()).build(null));

    public static final DeferredBlock<CompressedDeployerBlock> COMPRESSED_DEPLOYER = BLOCKS.registerBlock(
        "compressed_deployer",
        CompressedDeployerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.PODZOL));

    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_DEPLOYER_ITEM = ITEMS.registerItem(
        "compressed_deployer",
        props -> new AssemblyOperatorBlockItem(COMPRESSED_DEPLOYER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedDeployerBlockEntity>> COMPRESSED_DEPLOYER_BE =
        BLOCK_ENTITY_TYPES.register("compressed_deployer",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedDeployerBlockEntity(CreateEvenMoreRecipes.COMPRESSED_DEPLOYER_BE.get(), pos, state),
                    COMPRESSED_DEPLOYER.get()).build(null));

    public static final DeferredBlock<CompressedCrushingWheelBlock> COMPRESSED_CRUSHING_WHEEL = BLOCKS.registerBlock(
        "compressed_crushing_wheel",
        CompressedCrushingWheelBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.METAL));

    public static final DeferredItem<BlockItem> COMPRESSED_CRUSHING_WHEEL_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_CRUSHING_WHEEL);

    // The wheels' own BE is Create's (fixControllers calls our block's updateControllers).
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrushingWheelBlockEntity>> COMPRESSED_CRUSHING_WHEEL_BE =
        BLOCK_ENTITY_TYPES.register("compressed_crushing_wheel",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CrushingWheelBlockEntity(CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_BE.get(), pos, state),
                    COMPRESSED_CRUSHING_WHEEL.get()).build(null));

    // Invisible block placed between two wheels, which does the crushing (no item; same properties as Create's).
    public static final DeferredBlock<CompressedCrushingWheelControllerBlock> COMPRESSED_CRUSHING_WHEEL_CONTROLLER = BLOCKS.registerBlock(
        "compressed_crushing_wheel_controller",
        CompressedCrushingWheelControllerBlock::new,
        BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .noOcclusion()
                .noLootTable()
                .air()
                .noCollission()
                .pushReaction(PushReaction.BLOCK));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedCrushingWheelControllerBlockEntity>> COMPRESSED_CRUSHING_WHEEL_CONTROLLER_BE =
        BLOCK_ENTITY_TYPES.register("compressed_crushing_wheel_controller",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedCrushingWheelControllerBlockEntity(
                        CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_CONTROLLER_BE.get(), pos, state),
                    COMPRESSED_CRUSHING_WHEEL_CONTROLLER.get()).build(null));

    // Compressed generators: same speed as Create's, 4x the stress capacity.
    public static final DeferredBlock<CompressedWaterWheelBlock> COMPRESSED_WATER_WHEEL = BLOCKS.registerBlock(
        "compressed_water_wheel",
        CompressedWaterWheelBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().mapColor(MapColor.DIRT));

    public static final DeferredItem<BlockItem> COMPRESSED_WATER_WHEEL_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_WATER_WHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterWheelBlockEntity>> COMPRESSED_WATER_WHEEL_BE =
        BLOCK_ENTITY_TYPES.register("compressed_water_wheel",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new WaterWheelBlockEntity(CreateEvenMoreRecipes.COMPRESSED_WATER_WHEEL_BE.get(), pos, state),
                    COMPRESSED_WATER_WHEEL.get()).build(null));

    public static final DeferredBlock<CompressedWindmillBearingBlock> COMPRESSED_WINDMILL_BEARING = BLOCKS.registerBlock(
        "compressed_windmill_bearing",
        CompressedWindmillBearingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.PODZOL));

    public static final DeferredItem<BlockItem> COMPRESSED_WINDMILL_BEARING_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_WINDMILL_BEARING);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindmillBearingBlockEntity>> COMPRESSED_WINDMILL_BEARING_BE =
        BLOCK_ENTITY_TYPES.register("compressed_windmill_bearing",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new WindmillBearingBlockEntity(CreateEvenMoreRecipes.COMPRESSED_WINDMILL_BEARING_BE.get(), pos, state),
                    COMPRESSED_WINDMILL_BEARING.get()).build(null));

    // Compressed Frogport: Create's frogport with a 16-block reach (see compressed_frogport/).
    public static final DeferredBlock<CompressedFrogportBlock> COMPRESSED_FROGPORT = BLOCKS.registerBlock(
        "compressed_frogport",
        CompressedFrogportBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
                .noOcclusion()
                .mapColor(MapColor.TERRACOTTA_BLUE)
                .sound(SoundType.NETHERITE_BLOCK));

    // PackagePortItem asks the client for the target picked on a chain conveyor once the block is placed.
    public static final DeferredItem<PackagePortItem> COMPRESSED_FROGPORT_ITEM = ITEMS.registerItem(
        "compressed_frogport",
        props -> new PackagePortItem(COMPRESSED_FROGPORT.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedFrogportBlockEntity>> COMPRESSED_FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("compressed_frogport",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedFrogportBlockEntity(CreateEvenMoreRecipes.COMPRESSED_FROGPORT_BE.get(), pos, state),
                    COMPRESSED_FROGPORT.get()).build(null));

    // Compressed Packager: Create's packager, sped up by a Packager Drive next to it (see compressed_packager/).
    public static final DeferredBlock<CompressedPackagerBlock> COMPRESSED_PACKAGER = BLOCKS.registerBlock(
        "compressed_packager",
        CompressedPackagerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
                .noOcclusion()
                .isRedstoneConductor((state, level, pos) -> false)
                .mapColor(MapColor.TERRACOTTA_BLUE)
                .sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<BlockItem> COMPRESSED_PACKAGER_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_PACKAGER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedPackagerBlockEntity>> COMPRESSED_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("compressed_packager",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedPackagerBlockEntity(CreateEvenMoreRecipes.COMPRESSED_PACKAGER_BE.get(), pos, state),
                    COMPRESSED_PACKAGER.get()).build(null));

    // Packager Drive: takes rotation (8 SU per RPM) and speeds up the Compressed Packager it faces.
    public static final DeferredBlock<PackagerDriveBlock> PACKAGER_DRIVE = BLOCKS.registerBlock(
        "packager_drive",
        PackagerDriveBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion());

    public static final DeferredItem<BlockItem> PACKAGER_DRIVE_ITEM = ITEMS.registerSimpleBlockItem(PACKAGER_DRIVE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackagerDriveBlockEntity>> PACKAGER_DRIVE_BE =
        BLOCK_ENTITY_TYPES.register("packager_drive",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new PackagerDriveBlockEntity(CreateEvenMoreRecipes.PACKAGER_DRIVE_BE.get(), pos, state),
                    PACKAGER_DRIVE.get()).build(null));

    // Advanced Factory Gauge: places a panel on Create's own gauge block, flagged as advanced (see advanced_gauge/).
    public static final DeferredItem<AdvancedFactoryGaugeItem> ADVANCED_FACTORY_GAUGE = ITEMS.registerItem(
        "advanced_factory_gauge",
        props -> new AdvancedFactoryGaugeItem(AllBlocks.FACTORY_GAUGE.get(), props));

    // Logistics Mechanism: the Advanced Factory Gauge's crafting part, made by sequenced assembly from a
    // Precision Mechanism (recipe/sequenced_assembly/logistics_mechanism.json). The incomplete item shows progress.
    public static final DeferredItem<Item> LOGISTICS_MECHANISM = ITEMS.registerSimpleItem("logistics_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_LOGISTICS_MECHANISM = ITEMS.registerItem(
        "incomplete_logistics_mechanism",
        SequencedAssemblyItem::new,
        new Item.Properties().stacksTo(1));

    // Breaking a gauge block whose panels are all advanced drops Advanced Factory Gauges (see AdvancedGaugeLootModifier).
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    static {
        LOOT_MODIFIERS.register("advanced_factory_gauge", () -> AdvancedGaugeLootModifier.CODEC);
    }

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public CreateEvenMoreRecipes(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so block entities get registered
        BLOCK_ENTITY_TYPES.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        // Bulk Sweetening: recipe type, serializer and the fan processing type
        Sweetening.register(modEventBus);
        // Bulk Melting / Bulk Fluxing: recipe types and Encased Fan processing types
        BulkRecipeTypes.register(modEventBus);
        BulkFanTypes.register(modEventBus);
        // Mechanical Arm support for the compressed machines
        CompressedArmPoints.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (CreateEvenMoreRecipes) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));

        // Hook the Compressed Fluid Tank into the same Create systems as its own tank
        // (Create does this through Registrate, which we don't use).
        event.enqueueWork(() -> {
            // Keeps the fluid when the tank is moved on a contraption.
            MountedFluidStorageType.REGISTRY.register(COMPRESSED_FLUID_TANK.get(), AllMountedStorageTypes.FLUID_TANK.get());
            // Animates the fluid level on moving contraptions.
            MovementBehaviour.REGISTRY.register(COMPRESSED_FLUID_TANK.get(), new FluidTankMovementBehavior());
            // Display Links can show boiler status.
            DisplaySource.BY_BLOCK.add(COMPRESSED_FLUID_TANK.get(), AllDisplaySources.BOILER.get());

            // Engine output: the powered shaft multiplies this by the boiler's efficiency.
            // Follows Create's steam engine stress config, times 5.
            BlockStressValues.CAPACITIES.register(COMPRESSED_STEAM_ENGINE.get(),
                () -> BlockStressValues.getCapacity(AllBlocks.STEAM_ENGINE.get()) * CompressedSteamEngineBlock.CAPACITY_MULTIPLIER);
            // Copper casing on a Compressed Fluid Pipe makes the encased version.
            EncasingRegistry.addVariant(COMPRESSED_FLUID_PIPE.get(), COMPRESSED_ENCASED_FLUID_PIPE.get());
            // Pump stress: 8x Create's pump (follows Create's stress config).
            BlockStressValues.IMPACTS.register(COMPRESSED_PUMP.get(),
                () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PUMP.get()) * CompressedPumpBlock.STRESS_MULTIPLIER);

            // Valve stress: same as Create's valve (follows Create's stress config).
            BlockStressValues.IMPACTS.register(COMPRESSED_FLUID_VALVE.get(),
                () -> BlockStressValues.getImpact(AllBlocks.FLUID_VALVE.get()));

            // Boiler heat like Create's burner (Heated 1, Superheated 2). Compressed boilers only count
            // Ultra-heated ones (see BoilerDataMixin).
            BoilerHeater.REGISTRY.register(EXTREME_BLAZE_BURNER.get(), BoilerHeater.BLAZE_BURNER);

            // Compressed machines: 8x the stress of Create's (follows Create's stress config).
            BlockStressValues.IMPACTS.register(COMPRESSED_MILLSTONE.get(),
                () -> BlockStressValues.getImpact(AllBlocks.MILLSTONE.get()) * CompressedMillstoneBlock.STRESS_MULTIPLIER);
            BlockStressValues.IMPACTS.register(COMPRESSED_PRESS.get(),
                () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PRESS.get()) * CompressedPressBlock.STRESS_MULTIPLIER);
            BlockStressValues.IMPACTS.register(COMPRESSED_MIXER.get(),
                () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_MIXER.get()) * CompressedMixerBlock.STRESS_MULTIPLIER);
            BlockStressValues.IMPACTS.register(COMPRESSED_DEPLOYER.get(),
                () -> BlockStressValues.getImpact(AllBlocks.DEPLOYER.get()) * CompressedDeployerBlock.STRESS_MULTIPLIER);
            BlockStressValues.IMPACTS.register(COMPRESSED_CRUSHING_WHEEL.get(),
                () -> BlockStressValues.getImpact(AllBlocks.CRUSHING_WHEEL.get()) * CompressedCrushingWheelBlock.STRESS_MULTIPLIER);
            // Compressed generators: 4x Create's capacity; same speeds as Create's for the tooltip.
            BlockStressValues.CAPACITIES.register(COMPRESSED_WATER_WHEEL.get(),
                () -> BlockStressValues.getCapacity(AllBlocks.WATER_WHEEL.get()) * CompressedWaterWheelBlock.CAPACITY_MULTIPLIER);
            BlockStressValues.RPM.register(COMPRESSED_WATER_WHEEL.get(), new BlockStressValues.GeneratedRpm(8, false));
            BlockStressValues.CAPACITIES.register(COMPRESSED_WINDMILL_BEARING.get(),
                () -> BlockStressValues.getCapacity(AllBlocks.WINDMILL_BEARING.get()) * CompressedWindmillBearingBlock.CAPACITY_MULTIPLIER);
            BlockStressValues.RPM.register(COMPRESSED_WINDMILL_BEARING.get(), new BlockStressValues.GeneratedRpm(16, true));
            // The Compressed Deployer still works on contraptions (as a normal-speed deployer).
            MovementBehaviour.REGISTRY.register(COMPRESSED_DEPLOYER.get(), new DeployerMovementBehaviour());
            MovingInteractionBehaviour.REGISTRY.register(COMPRESSED_DEPLOYER.get(), new DeployerMovingInteraction());
            // Packager Drive stress: 8 SU per RPM.
            BlockStressValues.IMPACTS.register(PACKAGER_DRIVE.get(), () -> PackagerDriveBlock.STRESS_IMPACT);

            // Tooltip info: like Create's engine, up to 64 RPM.
            BlockStressValues.RPM.register(COMPRESSED_STEAM_ENGINE.get(), new BlockStressValues.GeneratedRpm(64, true));

            // Create's "Kinetic Stress Capacity / Impact" item tooltip (Create adds it to its own items through
            // Registrate). Shows the values registered above, e.g. the compressed engine's capacity.
            for (DeferredHolder<Item, ? extends Item> entry : ITEMS.getEntries()) {
                KineticStats stats = KineticStats.create(entry.get());
                if (stats != null)
                    TooltipModifier.REGISTRY.register(entry.get(), stats);
            }
        });
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        CompressedFluidTankBlockEntity.registerCapabilities(event);
        CompressedSpoutBlockEntity.registerCapabilities(event, COMPRESSED_SPOUT_BE.get());
        CompressedItemDrainBlockEntity.registerCapabilities(event, COMPRESSED_ITEM_DRAIN_BE.get());
        CompressedMillstoneBlockEntity.registerCapabilities(event, COMPRESSED_MILLSTONE_BE.get());
        CompressedDeployerBlockEntity.registerCapabilities(event, COMPRESSED_DEPLOYER_BE.get());
        CompressedCrushingWheelControllerBlockEntity.registerCapabilities(event, COMPRESSED_CRUSHING_WHEEL_CONTROLLER_BE.get());
        CompressedFrogportBlockEntity.registerCapabilities(event, COMPRESSED_FROGPORT_BE.get());
        CompressedPackagerBlockEntity.registerCapabilities(event, COMPRESSED_PACKAGER_BE.get());
    }

    // Add the example block item to the building blocks tab
    
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(COLORFUL_BLOCK_ITEM);
            event.accept(TRANSPARENT_FLOOR_ITEM);
        }
        if (event.getTabKey() == AllCreativeModeTabs.BASE_CREATIVE_TAB.getKey()) {
            event.accept(FAN_EXTENSION_ITEM);
            event.accept(COPPER_SHEET_BLOCK_ITEM);
            event.accept(IRON_SHEET_BLOCK_ITEM);
            event.accept(GOLD_SHEET_BLOCK_ITEM);
            event.accept(ULTRA_GLUE);
            event.accept(COMPRESSED_FLUID_TANK_ITEM);
            event.accept(COMPRESSED_STEAM_ENGINE_ITEM);
            event.accept(COMPRESSED_FLUID_PIPE_ITEM);
            event.accept(COMPRESSED_PUMP_ITEM);
            event.accept(COMPRESSED_SMART_FLUID_PIPE_ITEM);
            event.accept(COMPRESSED_FLUID_VALVE_ITEM);
            event.accept(COMPRESSED_SPOUT_ITEM);
            event.accept(COMPRESSED_ITEM_DRAIN_ITEM);
            event.accept(COMPRESSED_MILLSTONE_ITEM);
            event.accept(COMPRESSED_PRESS_ITEM);
            event.accept(COMPRESSED_MIXER_ITEM);
            event.accept(COMPRESSED_DEPLOYER_ITEM);
            event.accept(COMPRESSED_CRUSHING_WHEEL_ITEM);
            event.accept(COMPRESSED_WATER_WHEEL_ITEM);
            event.accept(COMPRESSED_WINDMILL_BEARING_ITEM);
            event.accept(EXTREME_BLAZE_BURNER_ITEM);
            event.accept(COMPRESSED_PACKAGER_ITEM);
            event.accept(PACKAGER_DRIVE_ITEM);
            event.accept(ADVANCED_FACTORY_GAUGE);
            event.accept(LOGISTICS_MECHANISM);
            event.accept(COMPRESSED_FROGPORT_ITEM);
            event.accept(CANDIED_APPLE);
            event.accept(SUGARED_BERRIES);
            event.accept(SUGARED_GLOW_BERRIES);
            event.accept(CANDIED_MELON);
            event.accept(SWEET_COCOA);
        }
    }
    
    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
}
