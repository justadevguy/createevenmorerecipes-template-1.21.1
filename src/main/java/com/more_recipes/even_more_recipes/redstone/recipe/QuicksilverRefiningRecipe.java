package com.more_recipes.even_more_recipes.redstone.recipe;

import java.util.List;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Quicksilver refining ({@code createevenmorerecipes:quicksilver_refining}), the Mercury Still: exactly one fluid in,
 * exactly one fluid out, {@code processing_time} in ticks and {@code heat_requirement}. Create's standard JSON.
 */
public class QuicksilverRefiningRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 200;

    public QuicksilverRefiningRecipe(ProcessingRecipeParams params) {
        super(RedstoneSynthesis.QUICKSILVER_REFINING, params);
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    public FluidStack fluidResult() {
        return fluidResults.get(0);
    }

    public HeatCondition heat() {
        return requiredHeat;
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
            errors.add("Quicksilver refining needs exactly one fluid ingredient.");
        if (fluidResults.size() != 1)
            errors.add("Quicksilver refining needs exactly one fluid result.");
        if (!ingredients.isEmpty() || !getRollableResults().isEmpty())
            errors.add("Quicksilver refining takes and gives no items.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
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

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
