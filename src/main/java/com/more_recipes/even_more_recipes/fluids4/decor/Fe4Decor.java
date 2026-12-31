package com.more_recipes.even_more_recipes.fluids4.decor;

import java.util.List;
import java.util.function.BiConsumer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion IV chat 5 decor: Ceramic Tiles (block, slab, stairs, wall) and Checkered Ceramic Tiles from the Tunnel Kiln's
 * Ceramic Tile, Float Glass and its pane from the Float Pane, and Process Pipework. Noble gas lamps need no new blocks: the Argon
 * Lamp, Krypton Glass, Neon Tubes and Xenon Floodlight of Fluid Expansion II already cover them. Assets and recipes come from
 * {@code tools/fluids4/gen_fe4_decor.py}.
 */
public final class Fe4Decor {

    private static BlockBehaviour.Properties ceramic() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.8f, 6.0f).sound(SoundType.DEEPSLATE_TILES)
            .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties glass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.4f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false);
    }

    public static final DeferredBlock<Block> CERAMIC_TILE_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerBlock("ceramic_tile_block", Block::new, ceramic());
    public static final DeferredItem<BlockItem> CERAMIC_TILE_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CERAMIC_TILE_BLOCK);
    public static final DeferredBlock<SlabBlock> CERAMIC_TILE_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock("ceramic_tile_slab", SlabBlock::new, ceramic());
    public static final DeferredItem<BlockItem> CERAMIC_TILE_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CERAMIC_TILE_SLAB);
    public static final DeferredBlock<StairBlock> CERAMIC_TILE_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock("ceramic_tile_stairs",
        p -> new StairBlock(CERAMIC_TILE_BLOCK.get().defaultBlockState(), p), ceramic());
    public static final DeferredItem<BlockItem> CERAMIC_TILE_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CERAMIC_TILE_STAIRS);
    public static final DeferredBlock<WallBlock> CERAMIC_TILE_WALL = CreateEvenMoreRecipes.BLOCKS.registerBlock("ceramic_tile_wall", WallBlock::new, ceramic());
    public static final DeferredItem<BlockItem> CERAMIC_TILE_WALL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CERAMIC_TILE_WALL);
    public static final DeferredBlock<Block> CHECKERED_CERAMIC_TILES = CreateEvenMoreRecipes.BLOCKS.registerBlock("checkered_ceramic_tiles", Block::new, ceramic());
    public static final DeferredItem<BlockItem> CHECKERED_CERAMIC_TILES_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHECKERED_CERAMIC_TILES);

    public static final DeferredBlock<TransparentBlock> FLOAT_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock("float_glass", TransparentBlock::new, glass());
    public static final DeferredItem<BlockItem> FLOAT_GLASS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOAT_GLASS);
    public static final DeferredBlock<IronBarsBlock> FLOAT_GLASS_PANE = CreateEvenMoreRecipes.BLOCKS.registerBlock("float_glass_pane", IronBarsBlock::new, glass());
    public static final DeferredItem<BlockItem> FLOAT_GLASS_PANE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOAT_GLASS_PANE);

    public static final DeferredBlock<Block> PROCESS_PIPEWORK = CreateEvenMoreRecipes.BLOCKS.registerBlock("process_pipework", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0f, 6.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> PROCESS_PIPEWORK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PROCESS_PIPEWORK);

    private Fe4Decor() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(CERAMIC_TILE_BLOCK_ITEM.toStack(), CERAMIC_TILE_SLAB_ITEM.toStack(), CERAMIC_TILE_STAIRS_ITEM.toStack(),
            CERAMIC_TILE_WALL_ITEM.toStack(), CHECKERED_CERAMIC_TILES_ITEM.toStack(), FLOAT_GLASS_ITEM.toStack(),
            FLOAT_GLASS_PANE_ITEM.toStack(), PROCESS_PIPEWORK_ITEM.toStack());
    }

    /** JEI info pages: text key {@code createevenmorerecipes.info.fluids4.<id>}. */
    public static void registerInfo(BiConsumer<ItemStack, String> info) {
        info.accept(CERAMIC_TILE_BLOCK_ITEM.toStack(), "ceramic_decor");
        info.accept(FLOAT_GLASS_ITEM.toStack(), "float_glass");
        info.accept(PROCESS_PIPEWORK_ITEM.toStack(), "process_pipework");
    }
}
