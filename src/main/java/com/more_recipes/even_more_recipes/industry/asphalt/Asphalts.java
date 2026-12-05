package com.more_recipes.even_more_recipes.industry.asphalt;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Asphalt: a road surface mixed from gravel, sand and Tar. Stone-like, but its {@code speedFactor} of 1.3 makes
 * whoever walks on it (or a slab or stair of it) 30% faster.
 */
public final class Asphalts {

    /** Walking speed factor of every asphalt block (vanilla's default is 1; soul sand is 0.4, honey 0.4). */
    public static final float SPEED_FACTOR = 1.3f;

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0f, 6.0f).sound(SoundType.STONE)
            .requiresCorrectToolForDrops().speedFactor(SPEED_FACTOR);
    }

    public static final DeferredBlock<Block> ASPHALT = CreateEvenMoreRecipes.BLOCKS.registerBlock("asphalt", Block::new, properties());
    public static final DeferredBlock<SlabBlock> ASPHALT_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock("asphalt_slab",
        SlabBlock::new, properties());
    public static final DeferredBlock<StairBlock> ASPHALT_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock("asphalt_stairs",
        props -> new StairBlock(ASPHALT.get().defaultBlockState(), props), properties());

    public static final DeferredItem<BlockItem> ASPHALT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASPHALT);
    public static final DeferredItem<BlockItem> ASPHALT_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASPHALT_SLAB);
    public static final DeferredItem<BlockItem> ASPHALT_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASPHALT_STAIRS);

    private Asphalts() {}

    /** Called from {@code Industry.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(ASPHALT_ITEM.toStack(), ASPHALT_SLAB_ITEM.toStack(), ASPHALT_STAIRS_ITEM.toStack());
    }
}
