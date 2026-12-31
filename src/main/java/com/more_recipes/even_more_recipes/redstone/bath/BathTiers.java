package com.more_recipes.even_more_recipes.redstone.bath;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * R11e: the Compressed, Parallel and Routed Stabilizing Baths. Compressed is the Steel bath under bigger numbers
 * ({@link #COMPRESSED}); Parallel and Routed are a row of three tubs sharing the master's tanks, see
 * {@link ParallelStabilizingBathBlockEntity}. There is no Compressed Parallel tier.
 */
public final class BathTiers {

    /** 8000 mB tanks, four lattices per cycle (400 mB of each fluid), twice as fast. */
    public static final StabilizingBathBlockEntity.Params COMPRESSED = new StabilizingBathBlockEntity.Params(8000, 4, 2f);

    /** Supercompressed (supercompressed/): 4x the tanks, 2x the batch, 1.5x the speed of the Compressed bath. */
    public static final StabilizingBathBlockEntity.Params SUPER = new StabilizingBathBlockEntity.Params(
        COMPRESSED.tankCapacity() * CompressionTier.SUPER_TANK_FACTOR, COMPRESSED.batch() * CompressionTier.SUPER_BATCH_FACTOR,
        COMPRESSED.speed() * (float) CompressionTier.SUPER_SPEED_FACTOR);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StabilizingBathBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_stabilizing_bath", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StabilizingBathBlockEntity(BathTiers.COMPRESSED_BE.get(), pos, state, COMPRESSED),
            BathTiers.COMPRESSED_BATH.get()).build(null));
    public static final DeferredBlock<StabilizingBathBlock> COMPRESSED_BATH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_stabilizing_bath", props -> new StabilizingBathBlock(props, () -> BathTiers.COMPRESSED_BE.get()),
        bathProperties(MapColor.COLOR_BROWN));
    public static final DeferredItem<BlockItem> COMPRESSED_BATH_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BATH);

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ParallelStabilizingBathBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStabilizingBathBlockEntity>> masterType,
                      DeferredBlock<StabilizingBathLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStabilizingBathBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_stabilizing_bath", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_stabilizing_bath", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    private BathTiers() {}

    private static BlockBehaviour.Properties bathProperties(MapColor colour) {
        // noOcclusion: the tub is open on top.
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 7f).sound(SoundType.METAL).noOcclusion();
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStabilizingBathBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStabilizingBathBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<StabilizingBathLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ParallelStabilizingBathBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ParallelStabilizingBathBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()),
            bathProperties(colour).pushReaction(PushReaction.BLOCK));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new StabilizingBathLaneBlock(props, () -> laneType[0].get()),
            bathProperties(colour).pushReaction(PushReaction.BLOCK).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelStabilizingBathBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelStabilizingBathBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Called from the mod constructor: loading the class adds the blocks, items and block entity types. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        List<BlockEntityType<? extends StabilizingBathBlockEntity>> types = List.of(COMPRESSED_BE.get(),
            PARALLEL.masterType().get(), PARALLEL.laneType().get(), ROUTED.masterType().get(), ROUTED.laneType().get());
        for (BlockEntityType<? extends StabilizingBathBlockEntity> type : types) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        }
    }

    /** Every block entity type of the tiers (the client registers the bath renderer for each). */
    public static List<BlockEntityType<? extends StabilizingBathBlockEntity>> types() {
        return List.of(COMPRESSED_BE.get(), PARALLEL.masterType().get(), PARALLEL.laneType().get(),
            ROUTED.masterType().get(), ROUTED.laneType().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED_BATH_ITEM.toStack(), PARALLEL.item().toStack(), ROUTED.item().toStack());
    }
}
