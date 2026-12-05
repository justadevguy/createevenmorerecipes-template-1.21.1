package com.more_recipes.even_more_recipes.industry.crucible;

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
 * Crucible smelting ({@code createevenmorerecipes:crucible_smelting}): 1 to 9 item ingredients (a repeated entry is a
 * count), at most one fluid ingredient, up to 4 (optionally chanced) items and 2 fluids out. Create's standard
 * processing JSON; {@code processing_time} is in ticks (the Crucible makes 1 tick of progress per tick, the
 * Compressed one 2) and {@code heat_requirement} is none, heated or superheated as usual. The Crucible matches a
 * recipe by its input slots and tank, not through the item-based {@code matches}.
 */
public class CrucibleSmeltingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 100;

    public CrucibleSmeltingRecipe(ProcessingRecipeParams params) {
        super(Crucibles.SMELTING, params);
    }

    /** True if the recipe also takes a fluid from the input tank. */
    public boolean hasFluidInput() {
        return !fluidIngredients.isEmpty();
    }

    /** The input fluid ingredient; only valid when {@link #hasFluidInput()}. */
    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    /** The heat condition to test and show. */
    public HeatCondition heat() {
        return requiredHeat;
    }

    /** True if the heat under the Crucible is enough to run the recipe. */
    public boolean heatSatisfied(AutoclaveHeat heat) {
        return heat.satisfies(requiredHeat);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** True if the tank content satisfies the recipe's fluid ingredient (always true if it has none). */
    public boolean matchesFluid(FluidStack stack) {
        return !hasFluidInput() || (!stack.isEmpty() && fluidInput().test(stack));
    }

    /** True if the input slots and the tank hold everything one run needs. */
    public boolean matches(IItemHandler items, FluidStack fluid) {
        return matchesFluid(fluid) && ProcessingInputs.matches(ingredients, items);
    }

    /** True if this recipe has an ingredient that takes the stack (of any amount). */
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
            errors.add("Crucible smelting needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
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

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
