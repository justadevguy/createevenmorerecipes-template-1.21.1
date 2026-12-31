package com.more_recipes.even_more_recipes;

import java.util.List;
import java.util.function.Consumer;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.thermal.Thermal;
import com.more_recipes.even_more_recipes.fabrication.Fabrication;
import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.lubrication.Lubrication;
import com.more_recipes.even_more_recipes.industry.Industry;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.tacz.AmmoLoading;
import com.more_recipes.even_more_recipes.tacz.ammo.AmmoParts;
import com.more_recipes.even_more_recipes.tacz.armory.Armory;
import com.more_recipes.even_more_recipes.tacz.arsenal.TaczArsenal;
import com.more_recipes.even_more_recipes.tacz.TaczCompat;
import com.more_recipes.even_more_recipes.tacz.gunsmith.CompressedMechanicalGunsmithBlock;
import com.more_recipes.even_more_recipes.tacz.gunsmith.CompressedMechanicalGunsmithBlockEntity;
import com.more_recipes.even_more_recipes.tacz.gunsmith.MechanicalGunsmithBlock;
import com.more_recipes.even_more_recipes.tacz.gunsmith.MechanicalGunsmithBlockEntity;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.bulk_processing.BulkFanTypes;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.Refinery;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.Centrifuges;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.Autoclaves;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCells;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlock;
import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedArmPoints;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.waterwheel.CompressedWaterWheelBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.windmill.CompressedWindmillBearingBlock;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedDeploying;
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
import com.more_recipes.even_more_recipes.advanced_gauge.TieredFactoryGaugeItem;
import com.more_recipes.even_more_recipes.advanced_gauge.TieredGaugeLootModifier;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlock;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlock;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlockEntity;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlock;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlockEntity;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlockEntity;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlock;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;
import com.more_recipes.even_more_recipes.nozzle.Nozzles;
import com.more_recipes.even_more_recipes.growing.Growing;
import com.more_recipes.even_more_recipes.sanding.Sanding;
import com.more_recipes.even_more_recipes.sweetening.Sweetening;
import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerMovementBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerMovingInteraction;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.createmod.catnip.lang.FontHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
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
import com.more_recipes.even_more_recipes.skywar.SkyWar;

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

    // Alloys for the Bronze and Steel fluid tiers. Bronze: iron + copper in a heated mixer (there is no tin);
    // Steel: 2 iron + 4 coal in a superheated mixer. Sheets are pressed from ingots; sheet blocks craft the
    // compressed tiers, like the Iron Sheet block does for Compressed Iron.
    public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> BRONZE_SHEET = ITEMS.registerSimpleItem("bronze_sheet");
    public static final DeferredBlock<net.minecraft.world.level.block.Block> BRONZE_SHEET_BLOCK = BLOCKS.registerSimpleBlock(
        "bronze_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK));
    public static final DeferredItem<BlockItem> BRONZE_SHEET_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_SHEET_BLOCK);

    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");
    public static final DeferredItem<Item> STEEL_SHEET = ITEMS.registerSimpleItem("steel_sheet");
    public static final DeferredBlock<net.minecraft.world.level.block.Block> STEEL_SHEET_BLOCK = BLOCKS.registerSimpleBlock(
        "steel_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
    public static final DeferredItem<BlockItem> STEEL_SHEET_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(STEEL_SHEET_BLOCK);

    // Block of Brass Sheet: storage block for 9 Brass Sheets, used to craft the Compressed Packager and Frogport.
    public static final DeferredBlock<net.minecraft.world.level.block.Block> BRASS_SHEET_BLOCK = BLOCKS.registerSimpleBlock(
        "brass_sheet_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK));

    public static final DeferredItem<BlockItem> BRASS_SHEET_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(BRASS_SHEET_BLOCK);

    // Ultra Glue: Create's Super Glue (durability 99) with 20x the durability. Create's glue code checks
    // "instanceof SuperGlueItem" (plus AllItems.SUPER_GLUE in two places, see SuperGlueHandlerMixin /
    // AbstractChassisBlockMixin), so it works everywhere Super Glue does.
    public static final int ULTRA_GLUE_DURABILITY = 99 * 20;

    public static final DeferredItem<SuperGlueItem> ULTRA_GLUE = ITEMS.registerItem(
        "ultra_glue",
        SuperGlueItem::new,
        new Item.Properties().stacksTo(1).durability(ULTRA_GLUE_DURABILITY));

    // Tiered versions of Create's fluid blocks (tank, steam engine, pipes, pump, smart pipe, valve). Each tier is
    // its own pipe network; bronze (2x), steel (4x) and the compressed tiers (10x that) hold, pump and generate more.
    public static final FluidSet IRON_FLUIDS = new FluidSet(FluidTier.IRON, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet BRONZE_FLUIDS = new FluidSet(FluidTier.BRONZE, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet STEEL_FLUIDS = new FluidSet(FluidTier.STEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_FLUIDS = new FluidSet(FluidTier.COMPRESSED, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_IRON_FLUIDS = new FluidSet(FluidTier.COMPRESSED_IRON, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_BRONZE_FLUIDS = new FluidSet(FluidTier.COMPRESSED_BRONZE, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_STEEL_FLUIDS = new FluidSet(FluidTier.COMPRESSED_STEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    // Blazesteel (8x) and Compressed Blazesteel (80x): their boilers only take Ultra heat.
    public static final FluidSet BLAZESTEEL_FLUIDS = new FluidSet(FluidTier.BLAZESTEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_BLAZESTEEL_FLUIDS = new FluidSet(FluidTier.COMPRESSED_BLAZESTEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    // Foundry F2: Cast Iron (3x, between Bronze and Steel) and Compressed Cast Iron (30x).
    public static final FluidSet CAST_IRON_FLUIDS = new FluidSet(FluidTier.CAST_IRON, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_CAST_IRON_FLUIDS = new FluidSet(FluidTier.COMPRESSED_CAST_IRON, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    // Frontier FR12: Galvanized (1.5x, between Iron and Bronze) and Compressed Galvanized (15x).
    public static final FluidSet GALVANIZED_FLUIDS = new FluidSet(FluidTier.GALVANIZED, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_GALVANIZED_FLUIDS = new FluidSet(FluidTier.COMPRESSED_GALVANIZED, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    // Titanium update: Titanium (6x, between Steel and Blazesteel) and Compressed Titanium (60x).
    public static final FluidSet TITANIUM_FLUIDS = new FluidSet(FluidTier.TITANIUM, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_TITANIUM_FLUIDS = new FluidSet(FluidTier.COMPRESSED_TITANIUM, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    // Industry IV chat 8: Carbon Steel (7x, between Titanium and Blazesteel) and Compressed Carbon Steel (70x).
    public static final FluidSet CARBON_STEEL_FLUIDS = new FluidSet(FluidTier.CARBON_STEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_CARBON_STEEL_FLUIDS = new FluidSet(FluidTier.COMPRESSED_CARBON_STEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    // Cryosteel chat 2: Cryosteel (9x, above Blazesteel) and Compressed Cryosteel (90x).
    public static final FluidSet CRYOSTEEL_FLUIDS = new FluidSet(FluidTier.CRYOSTEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_CRYOSTEEL_FLUIDS = new FluidSet(FluidTier.COMPRESSED_CRYOSTEEL, BLOCKS, ITEMS, BLOCK_ENTITY_TYPES);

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
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedCrushingWheelBlockEntity>> COMPRESSED_CRUSHING_WHEEL_BE =
        BLOCK_ENTITY_TYPES.register("compressed_crushing_wheel",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new CompressedCrushingWheelBlockEntity(CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_BE.get(), pos, state),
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

    // Mechanical Gunsmith: crafts TaCZ Gun Smith Table recipes automatically (see tacz/gunsmith/).
    public static final DeferredBlock<MechanicalGunsmithBlock> MECHANICAL_GUNSMITH = BLOCKS.registerBlock(
        "mechanical_gunsmith",
        MechanicalGunsmithBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW));

    public static final DeferredItem<BlockItem> MECHANICAL_GUNSMITH_ITEM = ITEMS.registerSimpleBlockItem(MECHANICAL_GUNSMITH);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MechanicalGunsmithBlockEntity>> MECHANICAL_GUNSMITH_BE =
        BLOCK_ENTITY_TYPES.register("mechanical_gunsmith",
            () -> BlockEntityType.Builder.of(
                    (pos, state) -> new MechanicalGunsmithBlockEntity(CreateEvenMoreRecipes.MECHANICAL_GUNSMITH_BE.get(), pos, state),
                    MECHANICAL_GUNSMITH.get()).build(null));

    // Compressed Mechanical Gunsmith: 2x speed, 4 crafts buffered, 4x stress (TaCZ Frontline).
    public static final DeferredBlock<CompressedMechanicalGunsmithBlock> COMPRESSED_MECHANICAL_GUNSMITH = BLOCKS.registerBlock(
        "compressed_mechanical_gunsmith",
        CompressedMechanicalGunsmithBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_YELLOW));

    public static final DeferredItem<BlockItem> COMPRESSED_MECHANICAL_GUNSMITH_ITEM =
        ITEMS.registerSimpleBlockItem(COMPRESSED_MECHANICAL_GUNSMITH);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MechanicalGunsmithBlockEntity>> COMPRESSED_MECHANICAL_GUNSMITH_BE =
        BLOCK_ENTITY_TYPES.register("compressed_mechanical_gunsmith",
            () -> BlockEntityType.Builder.<MechanicalGunsmithBlockEntity>of(
                    (pos, state) -> new CompressedMechanicalGunsmithBlockEntity(CreateEvenMoreRecipes.COMPRESSED_MECHANICAL_GUNSMITH_BE.get(), pos, state),
                    COMPRESSED_MECHANICAL_GUNSMITH.get()).build(null));

    // Factory gauge tiers: each places a panel on Create's own gauge block, carrying its tier (see advanced_gauge/GaugeTier).
    public static final DeferredItem<TieredFactoryGaugeItem> ADVANCED_FACTORY_GAUGE = ITEMS.registerItem(
        "advanced_factory_gauge",
        props -> new TieredFactoryGaugeItem(AllBlocks.FACTORY_GAUGE.get(), props));
    public static final DeferredItem<TieredFactoryGaugeItem> PARALLEL_FACTORY_GAUGE = ITEMS.registerItem(
        "parallel_factory_gauge",
        props -> new TieredFactoryGaugeItem(AllBlocks.FACTORY_GAUGE.get(), props));
    public static final DeferredItem<TieredFactoryGaugeItem> COMPRESSED_PARALLEL_FACTORY_GAUGE = ITEMS.registerItem(
        "compressed_parallel_factory_gauge",
        props -> new TieredFactoryGaugeItem(AllBlocks.FACTORY_GAUGE.get(), props));

    // Logistics Mechanism: the Advanced Factory Gauge's crafting part, made by sequenced assembly from a
    // Precision Mechanism (recipe/sequenced_assembly/logistics_mechanism.json). The incomplete item shows progress.
    public static final DeferredItem<Item> LOGISTICS_MECHANISM = ITEMS.registerSimpleItem("logistics_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_LOGISTICS_MECHANISM = ITEMS.registerItem(
        "incomplete_logistics_mechanism",
        SequencedAssemblyItem::new,
        new Item.Properties().stacksTo(1));

    // Parallel Mechanism: the tier above the Logistics Mechanism, made by sequenced assembly from one
    // (recipe/sequenced_assembly/parallel_mechanism.json). It is the crafting part of the parallel machines.
    public static final DeferredItem<Item> PARALLEL_MECHANISM = ITEMS.registerSimpleItem("parallel_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_PARALLEL_MECHANISM = ITEMS.registerItem(
        "incomplete_parallel_mechanism",
        SequencedAssemblyItem::new,
        new Item.Properties().stacksTo(1));

    // TaCZ ammo line: casings, in-progress packs and cartridge packs (see tacz/ammo/CartridgeClass).
    public static final AmmoParts AMMO_PARTS = new AmmoParts(ITEMS);

    // Breaking a gauge block drops gauges matching its panels' tiers (see TieredGaugeLootModifier). The id predates the
    // Parallel tiers; data/createevenmorerecipes/loot_modifiers/advanced_factory_gauge.json uses it.
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    static {
        LOOT_MODIFIERS.register("advanced_factory_gauge", () -> TieredGaugeLootModifier.CODEC);
        LOOT_MODIFIERS.register("find", () -> com.more_recipes.even_more_recipes.util.FindLootModifier.CODEC); // tools/tables/gen_treasure.py
        LOOT_MODIFIERS.register("culinary_seeds", () -> com.more_recipes.even_more_recipes.culinary.crops.CulinarySeedsLootModifier.CODEC);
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
        SkyWar.register(modEventBus);
        // Bulk Growing and Bulk Sanding: the same for two more fan processing types
        Growing.register(modEventBus);
        Sanding.register(modEventBus);
        // Bulk Melting / Bulk Fluxing: recipe types and Encased Fan processing types
        BulkRecipeTypes.register(modEventBus);
        BulkFanTypes.register(modEventBus);
        // Mechanical Arm support for the compressed machines
        CompressedArmPoints.register(modEventBus);
        // Fluid Canisters: their fluid data component (and, by loading the class, their items)
        Canisters.register(modEventBus);
        // Advanced logistics blocks (Logistics Mechanism tier); loading the class registers them
        AdvancedLogistics.register(modEventBus);
        // Ore refining line: slurry fluids (and, by loading the class, the dust/crystal items)
        OreProcessing.register(modEventBus);
        // Titanium (Grade 6, between Steel and Blazesteel) and Blazesteel (and Ignition Core)
        com.more_recipes.even_more_recipes.titanium.Titanium.init();
        Blazesteel.init();
        // Forged Bronze Sheet and the Thermal Mechanism: loading the class adds their items and block
        Thermal.init();
        // Ore refinery (Brimstone, Etching Acid, Tailings, slag blocks): loading the class adds them
        Refinery.init();
        // Centrifuge Display Source
        Centrifuges.register(modEventBus);
        // Flotation Cell Display Source
        FlotationCells.register(modEventBus);
        // Autoclave Display Source
        Autoclaves.register(modEventBus);
        Thermal.register(modEventBus);
        // Workshop update: its fluids, machines and recipe types (loading the holders), and its own registers
        Workshop.init();
        Workshop.register(modEventBus);
        // Industry update: its shared parts and fluids (loading the holders)
        Industry.init();
        com.more_recipes.even_more_recipes.industry3.frame.Frames.init();
        Industry.register(modEventBus);
        com.more_recipes.even_more_recipes.industry3.frame.Frames.register(modEventBus);
        // Fabrication update: its machines and recipe types (loading the holders), and its own registers
        Fabrication.init();
        Fabrication.register(modEventBus);
        // Foundry update: the Cast Iron tier between Bronze and Steel
        com.more_recipes.even_more_recipes.foundry.Foundry.init();
        com.more_recipes.even_more_recipes.foundry.Foundry.register(modEventBus);
        // Frontier update: the pre-Bronze tiers (Andesite, Copper, Galvanized Iron, Brass)
        com.more_recipes.even_more_recipes.frontier.Frontier.init();
        com.more_recipes.even_more_recipes.frontier.Frontier.register(modEventBus);
        // Homestead & Frontier Expansion: early-game rustic kinetics, prospecting, kitchen, traversal, decor
        com.more_recipes.even_more_recipes.homestead.Homestead.init();
        com.more_recipes.even_more_recipes.homestead.Homestead.register(modEventBus);
        // Supercompressed tier: upgrades of the Compressed machines (kinetic pilot: Millstone, Spout, Drain, Crushing Wheel)
        com.more_recipes.even_more_recipes.supercompressed.Supercompressed.init();
        // Drivetrain & Gearing update: new shafts and cogwheels across all tiers
        com.more_recipes.even_more_recipes.drivetrain.Drivetrain.init();
        com.more_recipes.even_more_recipes.drivetrain.Drivetrain.register(modEventBus);
        // Infrastructure update: working Bronze / Cast Iron / Steel infrastructure blocks and decor
        com.more_recipes.even_more_recipes.infrastructure.Infrastructure.init();
        com.more_recipes.even_more_recipes.infrastructure.Infrastructure.register(modEventBus);
        // Millworks update: industrial Cast Iron / Bronze / Steel blocks
        com.more_recipes.even_more_recipes.millworks.Millworks.init();
        com.more_recipes.even_more_recipes.millworks.Millworks.register(modEventBus);
        // Transportation and Storage update: tiered chutes, funnels, tunnels, belts, vaults, depots
        com.more_recipes.even_more_recipes.transport.Transport.init();
        com.more_recipes.even_more_recipes.transport.Transport.register(modEventBus);
        com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion.register(modEventBus);
        Hardware.init();
        Hardware.register(modEventBus);
        TaczArsenal.init();
        Armory.init();
        // Industry IV: Carbon Steel chain and machines (after Workshop.register: recipe types)
        com.more_recipes.even_more_recipes.industry4.Industry4.init();
        // Fortified Steel: Molten Fortified Steel and the decor (the part set comes from UtilityMetal)
        // Grand Multiblocks: 18 distinct 3D multiblocks + shared upgradeable hatches (leaves industry3/frame/ untouched)
        com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks.init(modEventBus);
        // Fortified Steel: Molten Fortified Steel (the part set comes from UtilityMetal)
        com.more_recipes.even_more_recipes.fortified.Fortified.init();
        // Steel Variants: casing sets, the Alloy Annealer and its signature parts (the alloys themselves come from UtilityMetal)
        com.more_recipes.even_more_recipes.steelvariants.SteelVariants.init();
        // Cryosteel: the Cryo Core line, Blend, Cryo Mechanism, Molten Cryosteel (the part set comes from UtilityMetal)
        com.more_recipes.even_more_recipes.cryosteel.Cryosteel.init();
        // Deep Freeze: the Chilled / Frozen / Ice Mechanisms (the cold gate)
        com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.init();
        com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.register(modEventBus);
        com.more_recipes.even_more_recipes.tacz.frontline.Frontline.init();
        com.more_recipes.even_more_recipes.tacz.rockets.Rockets.init();
        TaczArsenal.register(modEventBus);
        com.more_recipes.even_more_recipes.tacz.rockets.Rockets.register(modEventBus);
        com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.init();
        com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.register(modEventBus);
        // Redstone Synthesis update: items, fluids and recipe types (on the Workshop's registers)
        com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis.init();
        // Fluid Expansion (F0a): fluids, buckets, placeable blocks
        com.more_recipes.even_more_recipes.fluids.FluidExpansion.init();
        com.more_recipes.even_more_recipes.fluids.FluidExpansion.register(modEventBus);
        com.more_recipes.even_more_recipes.ironworks.IronWorks.init();
        com.more_recipes.even_more_recipes.ironworks.IronWorks.register(modEventBus);
        // Iron Works B (I6-I9, I12-I14)
        com.more_recipes.even_more_recipes.ironworks.IronWorksB.init();
        com.more_recipes.even_more_recipes.ironworks.IronWorksB.register(modEventBus);
        com.more_recipes.even_more_recipes.ironworks.IronWorksC.init();
        com.more_recipes.even_more_recipes.ironworks.IronWorksC.register(modEventBus);
        com.more_recipes.even_more_recipes.steelworks.SteelWorks.init();
        com.more_recipes.even_more_recipes.steelworks.SteelWorks.register(modEventBus);
        // Industry II
        com.more_recipes.even_more_recipes.industry2.Industry2A.init();
        com.more_recipes.even_more_recipes.industry2.Industry2A.register(modEventBus);
        com.more_recipes.even_more_recipes.industry2.Industry2B.init();
        com.more_recipes.even_more_recipes.industry2.Industry2B.register(modEventBus);
        com.more_recipes.even_more_recipes.industry2.Industry2C.init();
        com.more_recipes.even_more_recipes.industry2.Industry2C.register(modEventBus);
        com.more_recipes.even_more_recipes.redstone.decor.RedstoneDecor.init();
        com.more_recipes.even_more_recipes.redstone.hardware.RedAlloy.init();
        com.more_recipes.even_more_recipes.redstone.gadget.RedstoneGadgets.init();
        com.more_recipes.even_more_recipes.redstone.bath.StabilizingBaths.init();
        com.more_recipes.even_more_recipes.redstone.bath.BathTiers.init();
        // R2 Mercury Still
        com.more_recipes.even_more_recipes.redstone.still.MercuryStills.init();
        com.more_recipes.even_more_recipes.redstone.still.StillTiers.init();
        // R3 Amalgamator
        com.more_recipes.even_more_recipes.redstone.amalgamator.Amalgamators.init();
        com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.init();
        com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetorts.init();
        com.more_recipes.even_more_recipes.redstone.retort.RetortTiers.init();
        com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfusers.init();
        com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers.init();
        Lubrication.init();
        com.more_recipes.even_more_recipes.maintenance.Maintenance.init();
        com.more_recipes.even_more_recipes.extension.Extensions.init();
        com.more_recipes.even_more_recipes.revolution.Revolution.init();
        com.more_recipes.even_more_recipes.nature.Nature.init();
        com.more_recipes.even_more_recipes.culinary.Culinary.init();
        com.more_recipes.even_more_recipes.traps.Traps.init();
        com.more_recipes.even_more_recipes.logext.LogExt.init();
        Lubrication.register(modEventBus);
        com.more_recipes.even_more_recipes.maintenance.Maintenance.register(modEventBus);
        com.more_recipes.even_more_recipes.extension.Extensions.register(modEventBus);
        com.more_recipes.even_more_recipes.revolution.Revolution.register(modEventBus);
        com.more_recipes.even_more_recipes.nature.Nature.register(modEventBus);
        com.more_recipes.even_more_recipes.culinary.Culinary.register(modEventBus);
        com.more_recipes.even_more_recipes.dread.Dread.register(modEventBus);
        com.more_recipes.even_more_recipes.ruins.Ruins.register(modEventBus); // War Ruins
        com.more_recipes.even_more_recipes.arsenal.Arsenal.register(modEventBus); // War Ruins III
        com.more_recipes.even_more_recipes.mobkit.MobKit.register(modEventBus); // the enemy table
        com.more_recipes.even_more_recipes.ownedkit.OwnedKit.register(modEventBus); // tools/tables/owned_table.py
        com.more_recipes.even_more_recipes.weaponkit.WeaponKit.register(modEventBus); // the weapon table
        com.more_recipes.even_more_recipes.triggerkit.TriggerKit.init(); // tools/tables/gen_triggers.py
        com.more_recipes.even_more_recipes.eventkit.EventKit.init(); // tools/tables/events_table.py
        com.more_recipes.even_more_recipes.court.CourtRaids.register(); // the Court in village raids
        com.more_recipes.even_more_recipes.court.BoundVex.register();
        com.more_recipes.even_more_recipes.siege.Sieges.register(modEventBus); // tools/tables/sieges_table.py
        com.more_recipes.even_more_recipes.acts.ItemHooks.register(); // "hooks" of the item tables
        com.more_recipes.even_more_recipes.logext.LogExt.register(modEventBus);
        // Quartz update: ten quartz types, budding blocks, crystal_growing recipe type (loading the class registers them)
        com.more_recipes.even_more_recipes.quartz.Quartz.init();
        com.more_recipes.even_more_recipes.quartz.decor.QuartzDecor.init();
        com.more_recipes.even_more_recipes.decor.GeneratedDecor.init(); // tools/decor/gen_decor.py
        com.more_recipes.even_more_recipes.industry5.Industry5.init();
        com.more_recipes.even_more_recipes.culinary.FoodTable.init(); // tools/culinary/gen_foods.py
        com.more_recipes.even_more_recipes.parts.GeneratedItems.init(); // tools/tables/gen_items.py
        com.more_recipes.even_more_recipes.util.tower.GeneratedTowers.init(); // tools/tables/gen_towers.py
        com.more_recipes.even_more_recipes.workshop.machine.kit.GeneratedMachines.init(); // tools/tables/gen_machines.py
        com.more_recipes.even_more_recipes.nature.farm.GeneratedFarm.init(); // tools/tables/gen_farm.py
        com.more_recipes.even_more_recipes.util.GeneratedMetalSets.init(); // tools/tables/gen_metals.py
        com.more_recipes.even_more_recipes.fluids.GeneratedFluids.init(); // tools/tables/gen_fluids.py
        com.more_recipes.even_more_recipes.tiered_fluids.GeneratedFluidSets.init(); // tools/tables/gen_fluid_sets.py
        com.more_recipes.even_more_recipes.utility_alloys.materials.GeneratedOres.init(); // tools/tables/gen_metals.py
        com.more_recipes.even_more_recipes.workshop.generator.GeneratorKit.init();
        com.more_recipes.even_more_recipes.workshop.generator.GeneratedGenerators.init(); // tools/tables/gen_generators.py
        com.more_recipes.even_more_recipes.workshop.sensor.GeneratedSensors.init(); // tools/tables/gen_sensors.py
        com.more_recipes.even_more_recipes.gear.GearKit.init(modEventBus); // tools/tables/gen_gear.py
        com.more_recipes.even_more_recipes.gear.ArmorSetKit.init(modEventBus); // tools/tables/gen_armor_sets.py
        com.more_recipes.even_more_recipes.hardware.upgrade.GeneratedUpgrades.init(); // tools/tables/gen_upgrades.py
        com.more_recipes.even_more_recipes.fitting.Fittings.register(); // tools/tables/gen_fittings.py
        com.more_recipes.even_more_recipes.culinary.crops.GeneratedCrops.init(); // tools/tables/gen_crops.py
        com.more_recipes.even_more_recipes.util.GeneratedTreasure.init(); // tools/tables/gen_treasure.py
        com.more_recipes.even_more_recipes.util.TradeKit.init(); // what the crop and treasure tables trade
        com.more_recipes.even_more_recipes.pipekit.PipeDeviceKit.init(); // tools/tables/gen_pipe_devices.py
        com.more_recipes.even_more_recipes.linkkit.LinkKit.init(); // tools/tables/gen_links.py
        com.more_recipes.even_more_recipes.trolley.kit.TrolleyKit.init(); // tools/tables/gen_trolleys.py
        com.more_recipes.even_more_recipes.attachkit.AttachmentKit.init(); // tools/tables/gen_attachments.py
        com.more_recipes.even_more_recipes.netkit.NetKit.init(); // tools/tables/gen_networks.py
        com.more_recipes.even_more_recipes.drivekit.DriveKit.init(); // tools/tables/gen_drives.py
        com.more_recipes.even_more_recipes.measuring.kit.InstrumentKit.init(); // tools/tables/gen_instruments.py
        com.more_recipes.even_more_recipes.fluids.power.FuelPower.init(); // Oil Expansion chat 9
        com.more_recipes.even_more_recipes.fluids.scale.RefineryControl.init(); // Oil Expansion chat 10
        com.more_recipes.even_more_recipes.areakit.AreaKit.init(); // tools/tables/gen_area_devices.py
        com.more_recipes.even_more_recipes.benchkit.BenchKit.init(); // tools/tables/gen_benches.py
        com.more_recipes.even_more_recipes.devicekit.DeviceKit.init(); // tools/tables/gen_devices.py
        com.more_recipes.even_more_recipes.storagekit.StorageKit.init(); // tools/tables/gen_storage.py
        com.more_recipes.even_more_recipes.tacz.ammobox.AmmoBoxes.init(modEventBus); // tools/tables/gen_ammo_boxes.py
        com.more_recipes.even_more_recipes.containerkit.ContainerKit.init(); // tools/tables/gen_containers.py
        com.more_recipes.even_more_recipes.quartz.frost.FrostMachines.init(); // Q6 Frost
        com.more_recipes.even_more_recipes.quartz.prismatic.Prismatic.init();
        com.more_recipes.even_more_recipes.quartz.smoky.SmokyQuartz.init();
        com.more_recipes.even_more_recipes.quartz.storm.QuartzStorm.init();
        com.more_recipes.even_more_recipes.quartz.citrine.Citrine.init();
        com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarTower.init(); // Q7b Solar Tower
        com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarTower.register(modEventBus);
        // Quartz Q4 (Rose): Quartz Oscillator and Sequencer
        com.more_recipes.even_more_recipes.quartz.rose.RoseQuartzBlocks.init();
        com.more_recipes.even_more_recipes.quartz.rose.RoseQuartzBlocks.register(modEventBus);
        com.more_recipes.even_more_recipes.quartz.verdant.Verdant.init();
        com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers.init();
        // Q12 Onyx: Sound Dampener, Onyx Ward, Null Field Generator
        com.more_recipes.even_more_recipes.quartz.onyx.Onyx.init();
        com.more_recipes.even_more_recipes.quartz.extras.QuartzExtras.init();
        com.more_recipes.even_more_recipes.quartz.extras.QuartzExtras.register(modEventBus);
        // Gemworks (lab gems): lab diamond line, HPHT Press, CVD Reactor
        com.more_recipes.even_more_recipes.gemworks.Gemworks.init();
        com.more_recipes.even_more_recipes.gemworks.Gemworks.register(modEventBus);
        com.more_recipes.even_more_recipes.quartz.ember.Ember.init(); // Q11 Ember
        com.more_recipes.even_more_recipes.quartz.ember.Ember.register(modEventBus);
        com.more_recipes.even_more_recipes.quartz.ender.Ender.init(); // Q9 Ender
        com.more_recipes.even_more_recipes.quartz.ender.Ender.register(modEventBus);
        // Parallel machines (Parallel Mechanism tier): loading the class adds their blocks, items and block entities
        ParallelMachines.init();
        // Logistics Node: its menu, packets and (by loading the class) its item
        LogisticsNodes.register(modEventBus);
        // Network tier (Network Mechanism): loading the class adds its blocks, items and block entities
        NetworkTier.register(modEventBus);
        // Logistics II: Priority / Reserve Link, Stock Sensor, Sorting Manifold; loading the class registers them
        com.more_recipes.even_more_recipes.logistics2.Logistics2.register(modEventBus);
        com.more_recipes.even_more_recipes.supply.SupplyChain.register(modEventBus);
        // Overhead Trolleys (trolley rails on the Pneumatic Tube engine): loading the class registers the blocks, items and block entities
        com.more_recipes.even_more_recipes.trolley.Trolleys.init(modEventBus);
        com.more_recipes.even_more_recipes.travel.Travel.init(modEventBus);
        // Fluid and Industry chat 1: Bronze plumbing
        com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing.init();
        com.more_recipes.even_more_recipes.fluidindustry.foundry.BronzeFoundry.init();
        com.more_recipes.even_more_recipes.fluidindustry.heat.HeatLoops.init();
        com.more_recipes.even_more_recipes.smart_pump.SmartPumps.register(modEventBus); // Smart Mechanical Pump
        com.more_recipes.even_more_recipes.network.dispatch.Dispatch.register(modEventBus); // Q14 Dispatch Core
        com.more_recipes.even_more_recipes.indlog.IndLog.register(modEventBus); // Industrial Logistics
        com.more_recipes.even_more_recipes.postal.Postal.register(modEventBus); // Vanilla+ Logistics (Postal)
        com.more_recipes.even_more_recipes.awayfactory.AwayFactory.init(); // Away Factory
        com.more_recipes.even_more_recipes.water.Water5.init(); // Fluid Expansion V chat 1
        com.more_recipes.even_more_recipes.water.WaterPower5.init(); // Fluid Expansion V chat 3
        com.more_recipes.even_more_recipes.water.WaterPressure5.init(); // Fluid Expansion V chat 4
        com.more_recipes.even_more_recipes.water.Living5.init(); // Fluid Expansion V chat 5
        // Kinetic tier (Kinetic Mechanism, Gear Oil, Steel Casing): loading the class adds its blocks, items, fluid and block entities
        KineticTier.register(modEventBus);
        com.more_recipes.even_more_recipes.measuring.Measuring.register(modEventBus);
        // Extension / Pressurized Nozzle: loading the class adds the blocks; its particle and Display Source registers
        Nozzles.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (CreateEvenMoreRecipes) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
        // Deployers holding TaCZ ammo load it into guns and Ammo Boxes on belts and Depots.
        NeoForge.EVENT_BUS.addListener(AmmoLoading::onDeployerRecipeSearch);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
            com.more_recipes.even_more_recipes.tacz.specialammo.RoundEffects::onHurt);
        NeoForge.EVENT_BUS.addListener(com.more_recipes.even_more_recipes.tacz.gadgets.Gadgets::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.more_recipes.even_more_recipes.tacz.gadgets.Gadgets::onFire);
        modEventBus.addListener(com.more_recipes.even_more_recipes.tacz.specialammo.SwitchAmmo::register);
        NeoForge.EVENT_BUS.addListener(RoutedDeploying::onDeployerRecipeSearch);
        NeoForge.EVENT_BUS.addListener(com.more_recipes.even_more_recipes.command.LocateStructureCommand::register);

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

        // Hook our blocks into the Create systems Create's own blocks join through Registrate (which we don't use).
        event.enqueueWork(() -> {
            BlockKit.commonSetup();
            com.more_recipes.even_more_recipes.fluids.power.FuelPower.commonSetup();
            com.more_recipes.even_more_recipes.netkit.NetKit.commonSetup();
            com.more_recipes.even_more_recipes.nature.farm.FarmKit.commonSetup();
            com.more_recipes.even_more_recipes.util.MetalBlocks.commonSetup();
            com.more_recipes.even_more_recipes.workshop.generator.GeneratorKit.commonSetup();
            com.more_recipes.even_more_recipes.util.DisplayKit.commonSetup();
            ParallelMachines.commonSetup();
            // Tiered fluid blocks: contraption storage, Display Links, stress values, encasing.
            for (FluidSet set : FluidSet.all())
                set.commonSetup();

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
            // Advanced logistics: the Advanced Mechanical Arm's stress.
            AdvancedLogistics.commonSetup();
            Thermal.commonSetup();
            Workshop.commonSetup();
            com.more_recipes.even_more_recipes.postal.PostalShops.commonSetup();
            Industry.commonSetup();
            com.more_recipes.even_more_recipes.industry3.frame.Frames.commonSetup();
            Fabrication.commonSetup();
            Armory.commonSetup();
            com.more_recipes.even_more_recipes.industry4.Industry4.commonSetup();
            com.more_recipes.even_more_recipes.cryosteel.Cryosteel.commonSetup();
            com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks.commonSetup();
            com.more_recipes.even_more_recipes.foundry.Foundry.commonSetup();
            com.more_recipes.even_more_recipes.frontier.Frontier.commonSetup();
            com.more_recipes.even_more_recipes.homestead.Homestead.commonSetup();
            com.more_recipes.even_more_recipes.drivetrain.Drivetrain.commonSetup();
            com.more_recipes.even_more_recipes.infrastructure.Infrastructure.commonSetup();
            com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis.commonSetup();
            com.more_recipes.even_more_recipes.fluids.FluidExpansion.commonSetup();
            com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.commonSetup();
            com.more_recipes.even_more_recipes.water.WaterPower5.commonSetup();
            com.more_recipes.even_more_recipes.ironworks.IronWorks.commonSetup();
            com.more_recipes.even_more_recipes.ironworks.IronWorksB.commonSetup();
            com.more_recipes.even_more_recipes.ironworks.IronWorksC.commonSetup();
            com.more_recipes.even_more_recipes.steelworks.SteelWorks.commonSetup();
            com.more_recipes.even_more_recipes.industry2.Industry2A.commonSetup();
            com.more_recipes.even_more_recipes.industry2.Industry2B.commonSetup();
            com.more_recipes.even_more_recipes.industry2.Industry2C.commonSetup();
            com.more_recipes.even_more_recipes.titanium.Titanium.commonSetup();
            com.more_recipes.even_more_recipes.fortified.Fortified.commonSetup();
            com.more_recipes.even_more_recipes.steelvariants.SteelVariants.commonSetup();
            com.more_recipes.even_more_recipes.redstone.amalgamator.Amalgamators.commonSetup();
            com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.commonSetup();
            com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfusers.commonSetup();
            com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers.commonSetup();
            com.more_recipes.even_more_recipes.millworks.Millworks.commonSetup();
            com.more_recipes.even_more_recipes.culinary.Culinary.commonSetup();
            com.more_recipes.even_more_recipes.logext.LogExt.commonSetup();
            com.more_recipes.even_more_recipes.transport.Transport.commonSetup();
            com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion.commonSetup();
            Hardware.commonSetup();
            com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.commonSetup();
            Lubrication.commonSetup();
            com.more_recipes.even_more_recipes.maintenance.Maintenance.commonSetup();
            com.more_recipes.even_more_recipes.extension.Extensions.commonSetup();
            com.more_recipes.even_more_recipes.revolution.Revolution.commonSetup();
            com.more_recipes.even_more_recipes.nature.Nature.commonSetup();
            com.more_recipes.even_more_recipes.quartz.frost.FrostMachines.commonSetup(); // Q6 Frost
            com.more_recipes.even_more_recipes.quartz.smoky.SmokyQuartz.commonSetup();
            com.more_recipes.even_more_recipes.quartz.citrine.Citrine.commonSetup();
            com.more_recipes.even_more_recipes.quartz.verdant.Verdant.commonSetup();
            com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers.commonSetup();
            com.more_recipes.even_more_recipes.gemworks.Gemworks.commonSetup(); // Gemworks
            com.more_recipes.even_more_recipes.quartz.ender.Ender.commonSetup(); // Q9 Ender
            NetworkTier.commonSetup();
            com.more_recipes.even_more_recipes.logistics2.Logistics2.commonSetup();
            com.more_recipes.even_more_recipes.supply.SupplyChain.commonSetup();
            com.more_recipes.even_more_recipes.trolley.Trolleys.commonSetup();
            com.more_recipes.even_more_recipes.travel.Travel.commonSetup();
            com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing.commonSetup();
            com.more_recipes.even_more_recipes.fluidindustry.foundry.BronzeFoundry.commonSetup();
            com.more_recipes.even_more_recipes.fluidindustry.heat.HeatLoops.commonSetup();
            com.more_recipes.even_more_recipes.smart_pump.SmartPumps.commonSetup(); // Smart Mechanical Pump
            com.more_recipes.even_more_recipes.network.dispatch.Dispatch.commonSetup(); // Q14 Dispatch Core
            com.more_recipes.even_more_recipes.indlog.IndLog.commonSetup(); // Industrial Logistics
            KineticTier.commonSetup();
            com.more_recipes.even_more_recipes.measuring.Measuring.commonSetup();
            com.more_recipes.even_more_recipes.quartz.storm.QuartzStorm.commonSetup();
            Nozzles.commonSetup();
            // Centrifuge and Compressed Centrifuge stress.
            Centrifuges.commonSetup();
            // Flotation Cells: Display Source (no stress, they run on air).
            FlotationCells.commonSetup();
            // Autoclave and Compressed Autoclave stress and Display Source.
            Autoclaves.commonSetup();
            // Mechanical Gunsmith stress: 8 SU per RPM, like Create's press.
            BlockStressValues.IMPACTS.register(MECHANICAL_GUNSMITH.get(), () -> MechanicalGunsmithBlockEntity.STRESS_IMPACT);
            BlockStressValues.IMPACTS.register(COMPRESSED_MECHANICAL_GUNSMITH.get(), () -> CompressedMechanicalGunsmithBlockEntity.STRESS_IMPACT);
            // Q12 Onyx: Null Field Generator stress.
            com.more_recipes.even_more_recipes.quartz.onyx.Onyx.commonSetup();
            com.more_recipes.even_more_recipes.traps.Traps.commonSetup();
            // Last of the machines: the Supercompressed tier mirrors the stress and Display Sources of its Compressed twins
            com.more_recipes.even_more_recipes.supercompressed.Supercompressed.commonSetup();

            // Create's item tooltips, which Create adds to its own items through Registrate: the "Hold [Shift]"
            // description (from <description id>.tooltip.summary / .conditionN / .behaviourN lang keys; items
            // without them show nothing) and "Kinetic Stress Capacity / Impact", from the values registered above.
            for (DeferredHolder<Item, ? extends Item> entry : ITEMS.getEntries()) {
                Item item = entry.get();
                TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                    .andThen(TooltipModifier.mapNull(KineticStats.create(item))));
            }
        });
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockKit.registerCapabilities(event);
        com.more_recipes.even_more_recipes.nature.farm.FarmKit.registerCapabilities(event);
        com.more_recipes.even_more_recipes.gear.GearKit.registerCapabilities(event);
        for (FluidSet set : FluidSet.all())
            set.registerCapabilities(event);
        com.more_recipes.even_more_recipes.trolley.Trolleys.registerCapabilities(event);
        CompressedSpoutBlockEntity.registerCapabilities(event, COMPRESSED_SPOUT_BE.get());
        CompressedItemDrainBlockEntity.registerCapabilities(event, COMPRESSED_ITEM_DRAIN_BE.get());
        CompressedMillstoneBlockEntity.registerCapabilities(event, COMPRESSED_MILLSTONE_BE.get());
        CompressedDeployerBlockEntity.registerCapabilities(event, COMPRESSED_DEPLOYER_BE.get());
        CompressedCrushingWheelControllerBlockEntity.registerCapabilities(event, COMPRESSED_CRUSHING_WHEEL_CONTROLLER_BE.get());
        CompressedFrogportBlockEntity.registerCapabilities(event, COMPRESSED_FROGPORT_BE.get());
        CompressedPackagerBlockEntity.registerCapabilities(event, COMPRESSED_PACKAGER_BE.get());
        MechanicalGunsmithBlockEntity.registerCapabilities(event, MECHANICAL_GUNSMITH_BE.get());
        MechanicalGunsmithBlockEntity.registerCapabilities(event, COMPRESSED_MECHANICAL_GUNSMITH_BE.get());
        // TaCZ's Ammo Storage: let hoppers, funnels and Packagers reach its ammo.
        TaczCompat.registerCapabilities(event);
        Canisters.registerCapabilities(event);
        ParallelMachines.registerCapabilities(event);
        NetworkTier.registerCapabilities(event);
        com.more_recipes.even_more_recipes.logistics2.Logistics2.registerCapabilities(event);
        com.more_recipes.even_more_recipes.indlog.IndLog.registerCapabilities(event); // Industrial Logistics
        com.more_recipes.even_more_recipes.postal.Postal.registerCapabilities(event); // Postal
        com.more_recipes.even_more_recipes.supply.SupplyChain.registerCapabilities(event);
        KineticTier.registerCapabilities(event);
        Centrifuges.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfusers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers.registerCapabilities(event);
        FlotationCells.registerCapabilities(event);
        Autoclaves.registerCapabilities(event);
        Thermal.registerCapabilities(event);
        // Workshop machines, and liquid fuel into Create's Blaze Burner
        Workshop.registerCapabilities(event);
        Industry.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry3.frame.Frames.registerCapabilities(event);
        Fabrication.registerCapabilities(event);
        Armory.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry4.Industry4.registerCapabilities(event);
        com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.still.MercuryStills.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.still.StillTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.foundry.Foundry.registerCapabilities(event);
        com.more_recipes.even_more_recipes.frontier.Frontier.registerCapabilities(event);
        com.more_recipes.even_more_recipes.steelvariants.SteelVariants.registerCapabilities(event);
        com.more_recipes.even_more_recipes.homestead.Homestead.registerCapabilities(event);
        com.more_recipes.even_more_recipes.supercompressed.Supercompressed.registerCapabilities(event);
        com.more_recipes.even_more_recipes.drivetrain.Drivetrain.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.bath.StabilizingBaths.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.bath.BathTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.infrastructure.Infrastructure.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.amalgamator.Amalgamators.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.registerCapabilities(event);
        Hardware.registerCapabilities(event);
        com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.registerCapabilities(event);
        Lubrication.registerCapabilities(event);
        com.more_recipes.even_more_recipes.maintenance.Maintenance.registerCapabilities(event);
        com.more_recipes.even_more_recipes.revolution.Revolution.registerCapabilities(event);
        com.more_recipes.even_more_recipes.nature.Nature.registerCapabilities(event);
        com.more_recipes.even_more_recipes.culinary.Culinary.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetorts.registerCapabilities(event);
        com.more_recipes.even_more_recipes.redstone.retort.RetortTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.millworks.Millworks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluidindustry.foundry.BronzeFoundry.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluidindustry.heat.HeatLoops.registerCapabilities(event);
        com.more_recipes.even_more_recipes.transport.Transport.registerCapabilities(event);
        com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion.registerCapabilities(event);
        com.more_recipes.even_more_recipes.quartz.frost.FrostMachines.registerCapabilities(event); // Q6 Frost
        com.more_recipes.even_more_recipes.quartz.verdant.Verdant.registerCapabilities(event);
        com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.gemworks.Gemworks.registerCapabilities(event); // Gemworks
        com.more_recipes.even_more_recipes.quartz.ender.Ender.registerCapabilities(event); // Q9 Ender
        com.more_recipes.even_more_recipes.fluids.FluidExpansion.registerCapabilities(event);
        com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.registerCapabilities(event);
        com.more_recipes.even_more_recipes.water.WaterPower5.registerCapabilities(event);
        com.more_recipes.even_more_recipes.ironworks.IronWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.ironworks.IronWorksB.registerCapabilities(event);
        com.more_recipes.even_more_recipes.ironworks.IronWorksC.registerCapabilities(event);
        com.more_recipes.even_more_recipes.steelworks.SteelWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.Industry2A.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.Industry2B.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.Industry2C.registerCapabilities(event);
        com.more_recipes.even_more_recipes.traps.Traps.registerCapabilities(event);
    }

    // Add the example block item to the building blocks tab
    
    /** Item ids that were added to the Create tab twice by {@link #addCreative}; SmokeGameTests fails on any. */
    public static final List<String> TAB_DUPLICATES = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * Adds a stack to the tab, skipping a duplicate. NeoForge throws on a duplicate, which aborts the whole tab
     * (everything after it is missing and JEI drops the entire tab, so most items vanish from JEI): a listing
     * mistake must cost one entry at most. The duplicate is logged and recorded for the smoke test.
     */
    private static void acceptOnce(BuildCreativeModeTabContentsEvent event, Object entry) {
        ItemStack stack = entry instanceof ItemStack s ? s : new ItemStack((net.minecraft.world.level.ItemLike) entry);
        try {
            event.accept(stack);
        } catch (IllegalArgumentException e) {
            String id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()));
            TAB_DUPLICATES.add(id);
            LOGGER.error("Creative tab: {} is listed twice (skipped the second): {}", id, e.getMessage());
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(COLORFUL_BLOCK_ITEM);
            event.accept(TRANSPARENT_FLOOR_ITEM);
        }
        if (event.getTabKey() == AllCreativeModeTabs.BASE_CREATIVE_TAB.getKey()) {
            Consumer<Object> out = entry -> acceptOnce(event, entry);
            out.accept(FAN_EXTENSION_ITEM);
            Nozzles.tabItems().forEach(out);
            out.accept(COPPER_SHEET_BLOCK_ITEM);
            out.accept(IRON_SHEET_BLOCK_ITEM);
            out.accept(GOLD_SHEET_BLOCK_ITEM);
            out.accept(BRONZE_INGOT);
            out.accept(BRONZE_SHEET);
            out.accept(BRONZE_SHEET_BLOCK_ITEM);
            out.accept(Thermal.FORGED_BRONZE_SHEET);
            out.accept(Thermal.FORGED_BRONZE_SHEET_BLOCK_ITEM);
            out.accept(STEEL_INGOT);
            out.accept(STEEL_SHEET);
            out.accept(STEEL_SHEET_BLOCK_ITEM);
            out.accept(BRASS_SHEET_BLOCK_ITEM);
            com.more_recipes.even_more_recipes.tacz.ammobox.AmmoBoxes.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.titanium.Titanium.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.fortified.Fortified.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.steelvariants.SteelVariants.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.industry4.Industry4.tabItems().forEach(out);
            List<ItemStack> industry5 = new java.util.ArrayList<>();
            com.more_recipes.even_more_recipes.industry5.Industry5.tabItems(industry5);
            industry5.forEach(out);
            com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks.tabItems().forEach(out);
            Blazesteel.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.cryosteel.Cryosteel.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.water.WaterPower5.tabItems().forEach(out);
            out.accept(new ItemStack(com.more_recipes.even_more_recipes.water.Living5.ITEM_FLUME_ITEM.get()));
            Canisters.all().forEach(out);
            OreProcessing.tabItems().forEach(out);
            Refinery.tabItems().forEach(out);
            out.accept(ULTRA_GLUE);
            for (FluidSet set : List.of(IRON_FLUIDS, GALVANIZED_FLUIDS, BRONZE_FLUIDS, CAST_IRON_FLUIDS, STEEL_FLUIDS, TITANIUM_FLUIDS, CARBON_STEEL_FLUIDS, BLAZESTEEL_FLUIDS, CRYOSTEEL_FLUIDS,
                    COMPRESSED_FLUIDS, COMPRESSED_IRON_FLUIDS, COMPRESSED_GALVANIZED_FLUIDS, COMPRESSED_BRONZE_FLUIDS, COMPRESSED_CAST_IRON_FLUIDS,
                    COMPRESSED_STEEL_FLUIDS, COMPRESSED_TITANIUM_FLUIDS, COMPRESSED_CARBON_STEEL_FLUIDS, COMPRESSED_BLAZESTEEL_FLUIDS,
                    COMPRESSED_CRYOSTEEL_FLUIDS))
                set.items().forEach(out);
            out.accept(COMPRESSED_SPOUT_ITEM);
            out.accept(COMPRESSED_ITEM_DRAIN_ITEM);
            out.accept(COMPRESSED_MILLSTONE_ITEM);
            out.accept(COMPRESSED_PRESS_ITEM);
            out.accept(COMPRESSED_MIXER_ITEM);
            out.accept(COMPRESSED_DEPLOYER_ITEM);
            out.accept(COMPRESSED_CRUSHING_WHEEL_ITEM);
            com.more_recipes.even_more_recipes.supercompressed.Supercompressed.tabItems().forEach(out);
            out.accept(COMPRESSED_WATER_WHEEL_ITEM);
            out.accept(COMPRESSED_WINDMILL_BEARING_ITEM);
            out.accept(EXTREME_BLAZE_BURNER_ITEM);
            out.accept(COMPRESSED_PACKAGER_ITEM);
            out.accept(PACKAGER_DRIVE_ITEM);
            out.accept(ADVANCED_FACTORY_GAUGE);
            out.accept(LOGISTICS_MECHANISM);
            out.accept(Thermal.THERMAL_MECHANISM);
            out.accept(Thermal.LAVA_HEATER_ITEM);
            out.accept(Thermal.BURNER_CONTROLLER_ITEM);
            out.accept(Thermal.THERMAL_FAN_EXTENSION_ITEM);
            out.accept(Thermal.BOILER_MONITOR_ITEM);
            Workshop.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.culinary.Culinary.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.logext.LogExt.tabItems().forEach(out);
            Industry.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.industry3.frame.Frames.tabItems().forEach(out);
            Fabrication.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.foundry.Foundry.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.frontier.Frontier.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.homestead.Homestead.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.drivetrain.Drivetrain.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.infrastructure.Infrastructure.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.fluids.FluidExpansion.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.ironworks.IronWorks.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.ironworks.IronWorksB.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.ironworks.IronWorksC.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.steelworks.SteelWorks.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.industry2.Industry2A.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.industry2.Industry2B.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.industry2.Industry2C.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.decor.RedstoneDecor.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.hardware.RedAlloy.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.gadget.RedstoneGadgets.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.bath.StabilizingBaths.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.bath.BathTiers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.still.MercuryStills.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.still.StillTiers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.amalgamator.Amalgamators.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetorts.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.retort.RetortTiers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfusers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.millworks.Millworks.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.transport.Transport.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion.tabItems().forEach(out);
            Hardware.tabItems().forEach(out);
            TaczArsenal.tabItems().forEach(out);
            Armory.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.tacz.frontline.Frontline.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.tacz.rockets.Rockets.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.tabItems().forEach(out);
            Lubrication.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.maintenance.Maintenance.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.extension.Extensions.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.revolution.Revolution.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.nature.Nature.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.Quartz.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.ember.Ember.tabItems().forEach(out); // Q11 Ember
            com.more_recipes.even_more_recipes.quartz.ender.Ender.tabItems().forEach(out); // Q9 Ender
            com.more_recipes.even_more_recipes.quartz.prismatic.Prismatic.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.extras.QuartzExtras.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.decor.QuartzDecor.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.decor.GeneratedDecor.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.culinary.FoodTable.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.parts.GeneratedItems.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.dread.Dread.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.ruins.Ruins.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.arsenal.Arsenal.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.mobkit.MobKit.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.ownedkit.OwnedKit.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.siege.Sieges.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.weaponkit.WeaponKit.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.tiered_fluids.GeneratedFluidSets.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.utility_alloys.materials.GeneratedOres.ITEMS.forEach(out);
            com.more_recipes.even_more_recipes.workshop.sensor.GeneratedSensors.ITEMS.forEach(out);
            com.more_recipes.even_more_recipes.gear.GearKit.tabItems().forEach(out); // tools/tables/gear_table.py
            com.more_recipes.even_more_recipes.containerkit.ContainerKit.tabItems().forEach(out); // tools/tables/containers_table.py
            com.more_recipes.even_more_recipes.gear.ArmorSetKit.tabItems().forEach(out); // tools/tables/armor_sets_table.py
            com.more_recipes.even_more_recipes.util.GeneratedTreasure.ITEMS.forEach(item -> out.accept(item.toStack())); // tools/tables/treasure_table.py
            com.more_recipes.even_more_recipes.trolley.kit.TrolleyKit.trolleys().forEach(item -> out.accept(item.toStack()));
            com.more_recipes.even_more_recipes.netkit.NetKit.tabItems().forEach(out); // the conduits; the ports are BlockKit blocks
            com.more_recipes.even_more_recipes.linkkit.LinkKit.tabItems().forEach(out); // the lines; the ends are BlockKit blocks
            com.more_recipes.even_more_recipes.quartz.frost.FrostMachines.tabItems().forEach(out); // Q6 Frost
            com.more_recipes.even_more_recipes.quartz.smoky.SmokyQuartz.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.storm.QuartzStorm.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.citrine.Citrine.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarTower.tabItems().forEach(out); // Q7b Solar Tower
            com.more_recipes.even_more_recipes.quartz.rose.RoseQuartzBlocks.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.verdant.Verdant.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.gemworks.Gemworks.tabItems().forEach(out); // Gemworks
            com.more_recipes.even_more_recipes.quartz.onyx.Onyx.tabItems().forEach(out);
            out.accept(PARALLEL_MECHANISM);
            out.accept(PARALLEL_FACTORY_GAUGE);
            out.accept(COMPRESSED_PARALLEL_FACTORY_GAUGE);
            ParallelMachines.tabItems().forEach(out);
            out.accept(COMPRESSED_FROGPORT_ITEM);
            out.accept(LogisticsNodes.ITEM);
            out.accept(LogisticsNodes.FILTER);
            AdvancedLogistics.tabItems().forEach(out);
            NetworkTier.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.logistics2.Logistics2.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.supply.SupplyChain.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.trolley.Trolleys.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.travel.Travel.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.fluidindustry.foundry.BronzeFoundry.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.fluidindustry.heat.HeatLoops.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.smart_pump.SmartPumps.tabItems().forEach(out); // Smart Mechanical Pump
            com.more_recipes.even_more_recipes.network.dispatch.Dispatch.tabItems().forEach(out); // Q14 Dispatch Core
            com.more_recipes.even_more_recipes.indlog.IndLog.tabItems().forEach(out); // Industrial Logistics
            com.more_recipes.even_more_recipes.postal.Postal.tabItems().forEach(out); // Postal
            com.more_recipes.even_more_recipes.awayfactory.AwayFactory.tabItems().forEach(out); // Away Factory
            KineticTier.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.measuring.Measuring.tabItems().forEach(out);
            com.more_recipes.even_more_recipes.traps.Traps.tabItems().forEach(out);
            out.accept(MECHANICAL_GUNSMITH_ITEM);
            out.accept(COMPRESSED_MECHANICAL_GUNSMITH_ITEM);
            AMMO_PARTS.tabItems().forEach(out);
            out.accept(CANDIED_APPLE);
            out.accept(SUGARED_BERRIES);
            out.accept(SUGARED_GLOW_BERRIES);
            out.accept(CANDIED_MELON);
            out.accept(SWEET_COCOA);
            com.more_recipes.even_more_recipes.workshop.machine.kit.MachineKit.tabItems().forEach(out); // every MachineKit machine
            com.more_recipes.even_more_recipes.nature.farm.FarmKit.tabItems().forEach(out); // tools/tables/farm_table.py
            com.more_recipes.even_more_recipes.util.MetalBlocks.tabItems().forEach(out); // new metals with "blocks": True
            BlockKit.tabItems().forEach(out); // every BlockKit block
            out.accept(com.more_recipes.even_more_recipes.fluids.scale.RefineryControl.CONTROL_ROOM.stack());
        }
    }
    
    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
}
