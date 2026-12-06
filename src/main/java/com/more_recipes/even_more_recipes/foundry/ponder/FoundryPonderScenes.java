package com.more_recipes.even_more_recipes.foundry.ponder;

import com.more_recipes.even_more_recipes.foundry.ponder.scenes.ConverterCasterScenes;
import com.more_recipes.even_more_recipes.foundry.ponder.scenes.FurnaceScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Foundry scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/foundry_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids are
 * prefixed {@code foundry/} and their structures are {@code assets/createevenmorerecipes/ponder/foundry/<name>.nbt}.
 * <p>
 * Each scene group registers itself in one static method, so parallel branches only add a line here.
 */
public final class FoundryPonderScenes {

    private FoundryPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        FurnaceScenes.register(helper);
        ConverterCasterScenes.register(helper);
    }
}
