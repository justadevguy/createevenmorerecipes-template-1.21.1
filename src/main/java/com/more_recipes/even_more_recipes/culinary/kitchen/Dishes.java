package com.more_recipes.even_more_recipes.culinary.kitchen;

import java.util.List;

import com.more_recipes.even_more_recipes.util.FoodSet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The foods and kitchen ingredients of Culinary chat 2 (bakery, fryer, noodles, plated meals). The table is mirrored by
 * {@code tools/culinary/culinary_table.py} ({@code DISHES}, {@code INGREDIENTS}), which writes the textures, models,
 * lang and the tags {@code culinary_foods} / {@code culinary_ingredients}; {@code tools/check_food.py} compares both.
 * Dishes are plain foods (nutrition, saturation modifier): the variety bonus of chat 1 does the rest. Ingredients are
 * plain items that only machines and recipes use; nothing turns a dish or an ingredient back into a crop or a seed.
 */
public final class Dishes {

    private static final FoodSet FOODS = new FoodSet();

    // Brick Oven
    public static final DeferredItem<Item> BAGUETTE = FOODS.dish("baguette", 5, 0.6f);
    public static final DeferredItem<Item> CROISSANT = FOODS.dish("croissant", 4, 0.5f);
    public static final DeferredItem<Item> GARLIC_BREAD = FOODS.dish("garlic_bread", 6, 0.7f);
    public static final DeferredItem<Item> CINNAMON_ROLL = FOODS.dish("cinnamon_roll", 6, 0.6f);
    public static final DeferredItem<Item> BERRY_MUFFIN = FOODS.dish("berry_muffin", 5, 0.4f);
    public static final DeferredItem<Item> CHOCOLATE_MUFFIN = FOODS.dish("chocolate_muffin", 6, 0.5f);
    public static final DeferredItem<Item> VANILLA_CUPCAKE = FOODS.dish("vanilla_cupcake", 5, 0.5f);
    public static final DeferredItem<Item> CARROT_CAKE_SLICE = FOODS.dish("carrot_cake_slice", 7, 0.6f);
    public static final DeferredItem<Item> FLATBREAD = FOODS.dish("flatbread", 4, 0.5f);
    public static final DeferredItem<Item> PRETZEL = FOODS.dish("pretzel", 3, 0.4f);
    public static final DeferredItem<Item> CORNBREAD = FOODS.dish("cornbread", 6, 0.6f);
    public static final DeferredItem<Item> PIZZA_MARGHERITA = FOODS.dish("pizza_margherita", 10, 0.8f);
    public static final DeferredItem<Item> MEAT_PIZZA = FOODS.dish("meat_pizza", 12, 0.8f);
    public static final DeferredItem<Item> VEGGIE_PIZZA = FOODS.dish("veggie_pizza", 10, 0.8f);
    public static final DeferredItem<Item> APPLE_PIE = FOODS.dish("apple_pie", 8, 0.7f);
    public static final DeferredItem<Item> BERRY_PIE = FOODS.dish("berry_pie", 8, 0.7f);
    public static final DeferredItem<Item> CHICKEN_POT_PIE = FOODS.dish("chicken_pot_pie", 10, 0.8f);
    // Deep Fryer
    public static final DeferredItem<Item> FRENCH_FRIES = FOODS.dish("french_fries", 5, 0.4f);
    public static final DeferredItem<Item> ONION_RINGS = FOODS.dish("onion_rings", 4, 0.4f);
    public static final DeferredItem<Item> FRIED_CHICKEN = FOODS.dish("fried_chicken", 8, 0.8f);
    public static final DeferredItem<Item> SPICY_FRIED_CHICKEN = FOODS.dish("spicy_fried_chicken", 9, 0.8f);
    public static final DeferredItem<Item> FRIED_FISH = FOODS.dish("fried_fish", 7, 0.7f);
    public static final DeferredItem<Item> TEMPURA_VEGETABLES = FOODS.dish("tempura_vegetables", 5, 0.5f);
    public static final DeferredItem<Item> DOUGHNUT = FOODS.dish("doughnut", 5, 0.5f);
    public static final DeferredItem<Item> CHURRO = FOODS.dish("churro", 5, 0.5f);
    public static final DeferredItem<Item> CORN_FRITTER = FOODS.dish("corn_fritter", 4, 0.4f);
    public static final DeferredItem<Item> SPRING_ROLL = FOODS.dish("spring_roll", 6, 0.5f);
    public static final DeferredItem<Item> GYOZA = FOODS.dish("gyoza", 7, 0.6f);
    // Pressure Cooker
    public static final DeferredItem<Item> PASTA = FOODS.dish("pasta", 4, 0.5f);
    public static final DeferredItem<Item> RAMEN_NOODLES = FOODS.dish("ramen_noodles", 5, 0.5f);
    public static final DeferredItem<Item> RICE_NOODLES = FOODS.dish("rice_noodles", 4, 0.5f);
    public static final DeferredItem<Item> COOKED_RICE = FOODS.dish("cooked_rice", 4, 0.5f);
    public static final DeferredItem<Item> STEAMED_DUMPLING = FOODS.dish("steamed_dumpling", 6, 0.6f);
    // Plating Station
    public static final DeferredItem<Item> SPAGHETTI_BOLOGNESE = FOODS.dish("spaghetti_bolognese", 14, 0.8f);
    public static final DeferredItem<Item> RAMEN_BOWL = FOODS.dish("ramen_bowl", 14, 0.8f);
    public static final DeferredItem<Item> FISH_AND_CHIPS = FOODS.dish("fish_and_chips", 14, 0.8f);
    public static final DeferredItem<Item> BURGER = FOODS.dish("burger", 14, 0.8f);
    public static final DeferredItem<Item> FRIED_RICE = FOODS.dish("fried_rice", 12, 0.8f);
    public static final DeferredItem<Item> SUSHI_PLATTER = FOODS.dish("sushi_platter", 12, 0.8f);
    public static final DeferredItem<Item> CHICKEN_SALAD = FOODS.dish("chicken_salad", 11, 0.7f);
    public static final DeferredItem<Item> GARDEN_SALAD = FOODS.dish("garden_salad", 10, 0.7f);
    public static final DeferredItem<Item> CHICKEN_CURRY = FOODS.dish("chicken_curry", 15, 0.9f);
    public static final DeferredItem<Item> ROAST_DINNER = FOODS.dish("roast_dinner", 16, 0.9f);
    public static final DeferredItem<Item> FULL_BREAKFAST = FOODS.dish("full_breakfast", 14, 0.8f);
    public static final DeferredItem<Item> DUMPLING_PLATTER = FOODS.dish("dumpling_platter", 12, 0.7f);

