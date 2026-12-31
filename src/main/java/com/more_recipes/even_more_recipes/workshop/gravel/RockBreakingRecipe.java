package com.more_recipes.even_more_recipes.workshop.gravel;

import com.more_recipes.even_more_recipes.workshop.loom.WeavingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

/**
 * Rock breaking: one stone in, its gravel (and a chanced extra) out; {@code processing_time} in ticks at 16 RPM. Shares
 * the weaving recipe shape (and so its JEI page).
 */
public class RockBreakingRecipe extends WeavingRecipe {

    public RockBreakingRecipe(ProcessingRecipeParams params) {
        super(GravelSupply.ROCK_BREAKING, params);
    }
}
