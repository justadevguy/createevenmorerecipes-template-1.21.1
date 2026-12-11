package com.more_recipes.even_more_recipes.utility_alloys.quench;

import com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Recipe for the Tempering Bath and Compressed Tempering Bath ({@code createevenmorerecipes:tempering}).
 */
public class TemperingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public TemperingRecipe(ProcessingRecipeParams params) {
        super(UtilityAlloys.TEMPERING, params);
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canRequireHeat() {
        return false;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }
}
