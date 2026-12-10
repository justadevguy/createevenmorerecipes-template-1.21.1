package com.more_recipes.even_more_recipes.compat.jei.oilworks;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/** JEI of Oil Works; each stage adds one line per method (its own category class under this package). */
public final class OilWorksJEI {
    private OilWorksJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
    }

    public static void register(IRecipeRegistration registration) {
        OilFuelJEI.register(registration); // S3
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
    }
}
