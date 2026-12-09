package com.more_recipes.even_more_recipes.fluids.leacher;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Leaching ({@code createevenmorerecipes:leaching}) in the Lye Leacher: one item and one fluid in, one fluid out;
 * {@code processing_time} is in ticks. Create's standard processing JSON.
 */
public class LeachingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public LeachingRecipe(ProcessingRecipeParams params) {
        super(Leachers.LEACHING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1 || fluidIngredients.size() != 1)
            errors.add("Leaching needs exactly one item and one fluid ingredient.");
        if (fluidResults.size() != 1)
            errors.add("Leaching makes exactly one fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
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
    protected boolean canSpecifyDuration() {
        return true;
    }
}
