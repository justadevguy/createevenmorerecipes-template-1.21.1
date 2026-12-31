package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:shot_blasting}: one block or item to its blasted finish. */
public final class ShotBlastingRecipe extends TradeRecipe {

    public ShotBlastingRecipe(ProcessingRecipeParams params) {
        super(WhiteIron.SHOT_BLASTING, params, 1, 1);
    }
}
