package com.more_recipes.even_more_recipes.culinary2.world;

import java.util.List;

import com.more_recipes.even_more_recipes.util.FoodSet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The foods and ingredients of Culinary II chat 4 (world cuisines): 6 ingredients (Corn Masa, the tortillas, Taco Shell, Tostada, Nori) and
 * 59 dishes from the Tortilla Press, Tandoor Oven, Sushi Counter, Sandwich Station, Steamer and the Plating Station. Mirrored by
 * {@code culinary2_table.WORLD_DISHES} / {@code WORLD_INGREDIENTS}, which write the textures, models, lang and the shared tags;
 * {@code tools/check_food.py} compares both. Plain foods and ingredients, nothing turns a food back into an ingredient.
 */
public final class WorldFoods {

    private static final FoodSet FOODS = new FoodSet();

    public static final DeferredItem<Item> CORN_MASA = FOODS.ingredient("corn_masa");
    public static final DeferredItem<Item> FLOUR_TORTILLA = FOODS.ingredient("flour_tortilla");
    public static final DeferredItem<Item> CORN_TORTILLA = FOODS.ingredient("corn_tortilla");
    public static final DeferredItem<Item> TACO_SHELL = FOODS.ingredient("taco_shell");
    public static final DeferredItem<Item> TOSTADA = FOODS.ingredient("tostada");
    public static final DeferredItem<Item> NORI = FOODS.ingredient("nori");
    public static final DeferredItem<Item> TORTILLA_CHIPS = FOODS.dish("tortilla_chips", 4, 0.4f);
    public static final DeferredItem<Item> NAAN = FOODS.dish("naan", 5, 0.5f);
    public static final DeferredItem<Item> GARLIC_NAAN = FOODS.dish("garlic_naan", 6, 0.6f);
    public static final DeferredItem<Item> TANDOORI_CHICKEN = FOODS.dish("tandoori_chicken", 9, 0.7f);
    public static final DeferredItem<Item> CHICKEN_TIKKA = FOODS.dish("chicken_tikka", 8, 0.7f);
    public static final DeferredItem<Item> SEEKH_KEBAB = FOODS.dish("seekh_kebab", 8, 0.7f);
    public static final DeferredItem<Item> SHISH_KEBAB = FOODS.dish("shish_kebab", 9, 0.7f);
    public static final DeferredItem<Item> SAMOSA = FOODS.dish("samosa", 6, 0.6f);
    public static final DeferredItem<Item> TANDOORI_FISH = FOODS.dish("tandoori_fish", 8, 0.7f);
    public static final DeferredItem<Item> CUCUMBER_MAKI = FOODS.dish("cucumber_maki", 5, 0.5f);
    public static final DeferredItem<Item> SALMON_MAKI = FOODS.dish("salmon_maki", 6, 0.6f);
    public static final DeferredItem<Item> CALIFORNIA_ROLL = FOODS.dish("california_roll", 7, 0.6f);
    public static final DeferredItem<Item> NIGIRI = FOODS.dish("nigiri", 6, 0.6f);
    public static final DeferredItem<Item> TAMAGO_NIGIRI = FOODS.dish("tamago_nigiri", 5, 0.5f);
    public static final DeferredItem<Item> ONIGIRI = FOODS.dish("onigiri", 5, 0.5f);
    public static final DeferredItem<Item> TEMAKI = FOODS.dish("temaki", 6, 0.6f);
    public static final DeferredItem<Item> INARI_SUSHI = FOODS.dish("inari_sushi", 6, 0.6f);
    public static final DeferredItem<Item> CLUB_SANDWICH = FOODS.dish("club_sandwich", 11, 0.8f);
    public static final DeferredItem<Item> BLT = FOODS.dish("blt", 9, 0.7f);
    public static final DeferredItem<Item> HAM_SANDWICH = FOODS.dish("ham_sandwich", 8, 0.7f);
    public static final DeferredItem<Item> SUB_SANDWICH = FOODS.dish("sub_sandwich", 10, 0.8f);
    public static final DeferredItem<Item> CHEESEBURGER = FOODS.dish("cheeseburger", 12, 0.8f);
    public static final DeferredItem<Item> BACON_BURGER = FOODS.dish("bacon_burger", 13, 0.8f);
    public static final DeferredItem<Item> CHICKEN_SANDWICH = FOODS.dish("chicken_sandwich", 10, 0.8f);
    public static final DeferredItem<Item> REUBEN = FOODS.dish("reuben", 11, 0.8f);
    public static final DeferredItem<Item> BREAKFAST_SANDWICH = FOODS.dish("breakfast_sandwich", 9, 0.7f);
    public static final DeferredItem<Item> PB_AND_J = FOODS.dish("pb_and_j", 7, 0.6f);
    public static final DeferredItem<Item> PORK_BAO = FOODS.dish("pork_bao", 8, 0.7f);
    public static final DeferredItem<Item> VEGGIE_BAO = FOODS.dish("veggie_bao", 7, 0.6f);
    public static final DeferredItem<Item> MANTOU = FOODS.dish("mantou", 5, 0.5f);
    public static final DeferredItem<Item> SIU_MAI = FOODS.dish("siu_mai", 7, 0.7f);
    public static final DeferredItem<Item> RICE_ROLL = FOODS.dish("rice_roll", 7, 0.6f);
    public static final DeferredItem<Item> STEAMED_FISH = FOODS.dish("steamed_fish", 9, 0.7f);
    public static final DeferredItem<Item> STEAMED_EGG = FOODS.dish("steamed_egg", 5, 0.5f);
    public static final DeferredItem<Item> BEEF_TACO = FOODS.dish("beef_taco", 11, 0.8f);
    public static final DeferredItem<Item> FISH_TACO = FOODS.dish("fish_taco", 10, 0.8f);
    public static final DeferredItem<Item> CHICKEN_BURRITO = FOODS.dish("chicken_burrito", 13, 0.8f);
    public static final DeferredItem<Item> VEGGIE_BURRITO = FOODS.dish("veggie_burrito", 11, 0.8f);
    public static final DeferredItem<Item> NACHOS = FOODS.dish("nachos", 10, 0.8f);
    public static final DeferredItem<Item> ENCHILADAS = FOODS.dish("enchiladas", 13, 0.8f);
    public static final DeferredItem<Item> CHICKEN_TOSTADA = FOODS.dish("chicken_tostada", 11, 0.8f);
    public static final DeferredItem<Item> BUTTER_CHICKEN = FOODS.dish("butter_chicken", 14, 0.9f);
    public static final DeferredItem<Item> KEBAB_PLATTER = FOODS.dish("kebab_platter", 14, 0.9f);
    public static final DeferredItem<Item> BIRYANI = FOODS.dish("biryani", 14, 0.9f);
    public static final DeferredItem<Item> TANDOORI_FEAST = FOODS.dish("tandoori_feast", 16, 0.9f);
    public static final DeferredItem<Item> SUSHI_COMBO = FOODS.dish("sushi_combo", 14, 0.9f);
    public static final DeferredItem<Item> CHIRASHI_BOWL = FOODS.dish("chirashi_bowl", 12, 0.8f);
    public static final DeferredItem<Item> POKE_BOWL = FOODS.dish("poke_bowl", 12, 0.8f);
    public static final DeferredItem<Item> BENTO_BOX = FOODS.dish("bento_box", 15, 0.9f);
    public static final DeferredItem<Item> DIM_SUM_BASKET = FOODS.dish("dim_sum_basket", 14, 0.9f);
    public static final DeferredItem<Item> TERIYAKI_BOWL = FOODS.dish("teriyaki_bowl", 13, 0.8f);
    public static final DeferredItem<Item> MAPO_RICE = FOODS.dish("mapo_rice", 12, 0.8f);
    public static final DeferredItem<Item> BBQ_PLATTER = FOODS.dish("bbq_platter", 16, 0.9f);
    public static final DeferredItem<Item> BANGERS_AND_MASH = FOODS.dish("bangers_and_mash", 13, 0.8f);
    public static final DeferredItem<Item> STEAK_FRITES = FOODS.dish("steak_frites", 15, 0.9f);
    public static final DeferredItem<Item> BREAKFAST_PLATTER = FOODS.dish("breakfast_platter", 13, 0.8f);
    public static final DeferredItem<Item> COBB_SALAD = FOODS.dish("cobb_salad", 12, 0.8f);
    public static final DeferredItem<Item> CHILI_CHEESE_FRIES = FOODS.dish("chili_cheese_fries", 12, 0.8f);
    public static final DeferredItem<Item> LOADED_HASH = FOODS.dish("loaded_hash", 12, 0.8f);

    private WorldFoods() {}

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return FOODS.tabItems();
    }
}
