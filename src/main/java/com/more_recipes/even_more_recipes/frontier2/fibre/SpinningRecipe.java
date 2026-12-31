package com.more_recipes.even_more_recipes.frontier2.fibre;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Spinning ({@code createevenmorerecipes:spinning}) in the Spinning Wheel: up to 4 item ingredients (a repeated entry is a count) in, up to two item results out, no fluids. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class SpinningRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SpinningRecipe(ProcessingRecipeParams params) {
        super(Fibre.SPINNING, params);
    }

    /** The machine matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Spinning needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
