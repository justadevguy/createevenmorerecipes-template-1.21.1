package com.more_recipes.even_more_recipes.fluids.plastics;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** Recipe type {@code plastics_recycling}. */
public final class PlasticsRecycling extends TradeRecipe {

    public PlasticsRecycling(ProcessingRecipeParams params) {
        super(PlasticWorks.RECYCLING, params, 9, 0, 0);
    }
}
