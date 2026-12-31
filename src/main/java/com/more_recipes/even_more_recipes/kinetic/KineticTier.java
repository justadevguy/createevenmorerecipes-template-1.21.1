package com.more_recipes.even_more_recipes.kinetic;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionEngineBlock;
import com.more_recipes.even_more_recipes.kinetic.lubricator.LubricatorBlock;
import com.more_recipes.even_more_recipes.kinetic.lubricator.LubricatorBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.monitor.KineticMonitorBlock;
import com.more_recipes.even_more_recipes.kinetic.monitor.KineticMonitorBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.monitor.KineticMonitorDisplaySource;
import com.more_recipes.even_more_recipes.kinetic.storage.AccumulatorBlockItem;
import com.more_recipes.even_more_recipes.kinetic.storage.AccumulatorKind;
import com.more_recipes.even_more_recipes.kinetic.storage.FlywheelAccumulatorBlock;
import com.more_recipes.even_more_recipes.kinetic.storage.FlywheelAccumulatorBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.storage.StoredStress;
import com.more_recipes.even_more_recipes.kinetic.actors.SteelActors;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionEngineBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.goggles.KineticGoggles;
import com.more_recipes.even_more_recipes.kinetic.heat.KineticHeat;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.more_recipes.even_more_recipes.kinetic.wireless.KineticWireless;
import com.more_recipes.even_more_recipes.kinetic.transmission.KineticGovernorBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.KineticGovernorBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.transmission.OverloadBreakerBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.OverloadBreakerBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.transmission.RatioGearboxBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.RatioGearboxBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.treadwheel.TreadwheelBlock;
import com.more_recipes.even_more_recipes.kinetic.treadwheel.TreadwheelBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Kinetic tier: a steel-grey, power-grid-themed tier made with the Kinetic Mechanism (sequenced assembly on a
 * Parallel Mechanism), beside the Network tier. Later stages add generators, stress storage, transmission, tools and
 * pistons here; this holder owns the foundations: the Kinetic Mechanism, Gear Oil, the Steel Casing and the
 * steel-encased shaft and cogwheels. Loading this class adds its entries to the shared registers.
 */
public final class KineticTier {

