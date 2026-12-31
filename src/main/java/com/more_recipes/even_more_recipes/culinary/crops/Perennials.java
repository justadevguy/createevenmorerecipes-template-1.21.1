package com.more_recipes.even_more_recipes.culinary.crops;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The two multi-harvest plants (Culinary chat 1): the Tea Bush (Tea Leaves, the base of every tea) and the Grape Trellis
 * (Grapes, eaten or pressed into juice and wine). Both bear again after every picking. The Coffee Bush is Fluid Expansion II's
 * ({@code fluids2/coffee}) and is not rebuilt here.
 */
public final class Perennials {

    private static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH);

    public static final DeferredItem<Item> TEA_LEAVES = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("tea_leaves");
    public static final DeferredBlock<PerennialBlock> TEA_BUSH = CreateEvenMoreRecipes.BLOCKS.registerBlock("tea_bush",
        p -> new PerennialBlock(p, TEA_LEAVES, Perennials::teaCuttings), PROPERTIES);
    public static final DeferredItem<Item> TEA_CUTTINGS = CreateEvenMoreRecipes.ITEMS.registerItem("tea_cuttings",
        p -> new ItemNameBlockItem(TEA_BUSH.get(), p));

    public static final DeferredItem<Item> GRAPES = CreateEvenMoreRecipes.ITEMS.registerItem("grapes", Item::new,
        new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build()));
    public static final DeferredBlock<PerennialBlock> GRAPE_TRELLIS = CreateEvenMoreRecipes.BLOCKS.registerBlock("grape_trellis",
        p -> new PerennialBlock(p, GRAPES, Perennials::grapeCuttings), PROPERTIES);
    public static final DeferredItem<Item> GRAPE_CUTTINGS = CreateEvenMoreRecipes.ITEMS.registerItem("grape_cuttings",
        p -> new ItemNameBlockItem(GRAPE_TRELLIS.get(), p));

    public static final DeferredItem<Item> CARDAMOM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cardamom");
    public static final DeferredBlock<PerennialBlock> CARDAMOM_BUSH = CreateEvenMoreRecipes.BLOCKS.registerBlock("cardamom_bush",
        p -> new PerennialBlock(p, CARDAMOM, Perennials::cardamomCuttings), PROPERTIES);
    public static final DeferredItem<Item> CARDAMOM_CUTTINGS = CreateEvenMoreRecipes.ITEMS.registerItem("cardamom_cuttings",
        p -> new ItemNameBlockItem(CARDAMOM_BUSH.get(), p));

    private Perennials() {}

    private static Item teaCuttings() {
        return TEA_CUTTINGS.get();
    }

    private static Item grapeCuttings() {
        return GRAPE_CUTTINGS.get();
    }

    private static Item cardamomCuttings() {
        return CARDAMOM_CUTTINGS.get();
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(TEA_CUTTINGS.toStack(), GRAPE_CUTTINGS.toStack(), CARDAMOM_CUTTINGS.toStack(), TEA_LEAVES.toStack(), GRAPES.toStack(),
            CARDAMOM.toStack());
    }
}
