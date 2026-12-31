package com.more_recipes.even_more_recipes.culinary.chocolate;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Enrobing recipes: one item coated in tempered chocolate. The Enrober matches by its own inventories; the
 * {@link FonduePotBlock} runs the same recipes by hand, one item at a time.
 */
public class EnrobingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public EnrobingRecipe(ProcessingRecipeParams params) {
        super(Chocolate.ENROBING, params);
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
        return 1;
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
}
