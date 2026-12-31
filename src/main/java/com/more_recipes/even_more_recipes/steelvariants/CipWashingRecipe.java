package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:cip_washing}: one item and lye to the clean item. */
public final class CipWashingRecipe extends TradeRecipe {

    public CipWashingRecipe(ProcessingRecipeParams params) {
        super(SteelVariants.CIP_WASHING, params, 1, 1);
    }
}
