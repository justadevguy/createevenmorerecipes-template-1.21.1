package com.more_recipes.even_more_recipes.fluids.lube;

import com.more_recipes.even_more_recipes.trades.TradeRecipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/** Asphalt Batch Plant recipe: aggregate (and Asphaltene) in the slots, one binder fluid in the tank. */
public final class AsphaltBatching extends TradeRecipe {

    public AsphaltBatching(ProcessingRecipeParams params) {
        super(LubeWorks.ASPHALT_BATCHING, params, 9, 1);
    }
}
