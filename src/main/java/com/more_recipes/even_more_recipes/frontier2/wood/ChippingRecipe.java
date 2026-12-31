package com.more_recipes.even_more_recipes.frontier2.wood;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:chipping} in the Chipper: up to 4 item entries in (a repeated entry is a count), up to two item results out. */
public class ChippingRecipe extends BenchRecipe {

    public ChippingRecipe(ProcessingRecipeParams params) {
        super(Woodworks.CHIPPING, params, 4);
    }
}
