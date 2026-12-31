package com.more_recipes.even_more_recipes.gasworks.acetylene;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;

/** A Carbide Furnace recipe ({@code carbide_smelting}): limestone and coke in, Calcium Carbide out. No fluid. */
public class CarbideSmeltingRecipe extends GemRecipe {

    public CarbideSmeltingRecipe(CrystalGrowingParams params) {
        super(Acetylene.CARBIDE_SMELTING, params);
    }

    @Override
    protected boolean needsFluid() {
        return false;
    }

    /** A repeated entry is a count: up to four entries, two input slots. */
    @Override
    protected int getMaxInputCount() {
        return 4;
    }
}
