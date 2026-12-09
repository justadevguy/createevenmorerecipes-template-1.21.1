package com.more_recipes.even_more_recipes.fluids.settling;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Settling ({@code createevenmorerecipes:settling}), the Settling Tank: exactly one fluid in, up to two fluids and at
 * most one item out, {@code processing_time} in ticks. The tank matches by its own tank, not through {@code matches}.
 */
public class SettlingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 600;

    public SettlingRecipe(ProcessingRecipeParams params) {
        super(Settling.SETTLING, params);
    }

    /** The input fluid ingredient. */
    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    /** True if the tank content holds one run's fluid. */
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
            errors.add("Settling needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (!ingredients.isEmpty())
            errors.add("Settling takes no item ingredients.");
        if (getFluidResults().isEmpty())
            errors.add("Settling needs at least one fluid result.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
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
