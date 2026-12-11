package com.more_recipes.even_more_recipes.revolution.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.revolution.RevolutionItems;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Industrial Revolution" Ponder tag.
 */
public final class RevolutionPonderTags {

    public static final ResourceLocation REVOLUTION = KineticPonder.id("revolution");

    private RevolutionPonderTags() {}

    public static final String[] REVOLUTION_ITEMS = {
        "cone_crusher", "vibratory_classifier", "indexing_table", "rolling_mill",
        "economizer", "steam_condenser", "batch_counter",
        "rotary_kiln", "rotary_kiln_drum", "ball_mill", "filter_press",
        "hydraulic_hammer", "parts_tumbler", "producer_gasifier", "cam_sequencer",
        "continuous_caster", "cnc_mill", "plasma_cutter", "welding_station",
        "compound_turbine", "turbine_stage", "hrsg_boiler", "induction_furnace",
        "baghouse", "industrial_plc", "optical_scanner", "drafting_table"
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(REVOLUTION)
            .addToIndex()
            .item(RevolutionItems.INDUSTRIAL_MECHANISM.get(), true, false)
            .title("Industrial Revolution")
            .description("Bronze through Steel continuous processing, automated manufacturing, steam recovery and factory control")
            .register();

        var tag = helper.addToTag(REVOLUTION);
        for (String item : REVOLUTION_ITEMS) {
            tag.add(KineticPonder.id(item));
        }
    }
}
