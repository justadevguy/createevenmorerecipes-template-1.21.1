package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/**
 * JEI of Fluid Expansion II; each stage adds one line per method (its own category class under this package). The info
 * page of every fluid is registered by {@code FluidExpansionJEI.register} (all {@code ExpansionFluids}).
 */
public final class FluidExpansion2JEI {
    private FluidExpansion2JEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        BreweryJEI.addCategories(categories); // X1a
        CellarJEI.addCategories(categories); // X1b
        // one line per stage: XxxJEI.addCategories(categories);
    }

    public static void register(IRecipeRegistration registration) {
        BreweryJEI.register(registration); // X1a
        CellarJEI.register(registration); // X1b
        HydraulicsJEI.register(registration); // X6
        // one line per stage: XxxJEI.register(registration);
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        HydraulicsJEI.registerCatalysts(registration); // X6
        // one line per stage: XxxJEI.registerCatalysts(registration);
    }
}
