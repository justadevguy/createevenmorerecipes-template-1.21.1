package com.more_recipes.even_more_recipes.fluids.ponder;

import com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidBronzeScenes;
import com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidMechanicsScenes;
import com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidOilScenes;
import com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidPyrolysisScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion scenes (F12a) on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/fluids_a.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids are
 * prefixed {@code fluids/} and their structures are {@code assets/createevenmorerecipes/ponder/fluids/<name>.nbt}.
 * The chemistry scenes (F12b) live in the {@code Chem*} files of the same package.
 */
public final class FluidPonderScenes {

    private FluidPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        FluidMechanicsScenes.register(helper);
        FluidOilScenes.register(helper);
        FluidBronzeScenes.register(helper);
        FluidPyrolysisScenes.register(helper);
    }
}
