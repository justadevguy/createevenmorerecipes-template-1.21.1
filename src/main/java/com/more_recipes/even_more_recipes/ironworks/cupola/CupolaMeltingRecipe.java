package com.more_recipes.even_more_recipes.ironworks.cupola;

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
 * Cupola melting ({@code createevenmorerecipes:cupola_melting}) in the Cupola Furnace:
 * melts Cast Iron Offcuts/scrap into Molten Cast Iron (<=75% by ingot count).
 */
public class CupolaMeltingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 100;

    public CupolaMeltingRecipe(ProcessingRecipeParams params) {
        super(Cupolas.CUPOLA_MELTING, params);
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
    protected int getMaxInputCount() {
        return CupolaFurnaceBlockEntity.INPUT_SLOTS;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }
}
