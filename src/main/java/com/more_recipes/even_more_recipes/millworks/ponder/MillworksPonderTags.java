package com.more_recipes.even_more_recipes.millworks.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Millworks" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless. Scene
 * groups add their item ids to {@link #ITEMS} under their own comment.
 */
public final class MillworksPonderTags {

    public static final ResourceLocation MILLWORKS = KineticPonder.id("millworks");

    private MillworksPonderTags() {}

    /** Every item with a Millworks scene: add new ones here as well as in {@link MillworksPonderScenes}. */
    public static final String[] ITEMS = {
        // P1 Steam, gas, kitchen, mills, water
        "vertical_boiler",
        "steam_hammer",
        "compressed_steam_hammer",
        "steam_turbine",
        "compressed_steam_turbine",
        "gas_lamp",
        "gas_street_light",
        "gasometer",
        "brazier",
        "coal_bunker",
        "cooking_range",
        "pressure_cooker",
        "rendering_vat",
        "edge_runner_mill",
        "pug_mill",
        "tumbler",
        "water_tower",
        "compressed_water_tower",
        "bilge_pump",

        // P2 Logistics, railway, kinetics, instruments
        "pneumatic_tube", "pneumatic_tube_junction", "pneumatic_tube_endpoint", "air_compressor", "bucket_elevator", "compressed_bucket_elevator", "item_counter",
        "semaphore_signal", "buffer_stop", "railway_crossing_gate", "water_crane", "bronze_shaft_bushing", "scissor_lift", "engine_order_telegraph",

    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(MILLWORKS)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("steam_hammer")), true, false)
            .title("Millworks")
            .description("Steam hammers and turbines, gas lighting, kitchens, mills, water towers, railways and pneumatic tubes in Cast Iron, Bronze and Steel")
            .register();

        var tag = helper.addToTag(MILLWORKS);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
