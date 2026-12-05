package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Distilling ({@code createevenmorerecipes:distilling}): Create's standard processing JSON with exactly one fluid
 * ingredient, no item ingredients, 1 to 3 fluid results and up to 2 item results, {@code processing_time} in ticks
 * (progress is 1 per tick) and a {@code heat_requirement}. The fluid results are ordered by tower level: result k goes
 * to the k-th Distillation Segment above the column base, and a result whose level has no segment is not produced.
 * The Distillation Column matches it by its input tank ({@link #matches(FluidStack)}), not through the item-based
 * {@code matches}.
 */
public class DistillingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 200;
    public static final int MAX_LEVELS = 3;

    public DistillingRecipe(ProcessingRecipeParams params) {
        super(Distillation.DISTILLING, params);
    }

    /** The input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    /** True if the tank content is this recipe's fluid and holds at least one run's worth. */
    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && input().test(stack);
    }

    /** True if the fluid (of any amount) is this recipe's input. */
    public boolean takes(FluidStack stack) {
        return !stack.isEmpty() && input().ingredient().test(stack);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** The lowest tower level (segment count) at which every fluid result is produced. */
    public int fullHeight() {
        return fluidResults.size();
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Distilling needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (fluidResults.isEmpty())
            errors.add("Distilling needs at least one fluid result.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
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
        return MAX_LEVELS;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
