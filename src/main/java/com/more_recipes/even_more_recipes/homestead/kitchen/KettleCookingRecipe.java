package com.more_recipes.even_more_recipes.homestead.kitchen;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Campfire/Burner-heated Tripod Kettle recipe (up to 4 item inputs + 1 fluid input -> up to 2 item results).
 */
public class KettleCookingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public KettleCookingRecipe(ProcessingRecipeParams params) {
        super(HomesteadKitchen.KETTLE_COOKING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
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
