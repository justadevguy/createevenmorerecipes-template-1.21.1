package com.more_recipes.even_more_recipes.frontier.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Frontier" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless.
 */
public final class FrontierPonderTags {

    public static final ResourceLocation FRONTIER = KineticPonder.id("frontier");

    private FrontierPonderTags() {}

    /** Every item with a Frontier scene: add new ones here as well as in a scene group. */
    public static final String[] FRONTIER_ITEMS = {
        "andesite_mechanism", "jaw_crusher", "compressed_jaw_crusher", "debarker", "tanning_vat", "bark", "bark_mulch",
        "pottery_kiln", "compressed_pottery_kiln", "horse_gin",
        "copper_kettle", "pot_still", "compressed_pot_still", "irrigation_sprinkler", "storm_collector",
        "galvanizing_vat", "galvanized_iron_sheet", "glassworks", "compressed_glassworks", "brass_lathe",
        "brass_crafting_bench", "galvanized_item_vacuum",
        "galvanized_casing", "galvanized_fluid_tank", "galvanized_mechanical_pump", "galvanized_canister",
        "spent_grain",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FRONTIER)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("andesite_mechanism")), true, false)
            .title("Frontier")
            .description("Andesite, copper, galvanized iron and brass machines that come before the first Bronze")
            .register();

        var frontier = helper.addToTag(FRONTIER);
        for (String item : FRONTIER_ITEMS)
            frontier.add(KineticPonder.id(item));
    }
}
