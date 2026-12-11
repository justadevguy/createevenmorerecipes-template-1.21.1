package com.more_recipes.even_more_recipes.homestead.kitchen;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Smokehouse curing recipe (1 food + 1 wood/fuel input -> cured food).
 */
public class HomesteadSmokingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public HomesteadSmokingRecipe(ProcessingRecipeParams params) {
        super(HomesteadKitchen.HOMESTEAD_SMOKING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
