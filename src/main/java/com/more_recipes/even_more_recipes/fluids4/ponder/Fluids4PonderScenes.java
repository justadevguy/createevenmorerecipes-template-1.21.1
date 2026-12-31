package com.more_recipes.even_more_recipes.fluids4.ponder;

import com.more_recipes.even_more_recipes.fluids4.ponder.scenes.Fluids4AirScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion IV scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; structures in {@code tools/ponder/fluids4.py}, text read by {@code tools/gen_ponder_lang.py}
 * from this package too. Scene ids are prefixed {@code fluids4/} and their structures are
 * {@code assets/createevenmorerecipes/ponder/fluids4/<name>.nbt}. Only the gas beds have a scene of their own: the update's frame
 * machines and Grand Multiblocks are already covered by the Industry III shape scenes and the Grand Multiblock shell scene, which are
 * registered on every controller.
 */
public final class Fluids4PonderScenes {

    private Fluids4PonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        Fluids4AirScenes.register(helper);
    }
}
