package com.more_recipes.even_more_recipes.frontier.jaw_crusher;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Jaw crushing ({@code createevenmorerecipes:jaw_crushing}): one item in, up to four (chanced) item results, no
 * fluids. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class JawCrushingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public JawCrushingRecipe(ProcessingRecipeParams params) {
        super(JawCrushers.JAW_CRUSHING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Jaw crushing needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Jaw crushing takes no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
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
