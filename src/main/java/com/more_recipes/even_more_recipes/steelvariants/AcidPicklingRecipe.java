package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:acid_pickling}: one item and sulfuric acid to the bright item. */
public final class AcidPicklingRecipe extends TradeRecipe {

    public AcidPicklingRecipe(ProcessingRecipeParams params) {
        super(SteelVariants.ACID_PICKLING, params, 1, 1);
    }
}
