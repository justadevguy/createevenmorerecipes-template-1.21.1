package com.more_recipes.even_more_recipes.gemworks.hpht;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;

/** An HPHT pressing recipe: graphite and a solvent metal nugget in, industrial diamond grit out. No fluid. */
public class HphtPressingRecipe extends GemRecipe {

    public HphtPressingRecipe(CrystalGrowingParams params) {
        super(HphtPressing.TYPE, params);
    }

    @Override
    protected boolean needsFluid() {
        return false;
    }

    /** Two graphite (a repeated entry is a count) and the nugget: three entries, two input slots. */
    @Override
    protected int getMaxInputCount() {
        return 3;
    }
}
