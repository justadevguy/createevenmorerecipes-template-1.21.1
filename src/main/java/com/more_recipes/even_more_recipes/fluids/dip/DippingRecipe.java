package com.more_recipes.even_more_recipes.fluids.dip;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Dipping ({@code createevenmorerecipes:dipping}), the Dip Tank: exactly one item and one fluid ingredient (a fluid
 * tag is fine) in, one item out, {@code processing_time} in ticks. The fluid amount is PER ITEM.
 */
public class DippingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 40;

    public DippingRecipe(ProcessingRecipeParams params) {
        super(Dips.DIPPING, params);
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    /** True if the stack is the recipe's item. */
    public boolean matchesItem(ItemStack stack) {
        return !stack.isEmpty() && !ingredients.isEmpty() && ingredients.get(0).test(stack);
    }

    /** True if the tank content holds one item's fluid. */
    public boolean matchesFluid(FluidStack stack) {
        return !stack.isEmpty() && stack.getAmount() >= fluidInput().amount() && fluidInput().test(stack);
    }

    public ItemStack result() {
        return getRollableResults().get(0).getStack();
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
        if (ingredients.size() != 1)
            errors.add("Dipping needs exactly one item ingredient.");
        if (fluidIngredients.size() != 1)
            errors.add("Dipping needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (getRollableResults().size() != 1)
            errors.add("Dipping needs exactly one item result.");
        if (!getFluidResults().isEmpty())
            errors.add("Dipping makes no fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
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
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
