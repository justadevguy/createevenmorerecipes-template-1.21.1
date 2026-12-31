package com.more_recipes.even_more_recipes.frontier2.wood;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Base of the woodworking benches' recipes (chipping, planing, coopering, dressing): up to {@code maxIn} item entries (a
 * repeated entry is a count), no fluids, up to two item results; Create's standard processing JSON, {@code processing_time}
 * in ticks at 16 RPM. The machine matches by its own inventories, not through a recipe input.
 */
public abstract class BenchRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    private final int maxIn;

    protected BenchRecipe(WorkshopRecipeType type, ProcessingRecipeParams params, int maxIn) {
        super(type, params);
        this.maxIn = maxIn;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("A bench recipe needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return maxIn;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
