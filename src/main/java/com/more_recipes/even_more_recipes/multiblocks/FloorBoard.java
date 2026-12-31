package com.more_recipes.even_more_recipes.multiblocks;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Registry entries of the Factory Floor Board. */
public final class FloorBoard {

    public static final DeferredBlock<FloorBoardBlock> BLOCK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "factory_floor_board", FloorBoardBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.COLOR_GREEN)
            .sound(SoundType.COPPER));

    public static final DeferredItem<BlockItem> ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLOCK);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloorBoardBlockEntity>> BLOCK_ENTITY =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("factory_floor_board",
            () -> BlockEntityType.Builder.of(FloorBoardBlockEntity::new, BLOCK.get()).build(null));

    public static final DeferredHolder<DisplaySource, FloorBoardDisplaySource> DISPLAY_SOURCE =
        GrandMultiblocks.DISPLAY_SOURCES.register("factory_floor_board", FloorBoardDisplaySource::new);

    private FloorBoard() {}

    /** Loads this class while the shared registers are still open. */
    static void init() {}
}
