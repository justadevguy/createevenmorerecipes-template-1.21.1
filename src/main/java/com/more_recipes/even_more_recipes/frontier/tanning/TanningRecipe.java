package com.more_recipes.even_more_recipes.frontier.tanning;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Tanning ({@code createevenmorerecipes:tanning}) in the Tanning Vat: up to 9 item ingredients (a repeated entry is a
 * count) and at most one fluid ingredient (Tannin) in, up to two item results out. Create's standard processing JSON;
 * {@code processing_time} is in ticks at 16 RPM.
 */
public class TanningRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public TanningRecipe(ProcessingRecipeParams params) {
        super(Tanning.TANNING, params);
    }

    /** The vat matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Tanning needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
