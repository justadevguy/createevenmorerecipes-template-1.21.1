package com.more_recipes.even_more_recipes.components.ponder;

import com.more_recipes.even_more_recipes.components.ponder.scenes.ComponentScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Small Items (components) scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}. Scene ids are {@code components/<name>}, structures
 * {@code assets/createevenmorerecipes/ponder/components/<name>.nbt} written by {@code tools/ponder/components.py}; the text is
 * read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class ComponentsPonderScenes {

    private ComponentsPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ComponentScenes.register(helper);
    }
}
