package com.more_recipes.even_more_recipes.gemworks.hpht;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

/**
 * Holder of the {@code createevenmorerecipes:hpht_pressing} recipe type (recipes in {@code recipe/hpht_pressing/}, see
 * {@link HphtPressingRecipe}). Loading this class (from {@code Gemworks.init}) adds the type and serializer.
 */
public final class HphtPressing {
    public static final WorkshopRecipeType TYPE =
        WorkshopRecipeType.create("hpht_pressing", () -> new GemRecipe.Serializer<>(HphtPressingRecipe::new));

    private HphtPressing() {}

    public static void init() {}
}
