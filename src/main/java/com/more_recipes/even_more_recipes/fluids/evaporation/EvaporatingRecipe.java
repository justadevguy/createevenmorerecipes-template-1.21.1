package com.more_recipes.even_more_recipes.fluids.evaporation;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Evaporating ({@code createevenmorerecipes:evaporating}) in the Evaporation Pan: exactly one fluid ingredient, item
 * results and up to one fluid result. Create's standard processing JSON; {@code processing_time} is in ticks of full
 * sun (the Pan makes 1 per sunny tick, 2 with heat below).
 */
public class EvaporatingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 2400;

    public EvaporatingRecipe(ProcessingRecipeParams params) {
        super(EvaporationPans.EVAPORATING, params);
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
    protected int getMaxInputCount() {
        return 0;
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
