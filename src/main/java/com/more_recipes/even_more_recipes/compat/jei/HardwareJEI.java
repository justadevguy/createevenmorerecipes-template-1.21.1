package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/**
 * JEI pages of the Hardware update. {@link CreateEvenMoreRecipesJEI} calls each method once; every sub-system adds
 * ONE line to a method, so parallel stages only add lines.
 */
public final class HardwareJEI {

    private HardwareJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // stage hooks: one line per sub-system (a category per recipe type)
        categories.add(CoilingCategory.create());
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // stage hooks: one line per sub-system (info pages)
        CoilingCategory.registerInfo(registration);
    }

    /** Hardware machines as catalysts on Create's own pages. */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // stage hooks: one line per sub-system
    }
}
