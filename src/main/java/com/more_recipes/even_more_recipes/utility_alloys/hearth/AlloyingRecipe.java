package com.more_recipes.even_more_recipes.utility_alloys.hearth;

import com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Recipe for the Alloy Hearth and Compressed Alloy Hearth ({@code createevenmorerecipes:alloying}).
 */
public class AlloyingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public AlloyingRecipe(ProcessingRecipeParams params) {
        super(UtilityAlloys.ALLOYING, params);
    }

    @Override
    protected int getMaxInputCount() {
        return 6;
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
        return true;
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
