package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** {@code createevenmorerecipes:magnetic_separating}: a magnetic component split back into some of its parts, always less than it cost. */
public final class MagneticSeparatingRecipe extends TradeRecipe {

    public MagneticSeparatingRecipe(ProcessingRecipeParams params) {
        super(SteelVariants.MAGNETIC_SEPARATING, params, 1, 0);
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
    }
}
