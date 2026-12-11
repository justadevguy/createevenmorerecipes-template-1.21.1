package com.more_recipes.even_more_recipes.fluids2.coffee;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder of the coffee crop (Fluid Expansion II X1b): the Coffee Bush block, Coffee Cherries (its seed and its harvest) and
 * Coffee Beans (cherries roasted on a campfire or in a smoker; the Brewing Kettle makes Coffee from them).
 */
public final class Coffee {

    public static final DeferredBlock<CoffeeBushBlock> COFFEE_BUSH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "coffee_bush", CoffeeBushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BEETROOTS));
    public static final DeferredItem<Item> COFFEE_CHERRIES = CreateEvenMoreRecipes.ITEMS.registerItem(
        "coffee_cherries", props -> new ItemNameBlockItem(COFFEE_BUSH.get(), props));
    public static final DeferredItem<Item> COFFEE_BEANS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("coffee_beans");

    private Coffee() {}

    /** Loading the class registers the block and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(COFFEE_CHERRIES.toStack(), COFFEE_BEANS.toStack());
    }
}
