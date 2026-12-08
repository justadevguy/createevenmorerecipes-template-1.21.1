package com.more_recipes.even_more_recipes.fluids.glass;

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
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Glass melting ({@code createevenmorerecipes:glass_melting}) in the Glass Tank Furnace: 1 to 4 item ingredients (a
 * repeated entry is a count) in, exactly one fluid out. Create's standard processing JSON; {@code processing_time} is in
 * ticks and {@code heat_requirement} is none, heated or superheated. The furnace matches by its slots, not through the
 * item-based {@code matches}.
 */
public class GlassMeltingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 100;

    public GlassMeltingRecipe(ProcessingRecipeParams params) {
        super(GlassTankFurnaces.MELTING, params);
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

    /** The fluid one run makes. */
    public FluidStack result() {
        return fluidResults.get(0);
    }

    public boolean matches(IItemHandler items) {
        return ProcessingInputs.matches(ingredients, items);
    }

    public void consume(IItemHandler items) {
        ProcessingInputs.consume(ingredients, items);
    }

    public boolean usesItem(ItemStack stack) {
        for (Ingredient ingredient : ingredients)
            if (ingredient.test(stack))
                return true;
        return false;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Glass melting needs at least one item ingredient.");
        if (fluidResults.size() != 1)
            errors.add("Glass melting makes exactly one fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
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
