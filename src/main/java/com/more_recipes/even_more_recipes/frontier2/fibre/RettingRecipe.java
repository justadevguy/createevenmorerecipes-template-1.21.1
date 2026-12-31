package com.more_recipes.even_more_recipes.frontier2.fibre;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Retting ({@code createevenmorerecipes:retting}) in the Retting Tank: up to 6 item ingredients (a repeated entry is a count) and one fluid ingredient (Water) in, up to two item results and one fluid result (Retting Liquor) out. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class RettingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public RettingRecipe(ProcessingRecipeParams params) {
        super(Fibre.RETTING, params);
    }

    /** The machine matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Retting needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 6;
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
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
