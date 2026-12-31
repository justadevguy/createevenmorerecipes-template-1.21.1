package com.more_recipes.even_more_recipes.culinary2.farm;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The staples of Culinary II chat 1 (plain ingredients): Soy Flour and Sweet Potato Flour (Millstone), Peanut Butter and Tahini
 * (Mixer). Mirrored by {@code culinary2_table.INGREDIENTS2}; they join the tag {@code culinary_ingredients}. The foods of later
 * chats get {@code dish(...)} rows here, mirrored by {@code DISHES2}.
 */
public final class FarmFoods {

    private static final List<DeferredItem<Item>> INGREDIENT_ITEMS = new ArrayList<>();

    public static final DeferredItem<Item> SOY_FLOUR = ingredient("soy_flour");
    public static final DeferredItem<Item> SWEET_POTATO_FLOUR = ingredient("sweet_potato_flour");
    public static final DeferredItem<Item> PEANUT_BUTTER = ingredient("peanut_butter");
    public static final DeferredItem<Item> TAHINI = ingredient("tahini");

    private FarmFoods() {}

    private static DeferredItem<Item> ingredient(String id) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
        INGREDIENT_ITEMS.add(item);
        return item;
    }

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<Item> item : INGREDIENT_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
