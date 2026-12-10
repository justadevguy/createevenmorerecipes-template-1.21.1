package com.more_recipes.even_more_recipes.fluids.extractor;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Solvent extraction ({@code createevenmorerecipes:solvent_extracting}) in the Solvent Extractor: up to 2 item
 * ingredients and 1 solvent fluid ingredient in, up to 4 item results and 1 fluid result out.
 */
public class SolventExtractingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SolventExtractingRecipe(ProcessingRecipeParams params) {
        super(SolventExtractors.SOLVENT_EXTRACTING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() || fluidIngredients.size() != 1)
            errors.add("Solvent extracting needs at least one item and one fluid ingredient.");
        if (getRollableResults().isEmpty() && getFluidResults().isEmpty())
            errors.add("Solvent extracting needs at least one result.");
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
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
