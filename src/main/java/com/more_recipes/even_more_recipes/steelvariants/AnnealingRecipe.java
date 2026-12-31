package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:annealing}: a sheet or ingot (a repeated entry is a count) and quench water to one signature part. */
public final class AnnealingRecipe extends TradeRecipe {

    public AnnealingRecipe(ProcessingRecipeParams params) {
        super(SteelVariants.ANNEALING, params, 2, 1);
    }
}
