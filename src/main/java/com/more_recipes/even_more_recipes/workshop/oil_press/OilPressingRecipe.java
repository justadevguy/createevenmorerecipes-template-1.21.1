package com.more_recipes.even_more_recipes.workshop.oil_press;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Oil pressing ({@code createevenmorerecipes:oil_pressing}): one item in, one fluid out (Plant Oil), plus up to two
 * optional (chanced) item byproducts. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class OilPressingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public OilPressingRecipe(ProcessingRecipeParams params) {
        super(OilPresses.OIL_PRESSING, params);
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
        if (ingredients.size() != 1)
            errors.add("Oil pressing needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (fluidResults.size() != 1)
            errors.add("Oil pressing needs exactly one fluid result, not " + fluidResults.size() + ".");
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
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
