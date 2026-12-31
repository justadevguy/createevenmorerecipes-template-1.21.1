package com.more_recipes.even_more_recipes.frontier2.wood;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:dressing} in the StoneDresser: up to 4 item entries in (a repeated entry is a count), up to two item results out. */
public class DressingRecipe extends BenchRecipe {

    public DressingRecipe(ProcessingRecipeParams params) {
        super(Woodworks.DRESSING, params, 4);
    }
}
