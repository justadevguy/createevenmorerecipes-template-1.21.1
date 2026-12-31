package com.more_recipes.even_more_recipes.fluids3.ponder;

import com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3ChemScenes;
import com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3EarthScenes;
import com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3PowerScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion III scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/fluids3.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids are
 * prefixed {@code fluids3/} and their structures are {@code assets/createevenmorerecipes/ponder/fluids3/<name>.nbt}.
 * <ul>
 * <li>{@code Fluids3EarthScenes}: Aquifer and Geothermal Wells, water collectors (Rain Catcher, Rain Barrel, Atmospheric Water
 * Generator), Spa Bath;</li>
 * <li>{@code Fluids3PowerScenes}: Hydro and Binary-Cycle Turbines, Redox Flow Battery, Heat Pump;</li>
 * <li>{@code Fluids3ChemScenes}: Titanium Chemical Reactor, Ozone Generator, PTFE.</li>
 * </ul>
 */
public final class Fluids3PonderScenes {

    private Fluids3PonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        Fluids3EarthScenes.register(helper);
        Fluids3PowerScenes.register(helper);
        Fluids3ChemScenes.register(helper);
    }
}
