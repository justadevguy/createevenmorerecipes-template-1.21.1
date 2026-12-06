package com.more_recipes.even_more_recipes.fabrication.hobber;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Hobbing ({@code createevenmorerecipes:hobbing}) in the Gear Hobber: item ingredients (a repeated entry is a count) in,
 * item results out, no fluids. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM. The Hob
 * is NOT an ingredient: any Hob must be fitted for any recipe to run, and every run wears it by 1. The recipes are
 * written by {@code tools/fabrication/gen_fabrication_recipes.py}.
 */
public class HobbingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public HobbingRecipe(ProcessingRecipeParams params) {
        super(GearHobbers.HOBBING, params);
    }

    /** The Hobber matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Hobbing needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Hobbing has no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 128;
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
