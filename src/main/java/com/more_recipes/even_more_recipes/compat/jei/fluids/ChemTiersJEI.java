package com.more_recipes.even_more_recipes.compat.jei.fluids;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerTiers;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorTiers;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.resources.ResourceLocation;

/** JEI of Fluid Expansion F10b: the Parallel and Routed Reactor / Electrolyzer as catalysts of Reacting / Electrolyzing. */
public final class ChemTiersJEI {

    private ChemTiersJEI() {}

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "reacting"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, ReactorTiers.PARALLEL.master().get(),
                ReactorTiers.ROUTED.master().get()));
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "electrolyzing"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, ElectrolyzerTiers.PARALLEL.block().get(),
                ElectrolyzerTiers.ROUTED.block().get()));
    }
}
