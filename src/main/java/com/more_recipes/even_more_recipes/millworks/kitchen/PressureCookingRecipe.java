package com.more_recipes.even_more_recipes.millworks.kitchen;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Pressure cooking ({@code createevenmorerecipes:pressure_cooking}) in the Pressure Cooker: up to 3 item ingredients
 * (a repeated entry is a count), exactly one fluid ingredient and up to 4 results. Create's standard processing JSON
 * with {@code heat_requirement}; {@code processing_time} is in ticks at 16 RPM.
 */
public class PressureCookingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public PressureCookingRecipe(ProcessingRecipeParams params) {
        super(KitchenWorks.PRESSURE_COOKING, params);
    }

    /** The cooker matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Pressure cooking needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 3;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
