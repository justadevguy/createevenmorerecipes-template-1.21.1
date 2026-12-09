package com.more_recipes.even_more_recipes.fluids.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fluid Expansion" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless.
 */
public final class FluidPonderTags {

    public static final ResourceLocation FLUIDS = KineticPonder.id("fluids");

    private FluidPonderTags() {}

    /** Every item with a Fluid Expansion scene: add new ones here as well as in a scene group. */
    public static final String[] FLUID_ITEMS = {
        "pipe_patch", "corroded_pipe", "corroded_tank_plate", "pipe_heater", "cold_plate",
        "seismic_surveyor", "seismic_charge", "wellhead", "pumpjack", "steel_pumpjack", "mud_pump",
        "tree_tap", "fermentation_vat", "compressed_fermentation_vat", "parallel_fermentation_vat",
        "routed_fermentation_vat", "evaporation_pan", "seawater_intake", "settling_tank", "dip_tank",
        "compressed_dip_tank", "parallel_dip_tank", "routed_dip_tank", "vulcanizer", "pyrolysis_retort",
        "compressed_pyrolysis_retort",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FLUIDS)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("pumpjack")), true, false)
            .title("Fluid Expansion")
            .description("Corrosion, oil, brewing, rubber and the chemistry of pipes, tanks and gases")
            .register();

        var fluids = helper.addToTag(FLUIDS);
        for (String item : FLUID_ITEMS)
            fluids.add(KineticPonder.id(item));
    }
}
