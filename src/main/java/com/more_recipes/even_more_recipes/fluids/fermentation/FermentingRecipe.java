package com.more_recipes.even_more_recipes.fluids.fermentation;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Fermenting ({@code createevenmorerecipes:fermenting}) in the Fermentation Vat: item ingredients (one entry = one item),
 * up to two fluid ingredients, up to two fluid results (a gas goes to the gas tank, anything else to the fluid tank) and
 * item results. Create's standard processing JSON; {@code processing_time} is in ticks (the Vat makes 1 per tick).
 */
public class FermentingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 1200;

    public FermentingRecipe(ProcessingRecipeParams params) {
        super(FermentationVats.FERMENTING, params);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public List<SizedFluidIngredient> fluidInputs() {
        return fluidIngredients;
    }

    /** True if the item slots and the two input tanks hold one run's inputs. */
    public boolean canRun(ItemStackHandler items, FluidTank[] tanks) {
        return matchItems(items, false) && matchFluids(tanks, false);
    }

    /** True if this recipe has item inputs and the slots hold one run's (fluids ignored; the Routed row waits on those). */
    public boolean matchesItems(ItemStackHandler items) {
        return !ingredients.isEmpty() && matchItems(items, false);
    }

    /** Takes one run's inputs (call only after {@link #canRun}). */
    public void consume(ItemStackHandler items, FluidTank[] tanks) {
        matchItems(items, true);
        matchFluids(tanks, true);
    }

    private boolean matchItems(ItemStackHandler inv, boolean consume) {
        int[] left = new int[inv.getSlots()];
        for (int s = 0; s < left.length; s++)
            left[s] = inv.getStackInSlot(s).getCount();
        for (Ingredient ingredient : ingredients) {
            boolean found = false;
            for (int s = 0; s < left.length && !found; s++)
                if (left[s] > 0 && ingredient.test(inv.getStackInSlot(s))) {
                    left[s]--;
                    found = true;
                }
            if (!found)
                return false;
        }
        if (consume)
            for (int s = 0; s < left.length; s++) {
                int used = inv.getStackInSlot(s).getCount() - left[s];
                if (used > 0)
                    inv.extractItem(s, used, false);
            }
        return true;
    }

    private boolean matchFluids(FluidTank[] tanks, boolean consume) {
        boolean[] used = new boolean[tanks.length];
        int[] picked = new int[fluidIngredients.size()];
        for (int i = 0; i < picked.length; i++) {
            picked[i] = -1;
            for (int t = 0; t < tanks.length && picked[i] < 0; t++)
                if (!used[t] && fluidIngredients.get(i).test(tanks[t].getFluid())) {
                    used[t] = true;
                    picked[i] = t;
                }
            if (picked[i] < 0)
                return false;
        }
        if (consume)
            for (int i = 0; i < picked.length; i++)
                tanks[picked[i]].drain(fluidIngredients.get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    /** True if some ingredient of this recipe accepts the stack (an item the Vat may take in). */
    public boolean acceptsItem(ItemStack stack) {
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
    protected int getMaxInputCount() {
        return 4;
    }

    @Override
    protected int getMaxOutputCount() {
        return 9;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 2;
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
