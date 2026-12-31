package com.more_recipes.even_more_recipes.gasworks.acetylene;

import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;

/** An Acetylene Generator recipe ({@code acetylene_generation}): Calcium Carbide and water in, gas (and slurry) out. */
public class AcetyleneRecipe extends GemRecipe {

    public AcetyleneRecipe(CrystalGrowingParams params) {
        super(Acetylene.ACETYLENE_GENERATION, params);
    }

    @Override
    protected boolean needsFluid() {
        return true;
    }

    @Override
    protected boolean needsItemResult() {
        return false;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 2;
    }
}
