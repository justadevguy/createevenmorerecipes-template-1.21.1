package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Millworks stage M6b Railway: Semaphore Signal, Buffer Stop, Water Crane, Train Loading Chute, Railway Crossing Gate. */
public final class RailWorks {

    private static BlockBehaviour.Properties castIron() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(3.5f, 9.0f).noOcclusion();
    }

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL)
            .sound(SoundType.NETHERITE_BLOCK).strength(4.0f, 12.0f).noOcclusion();
    }

    public static final DeferredBlock<SemaphoreSignalBlock> SEMAPHORE_SIGNAL =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("semaphore_signal", SemaphoreSignalBlock::new, castIron());
    public static final DeferredItem<SemaphoreSignalItem> SEMAPHORE_SIGNAL_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "semaphore_signal", () -> new SemaphoreSignalItem(SEMAPHORE_SIGNAL.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SemaphoreSignalBlockEntity>> SEMAPHORE_SIGNAL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("semaphore_signal", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SemaphoreSignalBlockEntity(RailWorks.SEMAPHORE_SIGNAL_BE.get(), pos, state),
            SEMAPHORE_SIGNAL.get()).build(null));

    public static final DeferredBlock<BufferStopBlock> BUFFER_STOP =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("buffer_stop", BufferStopBlock::new, castIron());
    public static final DeferredItem<BlockItem> BUFFER_STOP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BUFFER_STOP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BufferStopBlockEntity>> BUFFER_STOP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("buffer_stop", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BufferStopBlockEntity(RailWorks.BUFFER_STOP_BE.get(), pos, state),
            BUFFER_STOP.get()).build(null));

    public static final DeferredBlock<WaterCraneBlock> WATER_CRANE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("water_crane", WaterCraneBlock::new, castIron());
    public static final DeferredItem<BlockItem> WATER_CRANE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WATER_CRANE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterCraneBlockEntity>> WATER_CRANE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("water_crane", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WaterCraneBlockEntity(RailWorks.WATER_CRANE_BE.get(), pos, state),
            WATER_CRANE.get()).build(null));

    public static final DeferredBlock<TrainLoadingChuteBlock> TRAIN_LOADING_CHUTE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("train_loading_chute", TrainLoadingChuteBlock::new, steel());
    public static final DeferredItem<BlockItem> TRAIN_LOADING_CHUTE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TRAIN_LOADING_CHUTE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrainLoadingChuteBlockEntity>> TRAIN_LOADING_CHUTE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("train_loading_chute", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TrainLoadingChuteBlockEntity(RailWorks.TRAIN_LOADING_CHUTE_BE.get(), pos, state),
            TRAIN_LOADING_CHUTE.get()).build(null));

    public static final DeferredBlock<RailwayCrossingGateBlock> CROSSING_GATE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("railway_crossing_gate", RailwayCrossingGateBlock::new, steel());
    public static final DeferredItem<BlockItem> CROSSING_GATE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CROSSING_GATE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailwayCrossingGateBlockEntity>> CROSSING_GATE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("railway_crossing_gate", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailwayCrossingGateBlockEntity(RailWorks.CROSSING_GATE_BE.get(), pos, state),
            CROSSING_GATE.get()).build(null));

    private RailWorks() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WATER_CRANE_BE.get(), (be, side) -> be.tank);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(SEMAPHORE_SIGNAL_ITEM.get()));
        items.add(new ItemStack(BUFFER_STOP_ITEM.get()));
        items.add(new ItemStack(WATER_CRANE_ITEM.get()));
        items.add(new ItemStack(TRAIN_LOADING_CHUTE_ITEM.get()));
        items.add(new ItemStack(CROSSING_GATE_ITEM.get()));
    }
}
