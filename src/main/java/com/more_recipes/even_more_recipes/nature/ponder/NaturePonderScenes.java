package com.more_recipes.even_more_recipes.nature.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.nature.ponder.scenes.NatureScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Nature scenes on the registry ids of the items they explain. Called from {@code KineticPonderScenes.register}
 * (checklist in that class's javadoc): structures are written by {@code tools/ponder/nature.py}, text is read by
 * {@code tools/gen_ponder_lang.py} from {@code nature/ponder}. Scene ids are prefixed {@code nature/}.
 */
public final class NaturePonderScenes {

    private NaturePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation nature = NaturePonderTags.NATURE;
        helper.forComponents(id("crop_harvester"), id("compressed_crop_harvester"), id("crop_planter"),
            id("compressed_crop_planter"), id("tree_planter"), id("cane_cutter"), id("fertilizer_spreader"))
            .addStoryBoard("nature/crop_machines", NatureScenes::cropMachines, nature);
        helper.forComponents(id("seed_sorter"), id("cross_breeder"))
            .addStoryBoard("nature/genetics", NatureScenes::genetics, nature);
        helper.forComponents(id("sawmill"), id("compressed_sawmill"))
            .addStoryBoard("nature/sawmill", NatureScenes::sawmill, nature);
        helper.forComponents(id("apiary"), id("animal_breeder"), id("milker"), id("shearer"), id("egg_collector"))
            .addStoryBoard("nature/animals", NatureScenes::animals, nature);
    }
}
