package com.more_recipes.even_more_recipes.fluids.ponder;

import com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemGasScenes;
import com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemScenes;
import com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidUsesScenes;
import com.more_recipes.even_more_recipes.fluids.ponder.scenes.OilWorksScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion's chemistry scenes (F12b) on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line, like the Quartz device scenes). Scene ids are {@code fluids/<name>};
 * their structures are {@code assets/createevenmorerecipes/ponder/fluids_chem_<name>.nbt}, written by
 * {@code tools/ponder/fluids_chem.py}; the text is read by {@code tools/gen_ponder_lang.py} from the scene sources.
 * The other half of the package's scenes (names starting with {@code Fluid}) has its own holder.
 */
public final class ChemPonderScenes {

    private ChemPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ChemScenes.register(helper);
        ChemGasScenes.register(helper);
        FluidUsesScenes.register(helper);
        OilWorksScenes.register(helper);
    }
}
