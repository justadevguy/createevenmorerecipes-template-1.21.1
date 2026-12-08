package com.more_recipes.even_more_recipes.redstone.recipe;

import java.util.List;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Stabilizing ({@code createevenmorerecipes:stabilizing}), the Stabilizing Bath: exactly one item and 1 to 2 fluids in,
 * one item and at most one fluid out, {@code processing_time} in ticks. The bath matches by its own slot and tanks.
 */
public class StabilizingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 200;

    public StabilizingRecipe(ProcessingRecipeParams params) {
        super(RedstoneSynthesis.STABILIZING, params);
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
            errors.add("Stabilizing needs exactly one item ingredient.");
        if (fluidIngredients.isEmpty() || fluidIngredients.size() > 2)
            errors.add("Stabilizing needs 1 to 2 fluid ingredients, not " + fluidIngredients.size() + ".");
        if (getRollableResults().size() != 1)
            errors.add("Stabilizing needs exactly one item result.");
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
        return 2;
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
