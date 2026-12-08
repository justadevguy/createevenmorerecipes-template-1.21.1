package com.more_recipes.even_more_recipes.industry.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.industry.ponder.scenes.IndustryScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Industry scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/gen_ponder_structures.py}, text read by {@code tools/gen_ponder_lang.py} from this package too).
 */
public final class IndustryPonderScenes {

    private IndustryPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = IndustryPonderTags.INDUSTRY;

        helper.forComponents(id("steel_crucible"), id("compressed_steel_crucible"), id("heat_exchanger"))
            .addStoryBoard("steel_crucible", IndustryScenes::steelCrucible, tag);
        helper.forComponents(id("distillation_column"), id("distillation_segment"), id("flare_stack"))
            .addStoryBoard("distillation_column", IndustryScenes::distillationColumn, tag);
        helper.forComponents(id("distillation_condenser"), id("distillation_valve"),
                id("compressed_distillation_column"), id("compressed_distillation_segment"))
            .addStoryBoard("distillation_advanced", IndustryScenes::distillationAdvanced, tag);
        helper.forComponents(id("cryo_chiller"), id("compressed_cryo_chiller"), id("red_hot_steel_sheet"), id("hardened_steel_sheet"))
            .addStoryBoard("hardened_steel", IndustryScenes::hardenedSteel, tag);
        helper.forComponents(id("salvager"), id("compressed_salvager"), id("enchantment_extractor"))
            .addStoryBoard("salvager_extractor", IndustryScenes::salvager, tag);
        helper.forComponents(id("pressure_forge"), id("mechanism_fabricator"))
            .addStoryBoard("pressure_forge", IndustryScenes::pressureForge, tag);
    }
}
