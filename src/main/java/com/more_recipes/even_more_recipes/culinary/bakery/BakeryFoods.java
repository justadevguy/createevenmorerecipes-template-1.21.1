package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.List;

import com.more_recipes.even_more_recipes.util.FoodSet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The foods and ingredients of Bakery chat 1 (cake slices, batters, sponge layers and toppings). The table is mirrored by
 * {@code tools/culinary/culinary_bakery_table.py} ({@code BAKERY_DISHES}, {@code BAKERY_INGREDIENTS}), which writes the textures, models,
 * lang and the tags {@code culinary_foods} / {@code culinary_ingredients}; {@code tools/check_food.py} compares both. Same rules as
 * {@code Dishes}: plain foods (the Well Fed variety bonus does the rest), plain ingredients, nothing turns food back into an ingredient.
 * The carrot cake's slice is the Brick Oven's existing {@code carrot_cake_slice}, not a new item.
 */
public final class BakeryFoods {

    private static final FoodSet FOODS = new FoodSet();

    // slices of the flavour cakes (BakeryCakes)
    public static final DeferredItem<Item> VANILLA_CAKE_SLICE = FOODS.dish("vanilla_cake_slice", 4, 0.4f);
    public static final DeferredItem<Item> CHOCOLATE_CAKE_SLICE = FOODS.dish("chocolate_cake_slice", 4, 0.4f);
    public static final DeferredItem<Item> RED_VELVET_CAKE_SLICE = FOODS.dish("red_velvet_cake_slice", 4, 0.4f);
    public static final DeferredItem<Item> HONEY_CAKE_SLICE = FOODS.dish("honey_cake_slice", 4, 0.4f);
    public static final DeferredItem<Item> CHEESECAKE_SLICE = FOODS.dish("cheesecake_slice", 4, 0.4f);
    public static final DeferredItem<Item> STRAWBERRY_CAKE_SLICE = FOODS.dish("strawberry_cake_slice", 4, 0.4f);
    public static final DeferredItem<Item> BLACK_FOREST_CAKE_SLICE = FOODS.dish("black_forest_cake_slice", 5, 0.5f);

    // batters (Create Mixer)
    public static final DeferredItem<Item> VANILLA_BATTER = FOODS.ingredient("vanilla_batter");
    public static final DeferredItem<Item> CHOCOLATE_BATTER = FOODS.ingredient("chocolate_batter");
    public static final DeferredItem<Item> CARROT_BATTER = FOODS.ingredient("carrot_batter");
    public static final DeferredItem<Item> RED_VELVET_BATTER = FOODS.ingredient("red_velvet_batter");
    public static final DeferredItem<Item> HONEY_BATTER = FOODS.ingredient("honey_batter");

    // sponge layers (Brick Oven)
    public static final DeferredItem<Item> VANILLA_SPONGE = FOODS.ingredient("vanilla_sponge");
    public static final DeferredItem<Item> CHOCOLATE_SPONGE = FOODS.ingredient("chocolate_sponge");
    public static final DeferredItem<Item> CARROT_SPONGE = FOODS.ingredient("carrot_sponge");
    public static final DeferredItem<Item> RED_VELVET_SPONGE = FOODS.ingredient("red_velvet_sponge");
    public static final DeferredItem<Item> HONEY_SPONGE = FOODS.ingredient("honey_sponge");

    // toppings
    public static final DeferredItem<Item> SPRINKLES = FOODS.ingredient("sprinkles");
    public static final DeferredItem<Item> CANDIED_BERRY = FOODS.ingredient("candied_berry");
    public static final DeferredItem<Item> FONDANT_FLOWER = FOODS.ingredient("fondant_flower");
    public static final DeferredItem<Item> CHOCOLATE_SHAVINGS = FOODS.ingredient("chocolate_shavings");
    public static final DeferredItem<Item> CINNAMON_SUGAR = FOODS.ingredient("cinnamon_sugar");
    public static final DeferredItem<Item> HONEYCOMB_CRUNCH = FOODS.ingredient("honeycomb_crunch");

    private BakeryFoods() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return FOODS.tabItems();
    }
}
