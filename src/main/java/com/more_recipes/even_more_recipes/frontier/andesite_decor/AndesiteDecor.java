package com.more_recipes.even_more_recipes.frontier.andesite_decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Frontier FR18: Andesite Alloy decor (bricks, small bricks, tiles with stairs / slab / wall variants, a pillar and
 * a see-through grate). Properties follow Create's Andesite Alloy Block (a copy of Andesite, stone map colour, needs a
 * pickaxe). Recipes and assets come from {@code tools/frontier/gen_andesite_decor.py} and hand-written JSON; see
 * {@code guide/systems/frontier.md}.
 */
public final class AndesiteDecor {

    public static final DeferredBlock<Block> BRICKS = block("andesite_alloy_bricks", Block::new);
    public static final DeferredBlock<StairBlock> BRICK_STAIRS = block("andesite_alloy_brick_stairs",
        p -> new StairBlock(BRICKS.get().defaultBlockState(), p));
    public static final DeferredBlock<SlabBlock> BRICK_SLAB = block("andesite_alloy_brick_slab", SlabBlock::new);
    public static final DeferredBlock<WallBlock> BRICK_WALL = block("andesite_alloy_brick_wall", WallBlock::new);
    public static final DeferredBlock<Block> SMALL_BRICKS = block("small_andesite_alloy_bricks", Block::new);
    public static final DeferredBlock<Block> TILES = block("andesite_alloy_tiles", Block::new);
    public static final DeferredBlock<StairBlock> TILE_STAIRS = block("andesite_alloy_tile_stairs",
        p -> new StairBlock(TILES.get().defaultBlockState(), p));
    public static final DeferredBlock<SlabBlock> TILE_SLAB = block("andesite_alloy_tile_slab", SlabBlock::new);
    public static final DeferredBlock<RotatedPillarBlock> PILLAR = block("andesite_alloy_pillar", RotatedPillarBlock::new);
    /** See-through like the copper grate: waterloggable, no occlusion, never suffocates or blocks the view. */
    public static final DeferredBlock<WaterloggedTransparentBlock> GRATE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "andesite_alloy_grate", WaterloggedTransparentBlock::new,
        properties().noOcclusion()
            .isValidSpawn((s, l, p, t) -> false)
            .isRedstoneConductor((s, l, p) -> false)
            .isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false));

    public static final DeferredItem<BlockItem> BRICKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRICKS);
    public static final DeferredItem<BlockItem> BRICK_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRICK_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRICK_SLAB);
    public static final DeferredItem<BlockItem> BRICK_WALL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRICK_WALL);
    public static final DeferredItem<BlockItem> SMALL_BRICKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SMALL_BRICKS);
    public static final DeferredItem<BlockItem> TILES_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TILES);
    public static final DeferredItem<BlockItem> TILE_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TILE_STAIRS);
    public static final DeferredItem<BlockItem> TILE_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TILE_SLAB);
    public static final DeferredItem<BlockItem> PILLAR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PILLAR);
    public static final DeferredItem<BlockItem> GRATE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GRATE);

    private AndesiteDecor() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.STONE).requiresCorrectToolForDrops();
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties());
    }

    /** Called from {@code Frontier.init()}: loading the class adds the blocks and items to our registers. */
    public static void init() {}

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(BRICKS_ITEM.toStack());
        items.add(BRICK_STAIRS_ITEM.toStack());
        items.add(BRICK_SLAB_ITEM.toStack());
        items.add(BRICK_WALL_ITEM.toStack());
        items.add(SMALL_BRICKS_ITEM.toStack());
        items.add(TILES_ITEM.toStack());
        items.add(TILE_STAIRS_ITEM.toStack());
        items.add(TILE_SLAB_ITEM.toStack());
        items.add(PILLAR_ITEM.toStack());
        items.add(GRATE_ITEM.toStack());
        return items;
    }
}
