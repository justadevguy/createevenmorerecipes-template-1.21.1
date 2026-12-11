package com.more_recipes.even_more_recipes.homestead.prospecting;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Water-washed sluicing recipe (1 item input + optional water fluid input -> up to 9 chanced outputs).
 */
public class SluicingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SluicingRecipe(ProcessingRecipeParams params) {
        super(HomesteadProspecting.SLUICING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 9;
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
