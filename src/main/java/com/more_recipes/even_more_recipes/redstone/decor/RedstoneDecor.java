package com.more_recipes.even_more_recipes.redstone.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Redstone Synthesis R10: the decor of the line. Cinnabar Block, Polished Cinnabar, Vermilion Bricks and Red Silt Bricks
 * (each with stairs / slab / wall except the raw block), Sulfur Block and six Charged Redstone Lamps (one per material).
 * Plain vanilla block classes; assets, recipes and tags come from {@code tools/redstone/gen_redstone_decor.py}.
 * See {@code guide/systems/redstone.md}.
 */
public final class RedstoneDecor {

    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    private static BlockBehaviour.Properties stone(Block copy, MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(copy).mapColor(colour);
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory,
                                                            BlockBehaviour.Properties props) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    private static final BlockBehaviour.Properties CINNABAR = stone(Blocks.STONE, MapColor.COLOR_RED);
    private static final BlockBehaviour.Properties POLISHED = stone(Blocks.POLISHED_ANDESITE, MapColor.COLOR_RED);
    private static final BlockBehaviour.Properties VERMILION = stone(Blocks.BRICKS, MapColor.COLOR_RED);
    private static final BlockBehaviour.Properties SILT = stone(Blocks.BRICKS, MapColor.TERRACOTTA_RED);

    public static final DeferredBlock<Block> CINNABAR_BLOCK = block("cinnabar_block", Block::new, CINNABAR);

    public static final DeferredBlock<Block> POLISHED_CINNABAR = block("polished_cinnabar", Block::new, POLISHED);
    public static final DeferredBlock<StairBlock> POLISHED_CINNABAR_STAIRS = block("polished_cinnabar_stairs",
        p -> new StairBlock(POLISHED_CINNABAR.get().defaultBlockState(), p), POLISHED);
    public static final DeferredBlock<SlabBlock> POLISHED_CINNABAR_SLAB = block("polished_cinnabar_slab", SlabBlock::new, POLISHED);
    public static final DeferredBlock<WallBlock> POLISHED_CINNABAR_WALL = block("polished_cinnabar_wall", WallBlock::new, POLISHED);

    public static final DeferredBlock<Block> VERMILION_BRICKS = block("vermilion_bricks", Block::new, VERMILION);
    public static final DeferredBlock<StairBlock> VERMILION_BRICK_STAIRS = block("vermilion_brick_stairs",
        p -> new StairBlock(VERMILION_BRICKS.get().defaultBlockState(), p), VERMILION);
    public static final DeferredBlock<SlabBlock> VERMILION_BRICK_SLAB = block("vermilion_brick_slab", SlabBlock::new, VERMILION);
    public static final DeferredBlock<WallBlock> VERMILION_BRICK_WALL = block("vermilion_brick_wall", WallBlock::new, VERMILION);

    public static final DeferredBlock<Block> RED_SILT_BRICKS = block("red_silt_bricks", Block::new, SILT);
    public static final DeferredBlock<StairBlock> RED_SILT_BRICK_STAIRS = block("red_silt_brick_stairs",
        p -> new StairBlock(RED_SILT_BRICKS.get().defaultBlockState(), p), SILT);
    public static final DeferredBlock<SlabBlock> RED_SILT_BRICK_SLAB = block("red_silt_brick_slab", SlabBlock::new, SILT);
    public static final DeferredBlock<WallBlock> RED_SILT_BRICK_WALL = block("red_silt_brick_wall", WallBlock::new, SILT);

    public static final DeferredBlock<Block> SULFUR_BLOCK = block("sulfur_block", Block::new,
        stone(Blocks.STONE, MapColor.COLOR_YELLOW).strength(1.5f, 6.0f));

    /** The six lamp materials, in ladder order. */
    public static final List<String> LAMP_MATERIALS = List.of("andesite", "copper", "brass", "bronze", "cast_iron", "steel");
    public static final List<DeferredBlock<RedstoneLampBlock>> LAMPS = new ArrayList<>();

    static {
        for (String material : LAMP_MATERIALS) {
            LAMPS.add(block("charged_redstone_lamp_" + material, RedstoneLampBlock::new,
                BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP).sound(SoundType.METAL).strength(1.0f, 3.0f)
                    .lightLevel(state -> state.getValue(RedstoneLampBlock.LIT) ? 15 : 0)));
        }
    }

    private RedstoneDecor() {}

    /** From the mod constructor: loading the class registers everything. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
