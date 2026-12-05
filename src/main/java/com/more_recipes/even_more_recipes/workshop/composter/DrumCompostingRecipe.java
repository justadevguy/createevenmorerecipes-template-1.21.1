package com.more_recipes.even_more_recipes.workshop.composter;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Drum composting ({@code createevenmorerecipes:drum_composting}): up to six item ingredients (a repeated entry is a
 * count) tumbled in the Composter Drum into up to four item results (Rich Compost, Composted Soil) and optionally some
 * Biogas. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM. Keep compostable items out
 * of the ingredients: the drum composts them on sight while it waits for the rest.
 */
public class DrumCompostingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public DrumCompostingRecipe(ProcessingRecipeParams params) {
        super(ComposterDrums.DRUM_COMPOSTING, params);
    }

    /** The drum matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Drum composting needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 6;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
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
