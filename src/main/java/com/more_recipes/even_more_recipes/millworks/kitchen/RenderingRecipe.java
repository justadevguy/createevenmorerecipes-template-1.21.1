package com.more_recipes.even_more_recipes.millworks.kitchen;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Rendering ({@code createevenmorerecipes:rendering}) in the Rendering Vat: up to 4 item ingredients (a repeated entry
 * is a count), at most one fluid ingredient and up to 4 results. Create's standard processing JSON with
 * {@code heat_requirement}; {@code processing_time} is in ticks at 16 RPM.
 */
public class RenderingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public RenderingRecipe(ProcessingRecipeParams params) {
        super(KitchenWorks.RENDERING, params);
    }

    /** The vat matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Rendering needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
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
