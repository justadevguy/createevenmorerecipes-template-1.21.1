package com.more_recipes.even_more_recipes.nature.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Nature" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals).
 * Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin. The tag screen only shows items that have a
 * scene, so listing an id before its scene is written is harmless.
 */
public final class NaturePonderTags {

    public static final ResourceLocation NATURE = KineticPonder.id("nature");

    private NaturePonderTags() {}

    /** Every item with a Nature scene: add new ones here as well as in a scene. */
    public static final String[] NATURE_ITEMS = {
        "crop_harvester", "compressed_crop_harvester", "crop_planter", "compressed_crop_planter", "tree_planter",
        "cane_cutter", "fertilizer_spreader", "irrigation_pump", "animal_breeder", "milker", "shearer", "egg_collector",
        "apiary", "seed_sorter", "cross_breeder", "sawmill", "compressed_sawmill", "mushroom_cellar", "kelp_tank",
        "nutrient_pack", "guano",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(NATURE)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("crop_harvester")), true, false)
            .title("Nature")
            .description("Farming machines, fertilizers, animals, bees, timber and crop genetics")
            .register();

        var nature = helper.addToTag(NATURE);
        for (String item : NATURE_ITEMS)
            nature.add(KineticPonder.id(item));
    }
}
