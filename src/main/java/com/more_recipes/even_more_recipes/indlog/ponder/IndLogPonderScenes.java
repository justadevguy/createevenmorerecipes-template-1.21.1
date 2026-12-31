package com.more_recipes.even_more_recipes.indlog.ponder;

import com.more_recipes.even_more_recipes.indlog.ponder.scenes.IndLogScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Industrial Logistics scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; structures are {@code tools/ponder/indlog.py}
 * ({@code assets/createevenmorerecipes/ponder/indlog/<name>.nbt}), text is read by {@code tools/gen_ponder_lang.py}.
 */
public final class IndLogPonderScenes {

    private IndLogPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        IndLogScenes.register(helper);
    }
}