    // Kinetic Mechanism (recipe/sequenced_assembly/kinetic_mechanism.json).
    public static final DeferredItem<Item> KINETIC_MECHANISM = ITEMS.registerSimpleItem("kinetic_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_KINETIC_MECHANISM = ITEMS.registerItem(
        "incomplete_kinetic_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    /** Gear Oil's tint over the shared slurry textures: an amber brown. Bucketless and blockless, like Molten Blaze. */
    public static final int GEAR_OIL_TINT = 0xFFB8862B;
    public static final OreProcessing.Slurry GEAR_OIL = OreProcessing.slurry("gear_oil", GEAR_OIL_TINT, false);

    // Steel Casing: Create's casing blocks, connected textures and all (see client/KineticClient).
    public static final DeferredBlock<CasingBlock> STEEL_CASING = BLOCKS.registerBlock(
        "steel_casing",
        CasingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> STEEL_CASING_ITEM = ITEMS.registerSimpleBlockItem(STEEL_CASING);

    // Steel-encased Shaft, Cogwheel and Large Cogwheel: Create's encased blocks with their own block entity types.
    // Click a Shaft or Cogwheel with a Steel Casing to encase it; a wrench takes the casing off (they drop the
    // plain Shaft or Cogwheel, as Create's do).
    private static BlockBehaviour.Properties encased() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    public static final DeferredBlock<SteelEncasedShaftBlock> STEEL_ENCASED_SHAFT = BLOCKS.registerBlock(
        "steel_encased_shaft", SteelEncasedShaftBlock::new, encased());
    public static final DeferredItem<BlockItem> STEEL_ENCASED_SHAFT_ITEM = ITEMS.registerSimpleBlockItem(STEEL_ENCASED_SHAFT);

    public static final DeferredBlock<SteelEncasedCogwheelBlock> STEEL_ENCASED_COGWHEEL = BLOCKS.registerBlock(
        "steel_encased_cogwheel", p -> new SteelEncasedCogwheelBlock(p, false), encased());
    public static final DeferredItem<BlockItem> STEEL_ENCASED_COGWHEEL_ITEM = ITEMS.registerSimpleBlockItem(STEEL_ENCASED_COGWHEEL);

    public static final DeferredBlock<SteelEncasedCogwheelBlock> STEEL_ENCASED_LARGE_COGWHEEL = BLOCKS.registerBlock(
        "steel_encased_large_cogwheel", p -> new SteelEncasedCogwheelBlock(p, true), encased());
    public static final DeferredItem<BlockItem> STEEL_ENCASED_LARGE_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(STEEL_ENCASED_LARGE_COGWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> STEEL_ENCASED_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("steel_encased_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(KineticTier.STEEL_ENCASED_SHAFT_BE.get(), pos, state),
                STEEL_ENCASED_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> STEEL_ENCASED_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("steel_encased_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(KineticTier.STEEL_ENCASED_COGWHEEL_BE.get(), pos, state),
                STEEL_ENCASED_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> STEEL_ENCASED_LARGE_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("steel_encased_large_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(KineticTier.STEEL_ENCASED_LARGE_COGWHEEL_BE.get(), pos, state),
                STEEL_ENCASED_LARGE_COGWHEEL.get()).build(null));

    // ---- Combustion Engines (kinetic/combustion) ------------------------------------------------------------------

    /** Items that burn as blaze fuel in a Combustion Engine (64 RPM instead of 32). Molten Blaze is the fluid one. */
    public static final TagKey<Item> BLAZE_FUELS =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "blaze_fuels"));

    private static BlockBehaviour.Properties engine(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(colour).noOcclusion()
            .lightLevel(state -> state.getValue(CombustionEngineBlock.LIT) ? 13 : 0);
    }

    public static final DeferredBlock<CombustionEngineBlock> COMBUSTION_ENGINE = BLOCKS.registerBlock(
        "combustion_engine", p -> new CombustionEngineBlock(p, false), engine(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> COMBUSTION_ENGINE_ITEM = ITEMS.registerSimpleBlockItem(COMBUSTION_ENGINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CombustionEngineBlockEntity>> COMBUSTION_ENGINE_BE =
        BLOCK_ENTITY_TYPES.register("combustion_engine",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CombustionEngineBlockEntity(KineticTier.COMBUSTION_ENGINE_BE.get(), pos, state, false),
                COMBUSTION_ENGINE.get()).build(null));

    public static final DeferredBlock<CombustionEngineBlock> COMPRESSED_COMBUSTION_ENGINE = BLOCKS.registerBlock(
        "compressed_combustion_engine", p -> new CombustionEngineBlock(p, true), engine(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> COMPRESSED_COMBUSTION_ENGINE_ITEM =
        ITEMS.registerSimpleBlockItem(COMPRESSED_COMBUSTION_ENGINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CombustionEngineBlockEntity>> COMPRESSED_COMBUSTION_ENGINE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_combustion_engine",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CombustionEngineBlockEntity(KineticTier.COMPRESSED_COMBUSTION_ENGINE_BE.get(), pos, state, true),
                COMPRESSED_COMBUSTION_ENGINE.get()).build(null));

    // ---- Steel Sails ----------------------------------------------------------------------------------------------

    /** A sail that counts as 2 on a windmill (BearingContraptionSteelSailMixin); in the create:windmill_sails tag. */
    public static final DeferredBlock<SteelSailBlock> STEEL_SAIL = BLOCKS.registerBlock(
        "steel_sail", SteelSailBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).strength(2f, 6f).noOcclusion());
    public static final DeferredItem<BlockItem> STEEL_SAIL_ITEM = ITEMS.registerSimpleBlockItem(STEEL_SAIL);

    // ---- Treadwheel -----------------------------------------------------------------------------------------------

    public static final DeferredBlock<TreadwheelBlock> TREADWHEEL = BLOCKS.registerBlock(
        "treadwheel", TreadwheelBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).mapColor(MapColor.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> TREADWHEEL_ITEM = ITEMS.registerSimpleBlockItem(TREADWHEEL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TreadwheelBlockEntity>> TREADWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("treadwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new TreadwheelBlockEntity(KineticTier.TREADWHEEL_BE.get(), pos, state),
                TREADWHEEL.get()).build(null));

    // ---- Transmission: Ratio Gearbox, Kinetic Governor, Overload Breaker (kinetic/transmission) -------------------

    public static final DeferredBlock<RatioGearboxBlock> RATIO_GEARBOX = BLOCKS.registerBlock(
        "ratio_gearbox", RatioGearboxBlock::new, encased());
    public static final DeferredItem<BlockItem> RATIO_GEARBOX_ITEM = ITEMS.registerSimpleBlockItem(RATIO_GEARBOX);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RatioGearboxBlockEntity>> RATIO_GEARBOX_BE =
        BLOCK_ENTITY_TYPES.register("ratio_gearbox",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new RatioGearboxBlockEntity(KineticTier.RATIO_GEARBOX_BE.get(), pos, state),
                RATIO_GEARBOX.get()).build(null));

    public static final DeferredBlock<KineticGovernorBlock> KINETIC_GOVERNOR = BLOCKS.registerBlock(
        "kinetic_governor", KineticGovernorBlock::new, encased());
    public static final DeferredItem<BlockItem> KINETIC_GOVERNOR_ITEM = ITEMS.registerSimpleBlockItem(KINETIC_GOVERNOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticGovernorBlockEntity>> KINETIC_GOVERNOR_BE =
        BLOCK_ENTITY_TYPES.register("kinetic_governor",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticGovernorBlockEntity(KineticTier.KINETIC_GOVERNOR_BE.get(), pos, state),
                KINETIC_GOVERNOR.get()).build(null));

    public static final DeferredBlock<OverloadBreakerBlock> OVERLOAD_BREAKER = BLOCKS.registerBlock(
        "overload_breaker", OverloadBreakerBlock::new, encased());
    public static final DeferredItem<BlockItem> OVERLOAD_BREAKER_ITEM = ITEMS.registerSimpleBlockItem(OVERLOAD_BREAKER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OverloadBreakerBlockEntity>> OVERLOAD_BREAKER_BE =
        BLOCK_ENTITY_TYPES.register("overload_breaker",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new OverloadBreakerBlockEntity(KineticTier.OVERLOAD_BREAKER_BE.get(), pos, state),
                OVERLOAD_BREAKER.get()).build(null));

    // ---- Stress storage: Flywheel Accumulators and the Clockwork Spring (kinetic/storage) --------------------------

    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** The charge a broken accumulator or spring keeps (copied by its loot table, restored when placed). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<StoredStress>> STORED_STRESS =
        COMPONENTS.registerComponentType("stored_stress", b -> b
            .persistent(StoredStress.CODEC)
            .networkSynchronized(StoredStress.STREAM_CODEC));

    private static BlockBehaviour.Properties storage(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(colour).noOcclusion();
    }

    public static final DeferredBlock<FlywheelAccumulatorBlock> FLYWHEEL_ACCUMULATOR = BLOCKS.registerBlock(
        "flywheel_accumulator", p -> new FlywheelAccumulatorBlock(p, AccumulatorKind.ACCUMULATOR), storage(MapColor.COLOR_GRAY));
    public static final DeferredItem<AccumulatorBlockItem> FLYWHEEL_ACCUMULATOR_ITEM = ITEMS.registerItem(
        "flywheel_accumulator", p -> new AccumulatorBlockItem(FLYWHEEL_ACCUMULATOR.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlywheelAccumulatorBlockEntity>> FLYWHEEL_ACCUMULATOR_BE =
        BLOCK_ENTITY_TYPES.register("flywheel_accumulator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FlywheelAccumulatorBlockEntity(KineticTier.FLYWHEEL_ACCUMULATOR_BE.get(), pos, state,
                    AccumulatorKind.ACCUMULATOR),
                FLYWHEEL_ACCUMULATOR.get()).build(null));

    public static final DeferredBlock<FlywheelAccumulatorBlock> COMPRESSED_FLYWHEEL_ACCUMULATOR = BLOCKS.registerBlock(
        "compressed_flywheel_accumulator", p -> new FlywheelAccumulatorBlock(p, AccumulatorKind.COMPRESSED),
        storage(MapColor.COLOR_RED));
    public static final DeferredItem<AccumulatorBlockItem> COMPRESSED_FLYWHEEL_ACCUMULATOR_ITEM = ITEMS.registerItem(
        "compressed_flywheel_accumulator", p -> new AccumulatorBlockItem(COMPRESSED_FLYWHEEL_ACCUMULATOR.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlywheelAccumulatorBlockEntity>> COMPRESSED_FLYWHEEL_ACCUMULATOR_BE =
        BLOCK_ENTITY_TYPES.register("compressed_flywheel_accumulator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FlywheelAccumulatorBlockEntity(KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR_BE.get(), pos,
                    state, AccumulatorKind.COMPRESSED),
                COMPRESSED_FLYWHEEL_ACCUMULATOR.get()).build(null));

    public static final DeferredBlock<FlywheelAccumulatorBlock> CLOCKWORK_SPRING = BLOCKS.registerBlock(
        "clockwork_spring", p -> new FlywheelAccumulatorBlock(p, AccumulatorKind.SPRING), storage(MapColor.COLOR_GRAY));
    public static final DeferredItem<AccumulatorBlockItem> CLOCKWORK_SPRING_ITEM = ITEMS.registerItem(
        "clockwork_spring", p -> new AccumulatorBlockItem(CLOCKWORK_SPRING.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlywheelAccumulatorBlockEntity>> CLOCKWORK_SPRING_BE =
        BLOCK_ENTITY_TYPES.register("clockwork_spring",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FlywheelAccumulatorBlockEntity(KineticTier.CLOCKWORK_SPRING_BE.get(), pos, state,
                    AccumulatorKind.SPRING),
                CLOCKWORK_SPRING.get()).build(null));

    public static final DeferredBlock<FlywheelAccumulatorBlock> PUMPED_STORAGE = BLOCKS.registerBlock(
        "pumped_storage", p -> new FlywheelAccumulatorBlock(p, AccumulatorKind.PUMPED), storage(MapColor.WATER));
    public static final DeferredItem<AccumulatorBlockItem> PUMPED_STORAGE_ITEM = ITEMS.registerItem(
        "pumped_storage", p -> new AccumulatorBlockItem(PUMPED_STORAGE.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlywheelAccumulatorBlockEntity>> PUMPED_STORAGE_BE =
        BLOCK_ENTITY_TYPES.register("pumped_storage",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FlywheelAccumulatorBlockEntity(KineticTier.PUMPED_STORAGE_BE.get(), pos, state,
                    AccumulatorKind.PUMPED),
                PUMPED_STORAGE.get()).build(null));

    // ---- Lubricator (kinetic/lubricator) --------------------------------------------------------------------------

    public static final DeferredBlock<LubricatorBlock> LUBRICATOR = BLOCKS.registerBlock(
        "lubricator", LubricatorBlock::new, encased());
    public static final DeferredItem<BlockItem> LUBRICATOR_ITEM = ITEMS.registerSimpleBlockItem(LUBRICATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LubricatorBlockEntity>> LUBRICATOR_BE =
        BLOCK_ENTITY_TYPES.register("lubricator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new LubricatorBlockEntity(KineticTier.LUBRICATOR_BE.get(), pos, state),
                LUBRICATOR.get()).build(null));

    // ---- Kinetic Monitor (kinetic/monitor, kinetic/stats) ---------------------------------------------------------

    public static final DeferredBlock<KineticMonitorBlock> KINETIC_MONITOR = BLOCKS.registerBlock(
        "kinetic_monitor", KineticMonitorBlock::new, encased());
    public static final DeferredItem<BlockItem> KINETIC_MONITOR_ITEM = ITEMS.registerSimpleBlockItem(KINETIC_MONITOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticMonitorBlockEntity>> KINETIC_MONITOR_BE =
        BLOCK_ENTITY_TYPES.register("kinetic_monitor",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticMonitorBlockEntity(KineticTier.KINETIC_MONITOR_BE.get(), pos, state),
                KINETIC_MONITOR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, KineticMonitorDisplaySource> KINETIC_MONITOR_SOURCE =
        DISPLAY_SOURCES.register("kinetic_monitor", KineticMonitorDisplaySource::new);

    private KineticTier() {}

    /** Called from the mod constructor: loading the class adds the tier's entries to our registers. */
    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        KineticHeat.register();
        SteelActors.register(modEventBus);
        KineticGoggles.register(modEventBus);
        SteelMovers.register();
        KineticWireless.register();
    }

    /**
     * Called inside commonSetup's enqueueWork. Create's encased blocks have no stress impact of their own
     * (Registrate registers 0 for them, which is also what an unregistered block reports), so the only hook is
     * the encasing variants.
     */
    public static void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), STEEL_ENCASED_SHAFT.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), STEEL_ENCASED_COGWHEEL.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), STEEL_ENCASED_LARGE_COGWHEEL.get());

        // Generators: capacity per RPM, and the RPM the item tooltips show (up to 64 with blaze fuel).
        BlockStressValues.CAPACITIES.register(COMBUSTION_ENGINE.get(), () -> CombustionEngineBlockEntity.CAPACITY);
        BlockStressValues.CAPACITIES.register(COMPRESSED_COMBUSTION_ENGINE.get(),
            () -> CombustionEngineBlockEntity.CAPACITY * CompressedMachine.STRESS_MULTIPLIER);
        BlockStressValues.RPM.register(COMBUSTION_ENGINE.get(), new BlockStressValues.GeneratedRpm(CombustionEngineBlockEntity.BLAZE_RPM, true));
        BlockStressValues.RPM.register(COMPRESSED_COMBUSTION_ENGINE.get(),
            new BlockStressValues.GeneratedRpm(CombustionEngineBlockEntity.BLAZE_RPM, true));
        // Treadwheel: the medium size's capacity per RPM (the real value depends on the walker, see the block entity).
        BlockStressValues.CAPACITIES.register(TREADWHEEL.get(),
            () -> TreadwheelBlockEntity.CAPACITY[2] / (double) TreadwheelBlockEntity.RPM);
        BlockStressValues.RPM.register(TREADWHEEL.get(), new BlockStressValues.GeneratedRpm(TreadwheelBlockEntity.RPM, true));
        KineticHeat.commonSetup();
        KineticGoggles.commonSetup();
        SteelMovers.commonSetup();
        KineticWireless.commonSetup();
        // Transmission blocks add no stress of their own, as Create's Clutch and Gearshift.
        for (var block : List.of(RATIO_GEARBOX, KINETIC_GOVERNOR, OVERLOAD_BREAKER))
            BlockStressValues.IMPACTS.register(block.get(), () -> 0);
        // Stress storage: a nominal capacity (the discharge rate at 32 RPM) so the tooltips say "up to" something.
        // The real values are dynamic (see FlywheelAccumulatorBlockEntity); the stress impact is hidden.
        for (var block : List.of(FLYWHEEL_ACCUMULATOR, COMPRESSED_FLYWHEEL_ACCUMULATOR, CLOCKWORK_SPRING, PUMPED_STORAGE)) {
            AccumulatorKind kind = block.get().kind();
            BlockStressValues.CAPACITIES.register(block.get(), () -> kind.maxDischarge / (double) AccumulatorKind.NOMINAL_RPM);
            BlockStressValues.RPM.register(block.get(), new BlockStressValues.GeneratedRpm(AccumulatorKind.NOMINAL_RPM, true));
        }
        BlockStressValues.IMPACTS.register(LUBRICATOR.get(), () -> 0);
        BlockStressValues.IMPACTS.register(KINETIC_MONITOR.get(), () -> 0);
        DisplaySource.BY_BLOCK.add(KINETIC_MONITOR.get(), KINETIC_MONITOR_SOURCE.get());
        SteelActors.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        SteelActors.registerCapabilities(event);
        for (BlockEntityType<CombustionEngineBlockEntity> type : List.of(COMBUSTION_ENGINE_BE.get(), COMPRESSED_COMBUSTION_ENGINE_BE.get())) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, LUBRICATOR_BE.get(), (be, side) -> be.fluidHandler());
    }

    /**
     * Creative tab order: mechanism, casing and encased, generators, storage, transmission, wireless, monitor and
     * lubricator, heater, actors, the bearing and the other movers, goggles.
     */
    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        items.add(KINETIC_MECHANISM);
        items.add(STEEL_CASING_ITEM);
        items.add(STEEL_ENCASED_SHAFT_ITEM);
        items.add(STEEL_ENCASED_COGWHEEL_ITEM);
        items.add(STEEL_ENCASED_LARGE_COGWHEEL_ITEM);
        items.add(COMBUSTION_ENGINE_ITEM);
        items.add(COMPRESSED_COMBUSTION_ENGINE_ITEM);
        items.add(TREADWHEEL_ITEM);
        items.add(STEEL_SAIL_ITEM);
        items.add(CLOCKWORK_SPRING_ITEM);
        items.add(PUMPED_STORAGE_ITEM);
        items.add(FLYWHEEL_ACCUMULATOR_ITEM);
        items.add(COMPRESSED_FLYWHEEL_ACCUMULATOR_ITEM);
        items.add(RATIO_GEARBOX_ITEM);
        items.add(KINETIC_GOVERNOR_ITEM);
        items.add(OVERLOAD_BREAKER_ITEM);
        items.addAll(KineticWireless.tabItems());
        items.add(KINETIC_MONITOR_ITEM);
        items.add(LUBRICATOR_ITEM);
        items.add(KineticHeat.FRICTION_HEATER_ITEM);
        items.addAll(SteelActors.tabItems());
        items.add(KineticHeat.STEEL_MECHANICAL_BEARING_ITEM);
        items.addAll(SteelMovers.tabItems());
        items.add(KineticGoggles.ITEM);
        return items;
    }
}
