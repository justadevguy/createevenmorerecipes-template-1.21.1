package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:pasteurising}: a fluid to a pasteurised fluid, no item needed. */
public final class PasteurisingRecipe extends TradeRecipe {

    public PasteurisingRecipe(ProcessingRecipeParams params) {
        super(SteelVariants.PASTEURISING, params, 1, 1, 1);
    }

    @Override
    protected boolean needsItems() {
        return false;
    }
}
