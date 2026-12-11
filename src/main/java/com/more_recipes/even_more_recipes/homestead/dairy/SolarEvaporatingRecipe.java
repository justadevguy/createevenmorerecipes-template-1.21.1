package com.more_recipes.even_more_recipes.homestead.dairy;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class SolarEvaporatingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SolarEvaporatingRecipe(ProcessingRecipeParams params) {
        super(HomesteadDairy.SOLAR_EVAPORATING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return true;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
