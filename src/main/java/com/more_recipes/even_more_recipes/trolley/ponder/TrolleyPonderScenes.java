package com.more_recipes.even_more_recipes.trolley.ponder;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Overhead Trolley scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; structures are {@code tools/ponder/trolley.py}
 * ({@code assets/createevenmorerecipes/ponder/trolley/<name>.nbt}), text is read by {@code tools/gen_ponder_lang.py}.
 */
public final class TrolleyPonderScenes {

    private TrolleyPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        com.more_recipes.even_more_recipes.trolley.ponder.scenes.TrolleyScenes.register(helper);
        com.more_recipes.even_more_recipes.trolley.ponder.scenes.TrolleyExpansionScenes.register(helper);
        com.more_recipes.even_more_recipes.trolley.ponder.scenes.TrolleyAutomationScenes.register(helper);
    }
}
