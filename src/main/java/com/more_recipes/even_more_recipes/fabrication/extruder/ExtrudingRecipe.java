package com.more_recipes.even_more_recipes.fabrication.extruder;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Extruding ({@code createevenmorerecipes:extruding}) in the Extruder: item ingredients in (a repeated entry is a
 * count), item results out, no fluids (the lubricant is the machine's, not a recipe's). Create's standard processing
 * JSON; {@code processing_time} is in ticks at 16 RPM. The recipes are written by
 * {@code tools/fabrication/gen_fabrication_recipes.py}; every one needs Heated (or hotter) under the Extruder, so there
 * is no heat flag.
 */
public class ExtrudingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    /** Most item ingredient entries one recipe may list (a batch is a repeated entry per item). */
    public static final int MAX_INPUTS = 128;

    public ExtrudingRecipe(ProcessingRecipeParams params) {
        super(Extruders.EXTRUDING, params);
    }

    /** The Extruder matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Extruding needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Extruding has no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return MAX_INPUTS;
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
