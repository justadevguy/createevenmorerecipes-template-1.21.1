package com.more_recipes.even_more_recipes.hardware.coil;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Coiling ({@code createevenmorerecipes:coiling}) in the Coil Winder tiers: item ingredients (a repeated entry is a count)
 * in, item results out, no fluids. Create's standard processing JSON, the same format as hobbing;
 * {@code processing_time} is in ticks at 16 RPM. The recipes are written by the Fabrication generator.
 */
public class CoilingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CoilingRecipe(ProcessingRecipeParams params) {
        super(CoilWinders.COILING, params);
    }

    /** The winder matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Coiling needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Coiling has no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 128;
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
