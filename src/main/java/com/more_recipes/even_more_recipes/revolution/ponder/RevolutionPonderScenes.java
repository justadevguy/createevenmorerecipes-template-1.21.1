package com.more_recipes.even_more_recipes.revolution.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.revolution.ponder.scenes.RevolutionScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers Ponder scenes for the Industrial Revolution update.
 */
public final class RevolutionPonderScenes {

    private RevolutionPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = RevolutionPonderTags.REVOLUTION;

        helper.forComponents(id("rotary_kiln"), id("rotary_kiln_drum"), id("compressed_rotary_kiln"))
            .addStoryBoard("revolution/rotary_kiln", RevolutionScenes::rotaryKiln, tag);
        helper.forComponents(id("cnc_mill"), id("compressed_cnc_mill"), id("parallel_cnc_mill"),
                id("drafting_table"), id("welding_station"))
            .addStoryBoard("revolution/cnc_mill", RevolutionScenes::cncMill, tag);
        helper.forComponents(id("compound_turbine"), id("turbine_stage"), id("hrsg_boiler"))
            .addStoryBoard("revolution/compound_turbine", RevolutionScenes::compoundTurbine, tag);
        helper.forComponents(id("indexing_table"), id("rolling_mill"), id("cone_crusher"))
            .addStoryBoard("revolution/indexing_table", RevolutionScenes::indexingTable, tag);
    }
}
