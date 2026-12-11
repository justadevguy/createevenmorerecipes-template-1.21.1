package com.more_recipes.even_more_recipes.fluids2.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fluid Expansion II: Brewery and Finishes" Ponder tag (title and description are read by
 * {@code tools/gen_ponder_lang.py}: plain string literals). Called from {@code KineticPonderTags.register}: the mod has
 * one Ponder plugin. The tag screen only shows items that have a scene, so listing an id before its scene is written is
 * harmless.
 */
public final class BreweryPonderTags {

    public static final ResourceLocation BREWERY = KineticPonder.id("fluids2_brewery");

    private BreweryPonderTags() {}

    /** Every item with a Brewery and Finishes scene: add new ones here as well as in {@link BreweryPonderScenes}. */
    public static final String[] BREWERY_ITEMS = {
        "brewing_kettle", "compressed_brewing_kettle", "parallel_brewing_kettle", "routed_brewing_kettle",
        "oak_cask", "spruce_cask", "dark_oak_cask", "cherry_cask", "acacia_cask", "large_cask", "beverage_tap",
        "juice_press", "compressed_juice_press", "carbonator",
        "injection_molder", "compressed_injection_molder", "parallel_injection_molder", "routed_injection_molder",
        "fiberglass_layup_table", "spray_painter",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(BREWERY)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("brewing_kettle")), true, false)
            .title("Fluid Expansion II: Brewery and Finishes")
            .description("Brewing, aging and serving drinks, juice and soda, moulded plastic and fiberglass, and spray painting")
            .register();

        var brewery = helper.addToTag(BREWERY);
        for (String item : BREWERY_ITEMS)
            brewery.add(KineticPonder.id(item));
    }
}
