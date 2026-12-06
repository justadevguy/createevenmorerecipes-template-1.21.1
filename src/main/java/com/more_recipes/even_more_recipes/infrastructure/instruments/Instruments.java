package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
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

/** Infrastructure stage I2: Pressure Gauge, Flow Meter, Relief Valve, Fluid Manifold (see {@code guide/systems/infrastructure.md}). */
public final class Instruments {

    public static final DeferredBlock<PressureGaugeBlock> PRESSURE_GAUGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "pressure_gauge", PressureGaugeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.COPPER).strength(1.5f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> PRESSURE_GAUGE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PRESSURE_GAUGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PressureGaugeBlockEntity>> PRESSURE_GAUGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pressure_gauge",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PressureGaugeBlockEntity(Instruments.PRESSURE_GAUGE_BE.get(), pos, state),
                PRESSURE_GAUGE.get()).build(null));

    public static final DeferredBlock<FlowMeterBlock> FLOW_METER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "flow_meter", FlowMeterBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(2.0f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> FLOW_METER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOW_METER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlowMeterBlockEntity>> FLOW_METER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("flow_meter",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FlowMeterBlockEntity(Instruments.FLOW_METER_BE.get(), pos, state),
                FLOW_METER.get()).build(null));

    public static final DeferredBlock<ReliefValveBlock> RELIEF_VALVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "relief_valve", ReliefValveBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(2.0f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> RELIEF_VALVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(RELIEF_VALVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReliefValveBlockEntity>> RELIEF_VALVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("relief_valve",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ReliefValveBlockEntity(Instruments.RELIEF_VALVE_BE.get(), pos, state),
                RELIEF_VALVE.get()).build(null));

    public static final DeferredBlock<FluidManifoldBlock> FLUID_MANIFOLD = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fluid_manifold", FluidManifoldBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(2.0f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> FLUID_MANIFOLD_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLUID_MANIFOLD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidManifoldBlockEntity>> FLUID_MANIFOLD_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fluid_manifold",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FluidManifoldBlockEntity(Instruments.FLUID_MANIFOLD_BE.get(), pos, state),
                FLUID_MANIFOLD.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, PressureGaugeDisplaySource> PRESSURE_GAUGE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("pressure_gauge", PressureGaugeDisplaySource::new);
    public static final DeferredHolder<DisplaySource, FlowMeterDisplaySource> FLOW_METER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("flow_meter", FlowMeterDisplaySource::new);

    private Instruments() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(PRESSURE_GAUGE.get(), PRESSURE_GAUGE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(FLOW_METER.get(), FLOW_METER_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_MANIFOLD_BE.get(), (be, side) -> be.handler(side));
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(PRESSURE_GAUGE_ITEM.get()));
        items.add(new ItemStack(FLOW_METER_ITEM.get()));
        items.add(new ItemStack(RELIEF_VALVE_ITEM.get()));
        items.add(new ItemStack(FLUID_MANIFOLD_ITEM.get()));
    }
}
