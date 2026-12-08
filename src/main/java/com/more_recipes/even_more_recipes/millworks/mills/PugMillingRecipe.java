package com.more_recipes.even_more_recipes.millworks.mills;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Pug milling ({@code createevenmorerecipes:pug_milling}): up to two items and at most one fluid in, up to two items
 * out. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class PugMillingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public PugMillingRecipe(ProcessingRecipeParams params) {
        super(MillMachines.PUG_MILLING, params);
    }

    /** The Pug Mill matches on its inventory itself; this only serves the first item (JEI lookups). */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() || ingredients.size() > 2)
            errors.add("Pug milling needs one or two item ingredients, not " + ingredients.size() + ".");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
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
