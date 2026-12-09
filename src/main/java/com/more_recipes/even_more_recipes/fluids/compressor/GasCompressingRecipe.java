package com.more_recipes.even_more_recipes.fluids.compressor;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Gas compressing ({@code createevenmorerecipes:gas_compressing}) in the Gas Compressor: one gas in, one result out
 * (a fluid or one item). Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class GasCompressingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public GasCompressingRecipe(ProcessingRecipeParams params) {
        super(GasCompressors.COMPRESSING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Gas compressing needs exactly one fluid ingredient.");
        if (fluidResults.size() + results.size() != 1)
            errors.add("Gas compressing makes exactly one result, a fluid or an item.");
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
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
