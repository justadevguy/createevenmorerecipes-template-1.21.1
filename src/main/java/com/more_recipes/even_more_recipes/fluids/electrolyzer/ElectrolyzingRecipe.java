package com.more_recipes.even_more_recipes.fluids.electrolyzer;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Electrolyzing ({@code createevenmorerecipes:electrolyzing}) in the Electrolyzer: exactly one fluid ingredient, up to
 * three fluid results, no items. Create's standard processing JSON; {@code processing_time} is in ticks at 64 RPM.
 */
public class ElectrolyzingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public ElectrolyzingRecipe(ProcessingRecipeParams params) {
        super(Electrolyzers.ELECTROLYZING, params);
    }

    /** The machine matches by its own tank, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Electrolyzing needs exactly one fluid ingredient.");
        if (fluidResults.isEmpty())
            errors.add("Electrolyzing needs at least one fluid result.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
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
        return 3;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
