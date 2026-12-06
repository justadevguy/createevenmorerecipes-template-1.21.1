package com.more_recipes.even_more_recipes.frontier.ponder;

import com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteScenes;
import com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperScenes;
import com.more_recipes.even_more_recipes.frontier.ponder.scenes.ZincBrassScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Frontier scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/frontier_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids are
 * prefixed {@code frontier/} and their structures are {@code assets/createevenmorerecipes/ponder/frontier/<name>.nbt}.
 * <p>
 * Each scene group registers itself in one static method, so parallel branches only add scenes to their own group.
 */
public final class FrontierPonderScenes {

    private FrontierPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        AndesiteScenes.register(helper);
        CopperScenes.register(helper);
        ZincBrassScenes.register(helper);
    }
}
