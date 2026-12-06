package com.more_recipes.even_more_recipes.frontier.still;

import java.util.List;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Pot distilling ({@code createevenmorerecipes:pot_distilling}): exactly one fluid ingredient, up to two fluid results
 * and one (optionally chanced) item result. Create's standard processing JSON; {@code processing_time} is in ticks
 * (the Pot Still makes 1 tick of progress per tick, the Compressed one 2) and {@code heat_requirement} is none, heated
 * or superheated as usual. The Still matches by its input tank, not through the item-based {@code matches}.
 */
public class PotDistillingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 100;

    public PotDistillingRecipe(ProcessingRecipeParams params) {
        super(PotStills.POT_DISTILLING, params);
    }

    /** The input fluid ingredient. */
    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    /** True if the tank content holds one run's fluid. */
    public boolean matchesFluid(FluidStack stack) {
        return !stack.isEmpty() && !fluidIngredients.isEmpty() && fluidInput().test(stack);
    }

    /** The heat condition to test and show. */
    public HeatCondition heat() {
        return requiredHeat;
    }

    /** True if a burner at this level gives the heat the recipe asks for. */
    public boolean heatSatisfied(HeatLevel level) {
        return requiredHeat.testBlazeBurner(level);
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
            errors.add("Pot distilling needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (!ingredients.isEmpty())
            errors.add("Pot distilling takes no item ingredients.");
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
        return 2;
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
