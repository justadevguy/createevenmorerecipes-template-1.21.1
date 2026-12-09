package com.more_recipes.even_more_recipes.fluids.concrete;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Concrete mixing ({@code createevenmorerecipes:concrete_mixing}) in the Concrete Mixer: up to 4 item ingredients (a
 * repeated entry is a count) and one fluid ingredient in, one fluid out (no item results). Create's standard processing
 * JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class ConcreteMixingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public ConcreteMixingRecipe(ProcessingRecipeParams params) {
        super(ConcreteWorks.MIXING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidResults.size() != 1)
            errors.add("Concrete mixing makes exactly one fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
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
