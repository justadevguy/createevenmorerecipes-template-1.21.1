package com.more_recipes.even_more_recipes.compat.jei.fluids;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.dip.DipTiers;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationTiers;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.resources.ResourceLocation;

/** F10c: the Parallel and Routed Dip Tanks and Fermentation Vats as catalysts of the Dipping and Fermenting categories. */
public final class RowTiersJEI {

    private RowTiersJEI() {}

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dipping"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, DipTiers.PARALLEL.master().get(),
                DipTiers.ROUTED.master().get()));
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fermenting"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, FermentationTiers.PARALLEL.master().get(),
                FermentationTiers.ROUTED.master().get()));
    }
}
