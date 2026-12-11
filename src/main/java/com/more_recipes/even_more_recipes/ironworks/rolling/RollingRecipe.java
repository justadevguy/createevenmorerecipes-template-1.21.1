package com.more_recipes.even_more_recipes.ironworks.rolling;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Rolling recipe ({@code createevenmorerecipes:rolling}) in the Rolling Mill:
 * rolls ingots into plates, rods, or rail stock.
 */
public class RollingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public RollingRecipe(ProcessingRecipeParams params) {
        super(RollingMills.ROLLING, params);
    }

    @Override
    protected int getMaxInputCount() {
        return RollingMills.LAYOUT.inputSlots();
    }

    @Override
    protected int getMaxOutputCount() {
        return RollingMills.LAYOUT.outputSlots();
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
