package com.more_recipes.even_more_recipes.fluids2.beertap;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Beverage Tap (Fluid Expansion II X1b). */
public final class BeverageTaps {

    public static final DeferredBlock<BeverageTapBlock> BEVERAGE_TAP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "beverage_tap", BeverageTapBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f, 4f)
            .sound(SoundType.COPPER).noOcclusion());
    public static final DeferredItem<BlockItem> BEVERAGE_TAP_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BEVERAGE_TAP);

    private BeverageTaps() {}

    /** Loading the class registers the block and item. */
    public static void init() {}
}
