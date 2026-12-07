package com.more_recipes.even_more_recipes.lubrication.ponder;

import com.more_recipes.even_more_recipes.lubrication.ponder.scenes.LubricationScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Lubrication scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line, like Hardware's). Scene ids are {@code lubrication/<name>} and their
 * structures {@code assets/createevenmorerecipes/ponder/lubrication/<name>.nbt}, written by
 * {@code tools/ponder/lubrication.py}; the text is read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class LubricationPonderScenes {

    private LubricationPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        LubricationScenes.register(helper);
    }
}
