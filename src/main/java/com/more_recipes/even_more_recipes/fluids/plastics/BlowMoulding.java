package com.more_recipes.even_more_recipes.fluids.plastics;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** Recipe type {@code blow_moulding}. */
public final class BlowMoulding extends TradeRecipe {

    public BlowMoulding(ProcessingRecipeParams params) {
        super(PlasticWorks.BLOW_MOULDING, params, 9, 0, 0);
    }
}
