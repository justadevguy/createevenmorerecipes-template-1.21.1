package com.more_recipes.even_more_recipes.redstone.recipe;

import java.util.List;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Amalgamating ({@code createevenmorerecipes:amalgamating}), the Amalgamator: 1 to 4 item ingredients (a repeated
 * entry is a count), exactly one fluid ingredient, 1 to 2 (optionally chanced) item results, {@code processing_time}
 * in ticks at 32 RPM. The machine matches by its own slots and tank.
 */
public class AmalgamatingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 160;
    public static final int MAX_INGREDIENTS = 4;

    public AmalgamatingRecipe(ProcessingRecipeParams params) {
        super(RedstoneSynthesis.AMALGAMATING, params);
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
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
        if (ingredients.isEmpty())
            errors.add("Amalgamating needs at least one item ingredient.");
        if (fluidIngredients.size() != 1)
            errors.add("Amalgamating needs exactly one fluid ingredient.");
        if (getRollableResults().isEmpty())
            errors.add("Amalgamating needs at least one item result.");
        if (!fluidResults.isEmpty())
            errors.add("Amalgamating has no fluid results.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return MAX_INGREDIENTS;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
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
