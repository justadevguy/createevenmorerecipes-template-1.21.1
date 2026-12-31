package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.List;

import com.more_recipes.even_more_recipes.util.FoodSet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The six servings of Culinary II chat 5: one dish per {@link Feasts} block. No recipe makes them: an empty-handed right click eats one
 * from the placed Feast, a Dinner Plate takes one as an item. Mirrored by {@code culinary2_table.FEAST_DISHES}; {@code tools/check_food.py}
 * compares both. Every serving is a Feast-tier food (10 hunger or more).
 */
public final class FeastFoods {

    private static final FoodSet FOODS = new FoodSet();

    public static final DeferredItem<Item> SLICED_TURKEY = FOODS.dish("sliced_turkey", 12, 0.8f);
    public static final DeferredItem<Item> POT_ROAST_PLATE = FOODS.dish("pot_roast_plate", 13, 0.8f);
    public static final DeferredItem<Item> PAELLA_PORTION = FOODS.dish("paella_portion", 12, 0.8f);
    public static final DeferredItem<Item> HOT_POT_BOWL = FOODS.dish("hot_pot_bowl", 12, 0.8f);
    public static final DeferredItem<Item> FONDUE_SKEWER = FOODS.dish("fondue_skewer", 10, 0.8f);
    public static final DeferredItem<Item> SUSHI_SAMPLER = FOODS.dish("sushi_sampler", 12, 0.8f);

    private FeastFoods() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return FOODS.tabItems();
    }
}
