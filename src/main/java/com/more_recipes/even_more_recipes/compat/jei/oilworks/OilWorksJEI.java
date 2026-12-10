package com.more_recipes.even_more_recipes.compat.jei.oilworks;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/** JEI of Oil Works; each stage adds one line per method (its own category class under this package). */
public final class OilWorksJEI {
    private OilWorksJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        OilUnitsJEI.addCategories(categories); // S1
    }

    public static void register(IRecipeRegistration registration) {
        OilUnitsJEI.register(registration); // S1
        OilSourcesJEI.register(registration);
        OilFuelJEI.register(registration); // S3
        OilSafetyJEI.register(registration); // O1
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        OilUnitsJEI.registerCatalysts(registration); // S1
    }
}
