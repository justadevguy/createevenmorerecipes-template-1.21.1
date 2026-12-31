package com.more_recipes.even_more_recipes.culinary.worldsweets;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** A {@link WorldSweets#CREPE} recipe; the machine matches it against its own inventories. */
public class CrepeGriddlingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CrepeGriddlingRecipe(ProcessingRecipeParams params) {
        super(WorldSweets.CREPE, params);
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
