package com.more_recipes.even_more_recipes.culinary.custard;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** A {@link Custard#COOKING} recipe; the machine matches it against its own inventories. */
public class CustardCookingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CustardCookingRecipe(ProcessingRecipeParams params) {
        super(Custard.COOKING, params);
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
        return 3;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