    // Ingredients
    public static final DeferredItem<Item> RISEN_DOUGH = FOODS.ingredient("risen_dough");
    public static final DeferredItem<Item> SWEET_DOUGH = FOODS.ingredient("sweet_dough");
    public static final DeferredItem<Item> RICH_DOUGH = FOODS.ingredient("rich_dough");
    public static final DeferredItem<Item> CINNAMON_DOUGH = FOODS.ingredient("cinnamon_dough");
    public static final DeferredItem<Item> PIZZA_BASE = FOODS.ingredient("pizza_base");
    public static final DeferredItem<Item> PIE_CRUST = FOODS.ingredient("pie_crust");
    public static final DeferredItem<Item> RAW_PASTA = FOODS.ingredient("raw_pasta");
    public static final DeferredItem<Item> RAW_RAMEN = FOODS.ingredient("raw_ramen");
    public static final DeferredItem<Item> RAW_RICE_NOODLES = FOODS.ingredient("raw_rice_noodles");
    public static final DeferredItem<Item> DUMPLING_WRAPPER = FOODS.ingredient("dumpling_wrapper");
    public static final DeferredItem<Item> TOMATO_SAUCE = FOODS.ingredient("tomato_sauce");
    public static final DeferredItem<Item> DINNER_PLATE = FOODS.ingredient("dinner_plate");

    private Dishes() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return FOODS.tabItems();
    }
}
