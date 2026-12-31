package com.more_recipes.even_more_recipes.culinary.larder;

import java.util.List;

import com.more_recipes.even_more_recipes.util.FoodSet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The foods and ingredients of Culinary chat 3 (sweets, ice creams, aged cheeses and cured meats, pickles, cans and jams). The table is
 * mirrored by {@code tools/culinary/culinary_table.py} ({@code LARDER_DISHES}, {@code LARDER_INGREDIENTS}), which writes the textures,
 * models, lang and the tags {@code culinary_foods} / {@code culinary_ingredients}; {@code tools/check_food.py} compares both. Same rules
 * as {@code Dishes}: plain foods (the variety bonus of chat 1 does the rest), plain ingredients, nothing turns food back into an ingredient.
 */
public final class LarderFoods {

    private static final FoodSet FOODS = new FoodSet();

    // Confectionery Kettle
    public static final DeferredItem<Item> CHOCOLATE_BAR = FOODS.dish("chocolate_bar", 4, 0.4f);
    public static final DeferredItem<Item> WHITE_CHOCOLATE_BAR = FOODS.dish("white_chocolate_bar", 4, 0.4f);
    public static final DeferredItem<Item> HARD_CANDY = FOODS.dish("hard_candy", 2, 0.2f);
    public static final DeferredItem<Item> LOLLIPOP = FOODS.dish("lollipop", 3, 0.2f);
    public static final DeferredItem<Item> TOFFEE = FOODS.dish("toffee", 4, 0.3f);
    public static final DeferredItem<Item> CARAMEL_APPLE = FOODS.dish("caramel_apple", 6, 0.5f);
    public static final DeferredItem<Item> FUDGE = FOODS.dish("fudge", 5, 0.4f);
    public static final DeferredItem<Item> CHOCOLATE_TRUFFLE = FOODS.dish("chocolate_truffle", 4, 0.5f);
    public static final DeferredItem<Item> MARSHMALLOW = FOODS.dish("marshmallow", 3, 0.2f);
    public static final DeferredItem<Item> GUMMY_BEARS = FOODS.dish("gummy_bears", 4, 0.3f);

    // Ice Cream Churn
    public static final DeferredItem<Item> VANILLA_ICE_CREAM = FOODS.dish("vanilla_ice_cream", 5, 0.5f);
    public static final DeferredItem<Item> CHOCOLATE_ICE_CREAM = FOODS.dish("chocolate_ice_cream", 6, 0.5f);
    public static final DeferredItem<Item> BERRY_ICE_CREAM = FOODS.dish("berry_ice_cream", 5, 0.5f);
    public static final DeferredItem<Item> CARAMEL_ICE_CREAM = FOODS.dish("caramel_ice_cream", 6, 0.5f);
    public static final DeferredItem<Item> HONEY_ICE_CREAM = FOODS.dish("honey_ice_cream", 6, 0.5f);
    public static final DeferredItem<Item> POPSICLE = FOODS.dish("popsicle", 3, 0.3f);
    public static final DeferredItem<Item> SORBET = FOODS.dish("sorbet", 4, 0.4f);

    // Cheese Cave
    public static final DeferredItem<Item> AGED_CHEDDAR = FOODS.dish("aged_cheddar", 5, 0.6f);
    public static final DeferredItem<Item> GOUDA = FOODS.dish("gouda", 5, 0.6f);
    public static final DeferredItem<Item> BLUE_CHEESE = FOODS.dish("blue_cheese", 5, 0.5f);
    public static final DeferredItem<Item> GARLIC_HERB_CHEESE = FOODS.dish("garlic_herb_cheese", 5, 0.6f);
    public static final DeferredItem<Item> PEPPER_JACK = FOODS.dish("pepper_jack", 5, 0.6f);
    public static final DeferredItem<Item> SALAMI = FOODS.dish("salami", 7, 0.8f);
    public static final DeferredItem<Item> CURED_HAM = FOODS.dish("cured_ham", 7, 0.8f);

    // Pickling Crock
    public static final DeferredItem<Item> PICKLES = FOODS.dish("pickles", 3, 0.3f);
    public static final DeferredItem<Item> KIMCHI = FOODS.dish("kimchi", 4, 0.4f);
    public static final DeferredItem<Item> SAUERKRAUT = FOODS.dish("sauerkraut", 3, 0.3f);
    public static final DeferredItem<Item> PICKLED_ONIONS = FOODS.dish("pickled_onions", 3, 0.3f);
    public static final DeferredItem<Item> PICKLED_PEPPERS = FOODS.dish("pickled_peppers", 3, 0.3f);
    public static final DeferredItem<Item> PICKLED_CARROTS = FOODS.dish("pickled_carrots", 3, 0.3f);
    public static final DeferredItem<Item> PICKLED_HERRING = FOODS.dish("pickled_herring", 6, 0.7f);

    // Canning Line
    public static final DeferredItem<Item> CANNED_TOMATOES = FOODS.dish("canned_tomatoes", 4, 0.5f);
    public static final DeferredItem<Item> CANNED_CORN = FOODS.dish("canned_corn", 4, 0.5f);
    public static final DeferredItem<Item> CANNED_FISH = FOODS.dish("canned_fish", 6, 0.7f);
    public static final DeferredItem<Item> CANNED_TOMATO_SOUP = FOODS.dish("canned_tomato_soup", 6, 0.6f);
    public static final DeferredItem<Item> CANNED_CHILI = FOODS.dish("canned_chili", 8, 0.7f);
    public static final DeferredItem<Item> CANNED_FRUIT = FOODS.dish("canned_fruit", 5, 0.5f);

    // ingredients
    public static final DeferredItem<Item> CARAMEL = FOODS.ingredient("caramel");
    public static final DeferredItem<Item> BERRY_JAM = FOODS.ingredient("berry_jam");
    public static final DeferredItem<Item> GRAPE_JELLY = FOODS.ingredient("grape_jelly");
    public static final DeferredItem<Item> APPLE_JAM = FOODS.ingredient("apple_jam");
    public static final DeferredItem<Item> EMPTY_CAN = FOODS.ingredient("empty_can");

    private LarderFoods() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return FOODS.tabItems();
    }
}
