package com.more_recipes.even_more_recipes.gemworks.verneuil;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;

/** A flame-fusion recipe: alumina and a dopant in, a rough lab gem (and a rare flawless one) out. No fluid. */
public class FlameFusionRecipe extends GemRecipe {

    public FlameFusionRecipe(CrystalGrowingParams params) {
        super(FlameFusion.TYPE, params);
    }

    @Override
    protected boolean needsFluid() {
        return false;
    }

    /** Several alumina (a repeated entry is a count) and the dopant: up to four entries, two input slots. */
    @Override
    protected int getMaxInputCount() {
        return 4;
    }
}
