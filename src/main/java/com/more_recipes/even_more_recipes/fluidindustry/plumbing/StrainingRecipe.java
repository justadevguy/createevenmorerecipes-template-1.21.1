package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** One fluid in, one fluid out and up to {@value #MAX_ITEMS} chance items, for the Strainer. */
public class StrainingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 100;
    public static final int MAX_ITEMS = 4;

    public StrainingRecipe(ProcessingRecipeParams params) {
        super(BronzePlumbing.STRAINING, params);
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    public boolean matchesFluid(FluidStack stack) {
        return !stack.isEmpty() && !fluidIngredients.isEmpty() && fluidInput().test(stack);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Straining needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (!ingredients.isEmpty())
            errors.add("Straining takes no item ingredients.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return MAX_ITEMS;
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
