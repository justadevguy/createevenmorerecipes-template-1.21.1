package com.more_recipes.even_more_recipes.compat.jei.fluids3;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/** JEI of Fluid Expansion III; each chat adds one line per method. Fluid info pages come from FluidExpansionJEI. */
public final class FluidExpansion3JEI {
    private FluidExpansion3JEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        EarthJEI.addCategories(categories); // chat 1
    }

    public static void register(IRecipeRegistration registration) {
        EarthJEI.register(registration); // chat 1
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        EarthJEI.registerCatalysts(registration); // chat 1
    }
}
