package com.more_recipes.even_more_recipes.gemworks.verneuil;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

/**
 * Holder of the {@code createevenmorerecipes:flame_fusion} recipe type (recipes in {@code recipe/flame_fusion/}, see
 * {@link FlameFusionRecipe}). Loading this class (from {@code Gemworks.init}) adds the type and serializer.
 */
public final class FlameFusion {
    public static final WorkshopRecipeType TYPE =
        WorkshopRecipeType.create("flame_fusion", () -> new GemRecipe.Serializer<>(FlameFusionRecipe::new));

    private FlameFusion() {}

    public static void init() {}
}
