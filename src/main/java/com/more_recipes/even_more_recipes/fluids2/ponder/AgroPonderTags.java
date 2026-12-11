package com.more_recipes.even_more_recipes.fluids2.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fluid Expansion II: Agrochemistry and Biorefinery" Ponder tag (title and description are read by
 * {@code tools/gen_ponder_lang.py}: plain string literals). Called from {@code KineticPonderTags.register}: the mod has
 * one Ponder plugin. The tag screen only shows items that have a scene, so listing an id before its scene is written is
 * harmless.
 */
public final class AgroPonderTags {

    public static final ResourceLocation AGRO = KineticPonder.id("fluids2_agro");

    private AgroPonderTags() {}

    /** Every item with an Agrochemistry and Biorefinery scene: add new ones here as well as in {@link AgroPonderScenes}. */
    public static final String[] AGRO_ITEMS = {
        "septic_inlet", "sewage_digester", "compressed_sewage_digester", "parallel_sewage_digester",
        "routed_sewage_digester", "fertigation_manifold",
        "algae_bioreactor", "compressed_algae_bioreactor", "reverse_osmosis_unit", "compressed_reverse_osmosis_unit",
        "hydrolyzer",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(AGRO)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("sewage_digester")), true, false)
            .title("Fluid Expansion II: Agrochemistry and Biorefinery")
            .description("Sewage, Biogas and Digestate, fertigation of a field, and algae grown into oil and Bio Jet Fuel")
            .register();

        var agro = helper.addToTag(AGRO);
        for (String item : AGRO_ITEMS)
            agro.add(KineticPonder.id(item));
    }
}
