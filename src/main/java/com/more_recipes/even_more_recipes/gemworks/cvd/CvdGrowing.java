package com.more_recipes.even_more_recipes.gemworks.cvd;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

/**
 * Holder of the {@code createevenmorerecipes:cvd_growing} recipe type (recipes in {@code recipe/cvd_growing/}, see
 * {@link CvdGrowingRecipe}). Loading this class (from {@code Gemworks.init}) adds the type and serializer.
 */
public final class CvdGrowing {
    public static final WorkshopRecipeType TYPE =
        WorkshopRecipeType.create("cvd_growing", () -> new GemRecipe.Serializer<>(CvdGrowingRecipe::new));

    private CvdGrowing() {}

    public static void init() {}
}
