package com.more_recipes.even_more_recipes.sanding;

import javax.annotation.ParametersAreNonnullByDefault;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** One item in, up to 12 (optionally chance-based) outputs. Same shape as Create's HauntingRecipe. */
@ParametersAreNonnullByDefault
public class SandingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SandingRecipe(ProcessingRecipeParams params) {
        super(Sanding.TYPE_INFO, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        if (input.isEmpty())
            return false;
        return ingredients.get(0).test(input.getItem(0));
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 12;
    }
}
