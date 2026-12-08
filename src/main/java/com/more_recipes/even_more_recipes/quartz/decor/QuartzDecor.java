package com.more_recipes.even_more_recipes.quartz.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Quartz update Q2b: the decor of the nine gem quartz types and Rose Quartz. Each full type gets a block, bricks,
 * tiles, small tiles, a pillar, a redstone lamp, and stairs / slab / wall variants of the block, bricks and tiles.
 * Rose Quartz has bricks, a pillar and stairs / slab / wall variants of its block (Create's
 * {@code create:rose_quartz_block}) and of its bricks. Properties are a copy of Quartz Block with the type's map
 * colour. Textures, models, blockstates and recipes are generated or hand-written JSON; see
 * {@code guide/systems/quartz.md}.
 */
public final class QuartzDecor {

    /** Every block and item of this class, in creative tab order. */
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    /** The nine gem types with a full decor set, and the map colour of each. */
    private record Gem(String name, MapColor color) {}

    private static final List<Gem> GEMS = List.of(
        new Gem("smoky_quartz", MapColor.TERRACOTTA_GRAY),
        new Gem("frost_quartz", MapColor.ICE),
        new Gem("citrine", MapColor.GOLD),
        new Gem("storm_quartz", MapColor.LAPIS),
        new Gem("ender_quartz", MapColor.WARPED_NYLIUM),
        new Gem("verdant_quartz", MapColor.GRASS),
        new Gem("ember_quartz", MapColor.FIRE),
        new Gem("black_onyx", MapColor.COLOR_BLACK),
        new Gem("prismatic_quartz", MapColor.QUARTZ));

    static {
        for (Gem gem : GEMS) {
            fullSet(gem.name(), gem.color());
        }
        roseSet();
    }

    private QuartzDecor() {}

    /** The 14 blocks of a gem: block, bricks, tiles, small tiles, pillar, lamp and the stair / slab / wall variants. */
    private static void fullSet(String n, MapColor color) {
        BlockBehaviour.Properties props = properties(color);

        DeferredBlock<Block> block = block(n + "_block", Block::new, props);
        DeferredBlock<Block> bricks = block(n + "_bricks", Block::new, props);
        DeferredBlock<Block> tiles = block(n + "_tiles", Block::new, props);
        block("small_" + n + "_tiles", Block::new, props);
        block(n + "_pillar", RotatedPillarBlock::new, props);
        block(n + "_lamp", RedstoneLampBlock::new,
            // A fresh Properties: lightLevel mutates, and the shared one would give every other block of the set the lamp's lambda.
            properties(color).lightLevel(state -> state.getValue(RedstoneLampBlock.LIT) ? 15 : 0));

        stairsSlab(n, "", block, props);
        stairsSlab(n, "brick_", bricks, props);
        stairsSlab(n, "tile_", tiles, props);
        wall(n + "_wall", props);
        wall(n + "_brick_wall", props);
    }

    /** Rose Quartz: bricks, a pillar, and stairs / slab / wall variants of Create's rose block and of its bricks. */
    private static void roseSet() {
        BlockBehaviour.Properties props = properties(MapColor.COLOR_PINK);

        DeferredBlock<Block> bricks = block("rose_quartz_bricks", Block::new, props);
        block("rose_quartz_pillar", RotatedPillarBlock::new, props);

        Supplier<? extends Block> createRose = AllBlocks.ROSE_QUARTZ_BLOCK;
        stairsSlab("rose_quartz", "", createRose, props);
        stairsSlab("rose_quartz", "brick_", bricks, props);
        wall("rose_quartz_wall", props);
        wall("rose_quartz_brick_wall", props);
    }

    /** Stairs and slab of a base block: {@code <n>_<infix>stairs} and {@code <n>_<infix>slab}. */
    private static void stairsSlab(String n, String infix, Supplier<? extends Block> base,
            BlockBehaviour.Properties props) {
        block(n + "_" + infix + "stairs", p -> new StairBlock(base.get().defaultBlockState(), p), props);
        block(n + "_" + infix + "slab", SlabBlock::new, props);
    }

    private static void wall(String id, BlockBehaviour.Properties props) {
        block(id, WallBlock::new, props);
    }

    private static BlockBehaviour.Properties properties(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).mapColor(color);
    }

    /** Registers the block and its block item, and keeps the item for the creative tab. */
    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory,
            BlockBehaviour.Properties props) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** Called from {@code CreateEvenMoreRecipes}: loading the class adds the blocks and items to our registers. */
    public static void init() {}

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS) {
            items.add(item.toStack());
        }
        return items;
    }
}
