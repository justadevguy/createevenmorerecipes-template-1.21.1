package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:hygienic_mixing}: up to three items and Pasteurised Milk to dairy. */
public final class HygienicMixingRecipe extends TradeRecipe {

    public HygienicMixingRecipe(ProcessingRecipeParams params) {
        super(SteelVariants.HYGIENIC_MIXING, params, 3, 1, 1);
    }
}
