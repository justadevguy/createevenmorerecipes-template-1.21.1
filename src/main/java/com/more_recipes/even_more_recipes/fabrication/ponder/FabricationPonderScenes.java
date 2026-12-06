package com.more_recipes.even_more_recipes.fabrication.ponder;

import com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterScenes;
import com.more_recipes.even_more_recipes.fabrication.ponder.scenes.ParallelPressScenes;
import com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fabrication scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/fabrication_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids
 * are prefixed {@code fabrication/}; the press and Extruder structures are {@code fabrication_<name>.nbt}, the Hobber and
 * Caster ones {@code fabrication/<name>.nbt}.
 * <p>
 * Each scene group registers itself in one static method, so parallel branches only add a line here.
 */
public final class FabricationPonderScenes {

    private FabricationPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        // The Parallel / Routed scene is registered first so their pages open on it, before the shared Stamping scenes.
        ParallelPressScenes.register(helper);
        PressScenes.register(helper);
        HobberCasterScenes.register(helper);
    }
}
