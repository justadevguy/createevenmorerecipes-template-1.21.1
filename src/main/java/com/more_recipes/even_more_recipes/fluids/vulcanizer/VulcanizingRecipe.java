package com.more_recipes.even_more_recipes.fluids.vulcanizer;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Vulcanizing ({@code createevenmorerecipes:vulcanizing}), the Vulcanizer: 1 to 9 item ingredients (a repeated entry is
 * a count), at most one fluid ingredient, up to 3 items out, {@code processing_time} in ticks and a
 * {@code heat_requirement}. The Vulcanizer matches by its slots and tank, not through {@code matches}.
 */
public class VulcanizingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 200;

    public VulcanizingRecipe(ProcessingRecipeParams params) {
        super(Vulcanizers.VULCANIZING, params);
    }

    public boolean hasFluidInput() {
        return !fluidIngredients.isEmpty();
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    public HeatCondition heat() {
        return requiredHeat;
    }

    public boolean heatSatisfied(AutoclaveHeat heat) {
        return heat.satisfies(requiredHeat);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** True if the tank holds one run's fluid (always true if the recipe has none). */
    public boolean matchesFluid(FluidStack stack) {
        return !hasFluidInput() || (stack.getAmount() >= fluidInput().amount() && fluidInput().test(stack));
    }

    /** True if the input slots and the tank hold everything one run needs. */
    public boolean matches(IItemHandler items, FluidStack fluid) {
        return matchesFluid(fluid) && ProcessingInputs.matches(ingredients, items);
    }

    /** True if this recipe has an ingredient that takes the stack. */
    public boolean usesItem(ItemStack stack) {
        for (Ingredient ingredient : ingredients)
            if (ingredient.test(stack))
                return true;
        return false;
    }

    /** Takes one run's items out of the slots (call after {@link #matches(IItemHandler, FluidStack)}). */
    public void consume(IItemHandler items) {
        ProcessingInputs.consume(ingredients, items);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Vulcanizing needs at least one item ingredient.");
        if (getRollableResults().isEmpty())
            errors.add("Vulcanizing needs at least one item result.");
        if (!getFluidResults().isEmpty())
            errors.add("Vulcanizing makes no fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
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

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
