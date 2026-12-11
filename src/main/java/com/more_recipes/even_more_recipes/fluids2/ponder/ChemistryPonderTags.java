package com.more_recipes.even_more_recipes.fluids2.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The two Fluid Expansion II tags of the chemistry and hydraulics scenes ({@link ChemistryPonderScenes}). Titles and
 * descriptions are read by {@code tools/gen_ponder_lang.py}, so keep them as plain string literals. Called from
 * {@code KineticPonderTags.register}: the mod has one Ponder plugin. The tag screen only shows items that have a scene.
 */
public final class ChemistryPonderTags {

    public static final ResourceLocation CHEMISTRY = KineticPonder.id("fluids2_chemistry");
    public static final ResourceLocation HYDRAULICS = KineticPonder.id("fluids2_hydraulics");

    private ChemistryPonderTags() {}

    /** Every item with a chemistry scene: add new ones here as well as in {@link ChemistryPonderScenes}. */
    public static final String[] CHEMISTRY_ITEMS = {
        "nitrator", "cold_plate",
        "soul_still", "compressed_soul_still", "mending_bath",
        "pharmacy_reactor", "compressed_pharmacy_reactor", "parallel_pharmacy_reactor", "routed_pharmacy_reactor",
        "bandage", "antidote_vial", "stim_shot", "tonic_flask", "medkit",
        "glass_tube", "neon_tube_white", "neon_tube_krypton", "neon_tube_xenon", "cryo_dewar", "compressed_cryo_dewar",
    };

    /** Every item with a hydraulics scene. */
    public static final String[] HYDRAULICS_ITEMS = {
        "hydraulic_line", "steel_hydraulic_line", "hydraulic_power_unit", "steel_hydraulic_power_unit",
        "hydraulic_motor", "steel_hydraulic_motor", "hydraulic_accumulator", "hydrostatic_press",
        "compressed_hydrostatic_press",
    };

    private static Item icon(String id) {
        return BuiltInRegistries.ITEM.getOptional(KineticPonder.id(id))
            .orElseThrow(() -> new IllegalStateException("no item " + id));
    }

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(CHEMISTRY)
            .addToIndex()
            .item(icon("nitrator"), true, false)
            .title("Fluid Expansion II: Chemistry")
            .description("Cold-fed nitration, soul oil and mending, the pharmacy, and noble gases from cryogenic air")
            .register();

        helper.registerTag(HYDRAULICS)
            .addToIndex()
            .item(icon("hydraulic_power_unit"), true, false)
            .title("Fluid Expansion II: Hydraulics")
            .description("Moving rotation through lines of hydraulic fluid to motors and presses")
            .register();

        var chemistry = helper.addToTag(CHEMISTRY);
        for (String item : CHEMISTRY_ITEMS)
            chemistry.add(KineticPonder.id(item));
        var hydraulics = helper.addToTag(HYDRAULICS);
        for (String item : HYDRAULICS_ITEMS)
            hydraulics.add(KineticPonder.id(item));
    }
}
