package com.more_recipes.even_more_recipes.fluids.fermentation;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.tier.FluidRowBlock;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * F10c: the Parallel and Routed Fermentation Vats, a row of three vats sharing the master's tanks, see
 * {@link FermentationRowBlockEntity}. Ids {@code parallel_fermentation_vat}, {@code routed_fermentation_vat}
 * (+ {@code _lane}).
 */
public final class FermentationTiers {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    /** A tier's row: master block, its item, the two block entity types and the lane block. */
    public record Row(DeferredBlock<FluidRowBlock<FermentationRowBlockEntity>> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<FermentationRowBlockEntity>> masterType,
                      DeferredBlock<FluidRowBlock.Lane<FermentationRowBlockEntity>> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<FermentationRowBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_fermentation_vat", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_fermentation_vat", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    private FermentationTiers() {}

    private static BlockBehaviour.Properties props(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 7f).sound(SoundType.METAL).noOcclusion()
            .pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<FermentationRowBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<FermentationRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<FluidRowBlock.Lane<FermentationRowBlockEntity>>[] lane = new DeferredBlock[1];
        DeferredBlock<FluidRowBlock<FermentationRowBlockEntity>> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> new FluidRowBlock<>(p, tier, FermentationRowBlockEntity.class, () -> masterType[0].get(),
                () -> lane[0].get(), SHAPE), props(colour));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_lane",
            p -> new FluidRowBlock.Lane<>(p, tier, FermentationRowBlockEntity.class, () -> laneType[0].get(), SHAPE),
            props(colour).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new FermentationRowBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id + "_lane", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FermentationRowBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<BlockEntityType<FermentationRowBlockEntity>> types() {
        return List.of(PARALLEL.masterType().get(), PARALLEL.laneType().get(), ROUTED.masterType().get(),
            ROUTED.laneType().get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<FermentationRowBlockEntity> type : types()) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL.item().toStack(), ROUTED.item().toStack());
    }
}
