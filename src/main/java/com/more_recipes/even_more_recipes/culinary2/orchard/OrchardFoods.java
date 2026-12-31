package com.more_recipes.even_more_recipes.culinary2.orchard;

import java.util.List;

import com.more_recipes.even_more_recipes.util.FoodSet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The foods and ingredients of Culinary II chat 2 (orchard, pressing and culturing): 30 dishes made on the existing stations and the two
 * new ones, and 11 ingredients (tofu, tempeh, miso, soy sauce, rice vinegar, zest, jams, preserved lemon, pesto, vinaigrette). Mirrored by
 * {@code culinary2_table.ORCHARD_DISHES} / {@code ORCHARD_INGREDIENTS}, which write the textures, models, lang and the shared tags;
 * {@code tools/check_food.py} compares both. Plain foods and ingredients, nothing turns a food back into an ingredient.
 */
public final class OrchardFoods {

    private static final FoodSet FOODS = new FoodSet();

    public static final DeferredItem<Item> TOFU = FOODS.ingredient("tofu");
    public static final DeferredItem<Item> TEMPEH = FOODS.ingredient("tempeh");
    public static final DeferredItem<Item> MISO = FOODS.ingredient("miso");
    public static final DeferredItem<Item> SOY_SAUCE = FOODS.ingredient("soy_sauce");
    public static final DeferredItem<Item> RICE_VINEGAR = FOODS.ingredient("rice_vinegar");
    public static final DeferredItem<Item> CITRUS_ZEST = FOODS.ingredient("citrus_zest");
    public static final DeferredItem<Item> ORANGE_MARMALADE = FOODS.ingredient("orange_marmalade");
    public static final DeferredItem<Item> PEACH_JAM = FOODS.ingredient("peach_jam");
    public static final DeferredItem<Item> PRESERVED_LEMON = FOODS.ingredient("preserved_lemon");
    public static final DeferredItem<Item> PESTO = FOODS.ingredient("pesto");
    public static final DeferredItem<Item> VINAIGRETTE = FOODS.ingredient("vinaigrette");

    public static final DeferredItem<Item> CANDIED_CITRUS = FOODS.dish("candied_citrus", 3, 0.3f);
    public static final DeferredItem<Item> LEMON_CURD = FOODS.dish("lemon_curd", 4, 0.4f);
    public static final DeferredItem<Item> LEMON_SORBET = FOODS.dish("lemon_sorbet", 4, 0.4f);
    public static final DeferredItem<Item> ORANGE_SORBET = FOODS.dish("orange_sorbet", 4, 0.4f);
    public static final DeferredItem<Item> PEACH_ICE_CREAM = FOODS.dish("peach_ice_cream", 6, 0.5f);
    public static final DeferredItem<Item> PICKLED_OLIVES = FOODS.dish("pickled_olives", 3, 0.3f);
    public static final DeferredItem<Item> PICKLED_GINGER = FOODS.dish("pickled_ginger", 3, 0.3f);
    public static final DeferredItem<Item> CANNED_PEACHES = FOODS.dish("canned_peaches", 5, 0.5f);
    public static final DeferredItem<Item> OLIVE_PIZZA = FOODS.dish("olive_pizza", 8, 0.7f);
    public static final DeferredItem<Item> NATTO = FOODS.dish("natto", 4, 0.4f);
    public static final DeferredItem<Item> SWEET_POTATO_FRIES = FOODS.dish("sweet_potato_fries", 5, 0.5f);
    public static final DeferredItem<Item> ZUCCHINI_FRITTERS = FOODS.dish("zucchini_fritters", 5, 0.5f);
    public static final DeferredItem<Item> FRIED_TOFU = FOODS.dish("fried_tofu", 5, 0.5f);
    public static final DeferredItem<Item> RAISINS = FOODS.dish("raisins", 3, 0.3f);
    public static final DeferredItem<Item> DRIED_CITRUS_WHEELS = FOODS.dish("dried_citrus_wheels", 3, 0.3f);
    public static final DeferredItem<Item> DRIED_PEACHES = FOODS.dish("dried_peaches", 3, 0.3f);
    public static final DeferredItem<Item> FRUIT_LEATHER = FOODS.dish("fruit_leather", 4, 0.4f);
    public static final DeferredItem<Item> TOFU_SCRAMBLE = FOODS.dish("tofu_scramble", 10, 0.7f);
    public static final DeferredItem<Item> EGGPLANT_PARMESAN = FOODS.dish("eggplant_parmesan", 12, 0.8f);
    public static final DeferredItem<Item> STUFFED_PEPPERS = FOODS.dish("stuffed_peppers", 11, 0.8f);
    public static final DeferredItem<Item> GREEK_SALAD = FOODS.dish("greek_salad", 10, 0.7f);
    public static final DeferredItem<Item> LEMON_HERB_CHICKEN = FOODS.dish("lemon_herb_chicken", 13, 0.8f);
    public static final DeferredItem<Item> ORANGE_GLAZED_SALMON = FOODS.dish("orange_glazed_salmon", 13, 0.8f);
    public static final DeferredItem<Item> CANDIED_YAMS = FOODS.dish("candied_yams", 10, 0.7f);
    public static final DeferredItem<Item> CABBAGE_ROLLS = FOODS.dish("cabbage_rolls", 11, 0.7f);
    public static final DeferredItem<Item> MISO_GLAZED_TOFU = FOODS.dish("miso_glazed_tofu", 11, 0.7f);
    public static final DeferredItem<Item> PEANUT_NOODLES = FOODS.dish("peanut_noodles", 12, 0.8f);
    public static final DeferredItem<Item> PESTO_PASTA = FOODS.dish("pesto_pasta", 12, 0.8f);
    public static final DeferredItem<Item> TEMPEH_RICE_BOWL = FOODS.dish("tempeh_rice_bowl", 12, 0.8f);

    private OrchardFoods() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return FOODS.tabItems();
    }
}
