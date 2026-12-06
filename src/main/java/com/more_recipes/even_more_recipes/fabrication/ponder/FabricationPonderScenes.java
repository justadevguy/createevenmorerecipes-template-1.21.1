package com.more_recipes.even_more_recipes.fabrication.ponder;

import com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fabrication scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/fabrication_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids
 * are prefixed {@code fabrication/}; their structures are {@code fabrication_<name>.nbt}.
 * <p>
 * Each scene group registers itself in one static method, so parallel branches only add a line here.
 */
public final class FabricationPonderScenes {

    private FabricationPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PressScenes.register(helper);
        com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterScenes.register(helper);
    }
}
