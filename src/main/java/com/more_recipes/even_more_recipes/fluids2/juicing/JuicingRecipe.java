package com.more_recipes.even_more_recipes.fluids2.juicing;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Juicing ({@code createevenmorerecipes:juicing}) in the Juice Press: one item (or a count of the same item, a repeated entry) in, one fluid out (a juice or syrup),
 * plus one optional (chanced) item byproduct. Create's standard processing JSON; {@code processing_time} is in ticks at
 * 16 RPM (the Workshop scale).
 */
public class JuicingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public JuicingRecipe(ProcessingRecipeParams params) {
        super(Juicing.JUICING, params);
    }

    public FluidStack fluidResult() {
        return fluidResults.get(0);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Juicing needs an item ingredient (a repeated entry is a count).");
        if (fluidResults.size() != 1)
            errors.add("Juicing needs exactly one fluid result, not " + fluidResults.size() + ".");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 8;
    }

    @Override
    protected int getMaxOutputCount() {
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
