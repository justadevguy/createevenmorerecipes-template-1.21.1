package com.more_recipes.even_more_recipes.culinary.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Culinary" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals).
 * Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin. The tag screen only shows items that have a
 * scene, so listing an id before its scene is written is harmless.
 */
public final class CulinaryPonderTags {

    public static final ResourceLocation CULINARY = KineticPonder.id("culinary");

    private CulinaryPonderTags() {}

    /** Every item with a Culinary scene: add new ones here as well as in {@link CulinaryPonderScenes}. */
    public static final String[] CULINARY_ITEMS = {
        // crops, tea and grapes, spices
        "tomato_seeds", "rice", "corn_kernels", "onion", "chili_seeds", "lettuce_seeds", "garlic", "cucumber_seeds",
        "vanilla_cuttings", "peppercorns", "tea_cuttings", "grape_cuttings", "cardamom_cuttings", "spice_rack",
        // kitchen
        "proofing_cabinet", "brick_oven", "noodle_press", "deep_fryer", "plating_station", "dinner_plate",
        // larder
        "confectionery_kettle", "ice_cream_churn", "cheese_cave", "pickling_crock", "canning_line", "empty_can",
        "syrup_vat", "gulab_jamun_bowl", "compressed_syrup_vat", "supercompressed_syrup_vat",
        "cocoa_conche", "tempering_table", "chocolate_moulder", "compressed_cocoa_conche", "compressed_tempering_table",
        "compressed_chocolate_moulder", "supercompressed_cocoa_conche", "supercompressed_tempering_table",
        "supercompressed_chocolate_moulder",
        "enrober", "compressed_enrober", "supercompressed_enrober",
        "gelato_freezer", "compressed_gelato_freezer", "supercompressed_gelato_freezer", "soft_serve_machine", "compressed_soft_serve_machine", "supercompressed_soft_serve_machine", "cone_iron", "compressed_cone_iron", "supercompressed_cone_iron", "ice_shaver", "compressed_ice_shaver", "supercompressed_ice_shaver",
        "waffle_iron", "compressed_waffle_iron", "supercompressed_waffle_iron", "crepe_griddle", "compressed_crepe_griddle", "supercompressed_crepe_griddle", "mochi_mortar", "compressed_mochi_mortar", "supercompressed_mochi_mortar",
        "custard_pot", "compressed_custard_pot", "supercompressed_custard_pot", "cotton_candy_spinner", "compressed_cotton_candy_spinner", "supercompressed_cotton_candy_spinner", "taffy_puller", "compressed_taffy_puller", "supercompressed_taffy_puller", "rock_candy_crystallizer", "compressed_rock_candy_crystallizer", "supercompressed_rock_candy_crystallizer", "jawbreaker_drum", "compressed_jawbreaker_drum", "supercompressed_jawbreaker_drum",
        // drinks
        "withering_rack", "tea_press", "coffee_roaster", "espresso_machine", "cocktail_shaker", "soda_fountain",
        // bakery (scenes in CulinaryBakeryScenes)
        "decorating_station", "pastry_sheeter", "glazing_rack", "sourdough_crock", "cooling_rack", "chocolate_fountain",
        // Culinary II (scenes in `culinary2/`)
        "cold_press", "culturing_crock", "butchers_block", "sausage_stuffer", "bbq_smoker", "wok_station", "soup_pot", "griddle",
        "tortilla_press", "tandoor_oven", "sushi_counter", "sandwich_station", "steamer",
        // the factory, the twins, the pantry and the decor
        "food_factory_controller", "food_factory_casing",
        "compressed_brick_oven", "compressed_deep_fryer", "compressed_noodle_press", "compressed_confectionery_kettle",
        "compressed_ice_cream_churn", "compressed_tea_press", "compressed_coffee_roaster",
        "supercompressed_brick_oven", "supercompressed_deep_fryer", "supercompressed_noodle_press",
        "supercompressed_confectionery_kettle", "supercompressed_ice_cream_churn", "supercompressed_tea_press",
        "supercompressed_coffee_roaster",
        // Culinary II chat 6 (scenes in `culinary2/`)
        "compressed_cold_press", "compressed_culturing_crock", "compressed_butchers_block", "compressed_sausage_stuffer",
        "compressed_bbq_smoker", "compressed_wok_station", "compressed_soup_pot", "compressed_griddle",
        "compressed_tortilla_press", "compressed_tandoor_oven", "compressed_sushi_counter", "compressed_sandwich_station",
        "compressed_steamer",
        "supercompressed_cold_press", "supercompressed_culturing_crock", "supercompressed_butchers_block",
        "supercompressed_sausage_stuffer", "supercompressed_bbq_smoker", "supercompressed_wok_station",
        "supercompressed_soup_pot", "supercompressed_griddle", "supercompressed_tortilla_press", "supercompressed_tandoor_oven",
        "supercompressed_sushi_counter", "supercompressed_sandwich_station", "supercompressed_steamer",
        // Bakery chat 5 (scenes in CulinaryBakeryScenes)
        "compressed_decorating_station", "compressed_pastry_sheeter", "compressed_glazing_rack",
        "compressed_sourdough_crock", "compressed_cooling_rack", "compressed_chocolate_fountain",
        "supercompressed_decorating_station", "supercompressed_pastry_sheeter", "supercompressed_glazing_rack",
        "supercompressed_sourdough_crock", "supercompressed_cooling_rack", "supercompressed_chocolate_fountain",
        // Bakery chat 6: the cakes and showpieces of the cake scenes
        "vanilla_cake", "chocolate_cake", "carrot_cake", "red_velvet_cake", "honey_cake", "cheesecake", "strawberry_cake",
        "black_forest_cake", "wedding_cake", "cake_knife", "cake_stand", "cake_dome", "birthday_cake", "cupcake_tower",
        "gingerbread_house", "pinata",
        "number_candle_0", "number_candle_1", "number_candle_2", "number_candle_3", "number_candle_4", "number_candle_5",
        "number_candle_6", "number_candle_7", "number_candle_8", "number_candle_9",
        "dairy_cannery_plant_controller", "dairy_plant_casing",
        "dishwasher", "dirty_plate", "refrigerator", "range_hood", "stove", "prep_counter", "hanging_pot_rack",
        "pantry_cabinet", "food_display_case",
        "dining_table", "dining_chair", "bar_stool", "bistro_table", "plate_setting", "bakery_counter", "market_stall",
        "striped_awning",
        // Culinary II chat 7: the farm, the orchard, the feasts and the packed food
        "soybeans", "ginger", "sesame_seeds", "bell_pepper_seeds", "eggplant_seeds", "cabbage_seeds", "spinach_seeds",
        "zucchini_seeds", "sweet_potato", "peanuts", "strawberry_cuttings", "blueberry_cuttings", "raspberry_cuttings",
        "basil_cuttings", "mint_cuttings", "rosemary_cuttings", "thyme_cuttings", "large_spice_rack", "compost_bin",
        "produce_crate", "garden_trough", "herb_planter",
        "lemon_sapling", "orange_sapling", "olive_sapling", "peach_sapling", "lemon_leaves", "orange_leaves", "olive_leaves",
        "peach_leaves", "fruit_crate", "orchard_ladder", "picking_basket",
        "roast_turkey", "pot_roast", "paella_pan", "hot_pot", "fondue_set", "sushi_boat", "lunch_box", "thermos", "picnic_basket",
        "food_journal", "chefs_hat",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(CULINARY)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("brick_oven")), true, false)
            .title("Culinary")
            .description("Growing crops and fruit trees, baking, frying, sweets, cheese, preserves, tea, coffee, cocktails, world cuisines, feasts and bulk cooking in the Food Factory and the Dairy and Cannery Plant")
            .register();

        var culinary = helper.addToTag(CULINARY);
        for (String item : CULINARY_ITEMS)
            culinary.add(KineticPonder.id(item));
    }
}
