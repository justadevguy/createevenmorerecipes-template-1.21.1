package com.more_recipes.even_more_recipes.gemworks.lapidary;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

/**
 * Holder of the {@code createevenmorerecipes:faceting} recipe type (recipes in {@code recipe/faceting/}, see
 * {@link FacetingRecipe}). Loading this class (from {@code Gemworks.init}) adds the type and serializer.
 */
public final class Faceting {
    public static final WorkshopRecipeType TYPE =
        WorkshopRecipeType.create("faceting", () -> new GemRecipe.Serializer<>(FacetingRecipe::new));

    private Faceting() {}

    public static void init() {}
}
