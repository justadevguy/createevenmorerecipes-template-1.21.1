package com.more_recipes.even_more_recipes.industry.paraffin;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Paraffin Wax (a Honeycomb-like wax from the Distillation Column) and its storage block, Block of Paraffin.
 */
public final class Paraffin {

    public static final DeferredItem<ParaffinWaxItem> PARAFFIN_WAX = CreateEvenMoreRecipes.ITEMS.registerItem(
        "paraffin_wax",
        ParaffinWaxItem::new,
        new Item.Properties());

    public static final DeferredBlock<Block> PARAFFIN_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerBlock("paraffin_block",
        Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.HONEYCOMB_BLOCK));

    public static final DeferredItem<BlockItem> PARAFFIN_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PARAFFIN_BLOCK);

    private Paraffin() {}

    /** Called from {@code Industry.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(PARAFFIN_WAX.toStack(), PARAFFIN_BLOCK_ITEM.toStack());
    }
}
