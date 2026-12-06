package com.more_recipes.even_more_recipes.workshop.coke_oven;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Coking ({@code createevenmorerecipes:coking}): one item baked in a Coke Oven into up to two items (chances allowed)
 * and optionally up to two fluids (Creosote, then Coke Oven Gas). Create's standard processing JSON; {@code processing_time} is in ticks at the
 * oven's normal speed (an oven bakes a stack of up to 8 items, Compressed 32, in one such time).
 */
public class CokingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CokingRecipe(ProcessingRecipeParams params) {
        super(CokeOvens.COKING, params);
    }

    /** The first fluid one item gives (Creosote; empty if none). */
    public FluidStack fluidResult() {
        return fluidResults.isEmpty() ? FluidStack.EMPTY : fluidResults.get(0);
    }

    /** The second fluid one item gives (Coke Oven Gas; empty if none). */
    public FluidStack gasResult() {
        return fluidResults.size() < 2 ? FluidStack.EMPTY : fluidResults.get(1);
    }

    /** Every fluid result (0 to 2): the first goes to the Creosote tank, the second to the gas tank. */
    public List<FluidStack> fluidOutputs() {
        return fluidResults;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Coking needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (!fluidIngredients.isEmpty())
            errors.add("Coking takes no fluid ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 2;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
