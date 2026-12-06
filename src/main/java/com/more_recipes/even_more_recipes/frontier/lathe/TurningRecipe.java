package com.more_recipes.even_more_recipes.frontier.lathe;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Turning ({@code createevenmorerecipes:turning}): one item in, up to two (chanced) item results, no fluids. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class TurningRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public TurningRecipe(ProcessingRecipeParams params) {
        super(Lathes.TURNING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Turning needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Turning takes no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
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
