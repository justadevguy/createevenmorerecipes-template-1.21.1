package com.more_recipes.even_more_recipes.industry2.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.industry.ponder.IndustryPonderTags;
import com.more_recipes.even_more_recipes.industry2.ponder.scenes.Industry2Scenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Registers the Industry II scenes under the Industry tag. Called from {@code KineticPonderScenes.register}. */
public final class Industry2PonderScenes {

    private Industry2PonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = IndustryPonderTags.INDUSTRY;

        helper.forComponents(id("distillation_side_draw"), id("distillation_pump_around"), id("distillation_packed_bed"),
                id("distillation_reboiler"), id("distillation_controller"))
            .addStoryBoard("column_levels", Industry2Scenes::columnLevels, tag);
        helper.forComponents(id("heat_pipe"), id("heat_manifold"))
            .addStoryBoard("heat_pipes", Industry2Scenes::heatPipes, tag);
        helper.forComponents(id("enchantment_press"))
            .addStoryBoard("enchantment_press", Industry2Scenes::enchantmentPress, tag);
    }
}
