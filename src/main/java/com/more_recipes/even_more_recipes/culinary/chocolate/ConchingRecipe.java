package com.more_recipes.even_more_recipes.culinary.chocolate;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** Conching recipes (Create's standard processing JSON). The machine matches by its own inventories. */
public class ConchingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public ConchingRecipe(ProcessingRecipeParams params) {
        super(Chocolate.CONCHING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }
}
