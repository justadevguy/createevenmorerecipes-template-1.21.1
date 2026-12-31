package com.more_recipes.even_more_recipes.gemworks.lapidary;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;

/** A faceting recipe: a gem (or a Brilliant) and Industrial Diamond Grit in, one cut stone out (always 1:1). No fluid, no heat. */
public class FacetingRecipe extends GemRecipe {

    public FacetingRecipe(CrystalGrowingParams params) {
        super(Faceting.TYPE, params);
    }

    @Override
    protected boolean needsFluid() {
        return false;
    }

    /** The stone and up to three grit (a repeated entry is a count): four entries, two input slots. */
    @Override
    protected int getMaxInputCount() {
        return 4;
    }
}
