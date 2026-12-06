package com.more_recipes.even_more_recipes.industry.distillation.compressed;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Compressed Distillation Column and Compressed Distillation Segment ({@link CompressedDistillationColumnBlockEntity}):
 * the compressed tier of the Distillation Column. Hooked into {@code Industry} with one line per method.
 */
public final class CompressedDistillation {

    public static final DeferredBlock<CompressedDistillationColumnBlock> COLUMN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_distillation_column", CompressedDistillationColumnBlock::new, properties());
    public static final DeferredItem<BlockItem> COLUMN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COLUMN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedDistillationColumnBlockEntity>> COLUMN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_distillation_column", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CompressedDistillationColumnBlockEntity(CompressedDistillation.COLUMN_BE.get(), pos, state),
            COLUMN.get()).build(null));

    public static final DeferredBlock<CompressedDistillationSegmentBlock> SEGMENT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_distillation_segment", CompressedDistillationSegmentBlock::new, properties().noOcclusion());
    public static final DeferredItem<BlockItem> SEGMENT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SEGMENT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedDistillationSegmentBlockEntity>> SEGMENT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_distillation_segment", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CompressedDistillationSegmentBlockEntity(CompressedDistillation.SEGMENT_BE.get(), pos, state),
            SEGMENT.get()).build(null));

    private CompressedDistillation() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK);
    }

    /** From {@code Industry.init()}: loading the class registers the blocks, items and block entities. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COLUMN_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COLUMN_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SEGMENT_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COLUMN_ITEM.toStack(), SEGMENT_ITEM.toStack());
    }
}
