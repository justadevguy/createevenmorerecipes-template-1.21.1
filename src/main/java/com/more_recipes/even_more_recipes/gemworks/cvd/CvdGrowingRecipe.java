package com.more_recipes.even_more_recipes.gemworks.cvd;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;

/** A CVD growing recipe: a seed plate and CVD Feed Gas in, rough lab diamond (and a rare flawless one) out. */
public class CvdGrowingRecipe extends GemRecipe {

    public CvdGrowingRecipe(CrystalGrowingParams params) {
        super(CvdGrowing.TYPE, params);
    }

    @Override
    protected boolean needsFluid() {
        return true;
    }
}
