package com.more_recipes.even_more_recipes.industry.chiller;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Chilling ({@code createevenmorerecipes:chilling}) in the Cryo Chiller: up to 2 item ingredients (a repeated entry is
 * a count) and at most one fluid ingredient in, up to 9 item results and one fluid result out. Create's standard
 * processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class ChillingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public ChillingRecipe(ProcessingRecipeParams params) {
        super(Chillers.CHILLING, params);
    }

    /** The chiller matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add("Chilling needs at least one ingredient.");
        if (fluidResults.size() > 1)
            errors.add("Chilling makes at most one fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
    }

    @Override
    protected int getMaxOutputCount() {
        return 9;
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
