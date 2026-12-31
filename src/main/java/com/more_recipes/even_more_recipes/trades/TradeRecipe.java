package com.more_recipes.even_more_recipes.trades;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Base of the recipes of the Trades machines (guide {@code guide/systems/trades.md}): up to {@code maxIn} item entries (a
 * repeated entry is a count), up to {@code maxFluidIn} fluid ingredients (0 or 1), up to two item results; Create's standard
 * processing JSON, {@code processing_time} in ticks at 16 RPM. The machine matches by its own inventories, not through a
 * recipe input.
 */
public abstract class TradeRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    private final int maxIn;
    private final int maxFluidIn;
    private final int maxFluidOut;

    protected TradeRecipe(WorkshopRecipeType type, ProcessingRecipeParams params, int maxIn, int maxFluidIn) {
        this(type, params, maxIn, maxFluidIn, 0);
    }

    /** A bench with an output tank (chat 7's Sand Filter Bed) also takes up to {@code maxFluidOut} fluid results. */
    protected TradeRecipe(WorkshopRecipeType type, ProcessingRecipeParams params, int maxIn, int maxFluidIn, int maxFluidOut) {
        super(type, params);
        this.maxIn = maxIn;
        this.maxFluidIn = maxFluidIn;
        this.maxFluidOut = maxFluidOut;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() && needsItems())
            errors.add("A trade recipe needs at least one item ingredient.");
        return errors;
    }

    /** False for a machine that can run on its fluid alone (the Pasteuriser). */
    protected boolean needsItems() {
        return true;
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
        return maxFluidIn;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return maxFluidOut;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
