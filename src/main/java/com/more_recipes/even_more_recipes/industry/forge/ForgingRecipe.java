package com.more_recipes.even_more_recipes.industry.forge;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Pressure forging ({@code createevenmorerecipes:pressure_forging}) in the Pressure Forge: up to 2 item ingredients (a
 * repeated entry is a count) in, up to 9 item results out, no fluids. Create's standard processing JSON;
 * {@code processing_time} is in ticks at 64 RPM. Every recipe of this type needs an Ultra-heated Extreme Blaze Burner
 * under the forge, so there is no heat flag.
 */
public class ForgingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public ForgingRecipe(ProcessingRecipeParams params) {
        super(PressureForges.PRESSURE_FORGING, params);
    }

    /** The forge matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Pressure forging needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Pressure forging has no fluids.");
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
