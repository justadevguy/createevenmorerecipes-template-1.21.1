package com.more_recipes.even_more_recipes.workshop.honey;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Honey extracting ({@code createevenmorerecipes:honey_extracting}): one item (a Full Apiary Frame) spun in the Honey
 * Extractor's drum into one fluid (honey) and up to three item results (honeycomb, the empty frame back).
 * Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class HoneyExtractingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public HoneyExtractingRecipe(ProcessingRecipeParams params) {
        super(HoneyExtractors.HONEY_EXTRACTING, params);
    }

    public FluidStack fluidResult() {
        return fluidResults.get(0);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Honey extracting needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (fluidResults.size() != 1)
            errors.add("Honey extracting needs exactly one fluid result, not " + fluidResults.size() + ".");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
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
