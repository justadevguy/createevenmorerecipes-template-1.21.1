package com.more_recipes.even_more_recipes.culinary.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinaryBakeryScenes;
import com.more_recipes.even_more_recipes.culinary.ponder.scenes.Culinary2DiningScenes;
import com.more_recipes.even_more_recipes.culinary.ponder.scenes.Culinary2FarmScenes;
import com.more_recipes.even_more_recipes.culinary.ponder.scenes.Culinary2KitchenScenes;
import com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinaryBarScenes;
import com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinaryScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Culinary scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (checklist in that class's javadoc): structures are written by
 * {@code tools/ponder/culinary.py} (files {@code ponder/culinary/<name>.nbt}), text is read by
 * {@code tools/gen_ponder_lang.py} from {@code culinary/ponder}. Scene ids are prefixed {@code culinary/}.
 */
public final class CulinaryPonderScenes {

    private CulinaryPonderScenes() {}

    /** The Compressed and Supercompressed twin ids of these plain machines (see {@code CulinaryTwins.STATIONS}). */
    private static List<ResourceLocation> withTwins(String... machines) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (String machine : machines) {
            ids.add(id(machine));
            ids.add(id("compressed_" + machine));
            ids.add(id("supercompressed_" + machine));
        }
        return ids;
    }

    /** Only the twins (the Twins and Pantry scene explains them; the plain machines have their own scene). */
    private static List<ResourceLocation> twinsOnly(String... machines) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (String machine : machines) {
            ids.add(id("compressed_" + machine));
            ids.add(id("supercompressed_" + machine));
        }
        return ids;
    }

    private static List<ResourceLocation> plain(String... ids) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String name : ids)
            list.add(id(name));
        return list;
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = CulinaryPonderTags.CULINARY;
        helper.forComponents(plain("tomato_seeds", "rice", "corn_kernels", "onion", "chili_seeds", "lettuce_seeds", "garlic",
                "cucumber_seeds", "vanilla_cuttings", "peppercorns", "tea_cuttings", "grape_cuttings", "spice_rack"))
            .addStoryBoard("culinary/crops", CulinaryScenes::crops, tag);

        List<ResourceLocation> bakery = withTwins("brick_oven", "noodle_press");
        bakery.add(id("proofing_cabinet"));
        helper.forComponents(bakery)
            .addStoryBoard("culinary/bakery", CulinaryScenes::bakery, tag);

        List<ResourceLocation> fryer = withTwins("deep_fryer");
        fryer.add(id("plating_station"));
        fryer.add(id("dinner_plate"));
        helper.forComponents(fryer)
            .addStoryBoard("culinary/fryer_plating", CulinaryScenes::fryerPlating, tag);

        List<ResourceLocation> sweets = withTwins("confectionery_kettle", "ice_cream_churn");
        sweets.add(id("cheese_cave"));
        helper.forComponents(sweets)
            .addStoryBoard("culinary/sweets_dairy", CulinaryScenes::sweetsDairy, tag);

        helper.forComponents(plain("pickling_crock", "canning_line", "empty_can"))
            .addStoryBoard("culinary/preserves", CulinaryScenes::preserves, tag);

        List<ResourceLocation> syrup = withTwins("syrup_vat");
        syrup.add(id("gulab_jamun_bowl"));
        helper.forComponents(syrup)
            .addStoryBoard("culinary/syrup", CulinaryScenes::syrup, tag);

        List<ResourceLocation> tea = withTwins("tea_press", "coffee_roaster");
        tea.add(id("withering_rack"));
        tea.add(id("espresso_machine"));
        helper.forComponents(tea)
            .addStoryBoard("culinary/tea_coffee", CulinaryBarScenes::teaCoffee, tag);

        helper.forComponents(plain("cocktail_shaker", "soda_fountain"))
            .addStoryBoard("culinary/bar", CulinaryBarScenes::bar, tag);

        helper.forComponents(plain("food_factory_controller", "food_factory_casing"))
            .addStoryBoard("culinary/food_factory", CulinaryBarScenes::foodFactory, tag);

        List<ResourceLocation> twins = twinsOnly("brick_oven", "deep_fryer", "noodle_press", "confectionery_kettle",
            "ice_cream_churn", "tea_press", "coffee_roaster");
        twins.addAll(plain("pantry_cabinet", "food_display_case", "dining_table", "dining_chair", "bar_stool", "bistro_table",
            "plate_setting", "bakery_counter", "market_stall", "striped_awning"));
        helper.forComponents(twins)
            .addStoryBoard("culinary/twins_pantry", CulinaryBarScenes::twinsPantry, tag);

        helper.forComponents(withTwins("decorating_station"))
            .addStoryBoard("culinary/decorating", CulinaryBakeryScenes::decorating, tag);

        helper.forComponents(withTwins("pastry_sheeter", "glazing_rack"))
            .addStoryBoard("culinary/pastry", CulinaryBakeryScenes::pastry, tag);

        helper.forComponents(withTwins("sourdough_crock"))
            .addStoryBoard("culinary/sourdough", CulinaryBakeryScenes::sourdough, tag);

        helper.forComponents(withTwins("cooling_rack", "chocolate_fountain"))
            .addStoryBoard("culinary/chocolatier", CulinaryBakeryScenes::chocolatier, tag);

        helper.forComponents(plain("vanilla_cake", "chocolate_cake", "carrot_cake", "red_velvet_cake", "honey_cake", "cheesecake",
                "strawberry_cake", "black_forest_cake", "wedding_cake", "cake_knife", "cake_stand", "cake_dome"))
            .addStoryBoard("culinary/cakes", CulinaryBakeryScenes::cakes, tag);

        List<ResourceLocation> showpieces = plain("birthday_cake", "cupcake_tower", "gingerbread_house", "pinata");
        for (int digit = 0; digit <= 9; digit++)
            showpieces.add(id("number_candle_" + digit));
        helper.forComponents(showpieces)
            .addStoryBoard("culinary/showpieces", CulinaryBakeryScenes::showpieces, tag);
        registerCulinary2(helper, tag);
    }

    /** The Culinary II scenes (chat 7); every machine, its Compressed and Supercompressed twins and the new blocks have one. */
    private static void registerCulinary2(PonderSceneRegistrationHelper<ResourceLocation> helper, ResourceLocation tag) {
        helper.forComponents(plain("soybeans", "ginger", "sesame_seeds", "bell_pepper_seeds", "eggplant_seeds", "cabbage_seeds",
                "spinach_seeds", "zucchini_seeds", "sweet_potato", "peanuts", "strawberry_cuttings", "blueberry_cuttings",
                "raspberry_cuttings", "basil_cuttings", "mint_cuttings", "rosemary_cuttings", "thyme_cuttings", "large_spice_rack",
                "compost_bin", "produce_crate", "garden_trough", "herb_planter"))
            .addStoryBoard("culinary2/farm", Culinary2FarmScenes::farm, tag);

        helper.forComponents(plain("lemon_sapling", "orange_sapling", "olive_sapling", "peach_sapling", "lemon_leaves", "orange_leaves",
                "olive_leaves", "peach_leaves", "fruit_crate", "orchard_ladder", "picking_basket"))
            .addStoryBoard("culinary2/orchard", Culinary2FarmScenes::orchard, tag);

        helper.forComponents(withTwins("cold_press", "culturing_crock"))
            .addStoryBoard("culinary2/pressing", Culinary2KitchenScenes::pressing, tag);

        helper.forComponents(withTwins("butchers_block", "sausage_stuffer", "bbq_smoker"))
            .addStoryBoard("culinary2/meat", Culinary2KitchenScenes::meat, tag);

        helper.forComponents(withTwins("wok_station", "soup_pot", "griddle"))
            .addStoryBoard("culinary2/wok", Culinary2KitchenScenes::wok, tag);

        helper.forComponents(withTwins("tortilla_press", "tandoor_oven", "steamer", "sushi_counter", "sandwich_station"))
            .addStoryBoard("culinary2/world", Culinary2KitchenScenes::world, tag);

        List<ResourceLocation> feasts = plain("roast_turkey", "pot_roast", "paella_pan", "hot_pot", "fondue_set", "sushi_boat",
            "lunch_box", "thermos", "picnic_basket", "food_journal", "chefs_hat");
        helper.forComponents(feasts)
            .addStoryBoard("culinary2/feasts", Culinary2DiningScenes::feasts, tag);

        helper.forComponents(plain("dairy_cannery_plant_controller", "dairy_plant_casing"))
            .addStoryBoard("culinary2/plant", Culinary2DiningScenes::plant, tag);

        helper.forComponents(plain("dishwasher", "dirty_plate", "refrigerator", "range_hood", "stove", "prep_counter", "hanging_pot_rack"))
            .addStoryBoard("culinary2/dishwasher", Culinary2DiningScenes::dishwasher, tag);

        helper.forComponents(twinsOnly("cold_press", "culturing_crock", "butchers_block", "sausage_stuffer", "bbq_smoker", "wok_station",
                "soup_pot", "griddle", "tortilla_press", "tandoor_oven", "steamer", "sushi_counter", "sandwich_station"))
            .addStoryBoard("culinary2/twins", Culinary2DiningScenes::twins, tag);
    }
}
