package com.more_recipes.even_more_recipes.quartz.ponder;

import com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Quartz update's growth and heat / light scenes (Q16c) on the registry ids of the items they explain.
 * Called from {@code KineticPonderScenes.register} (one line, like Lubrication's). Scene ids are
 * {@code quartz_growth_<name>} and their structures {@code assets/createevenmorerecipes/ponder/quartz_growth_<name>.nbt},
 * written by {@code tools/ponder/quartz_growth.py}; the text is read by {@code tools/gen_ponder_lang.py} from the scene
 * sources.
 */
public final class QuartzPonderScenes {

    private QuartzPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        QuartzGrowthScenes.register(helper);
    }
}
