package com.more_recipes.even_more_recipes.ore_processing.centrifuge;

import java.util.List;

import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Centrifuging: one fluid in, up to 4 (optionally chanced) items and 2 fluids out. Create's standard processing JSON
 * with no item ingredients; {@code processing_time} is in ticks at 64 RPM. The Centrifuge matches it by its input
 * tank (see {@link #matches(FluidStack)}), not through the item-based {@code matches}.
 */
public class CentrifugingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 200;

    public CentrifugingRecipe(ProcessingRecipeParams params) {
        super(BulkRecipeTypes.CENTRIFUGING, params);
    }

    /** The Centrifuge's input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    /** True if the tank content is this recipe's fluid and holds at least one run's worth. */
    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && input().test(stack);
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
            errors.add("Centrifuging needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        return errors;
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
        return 2;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
