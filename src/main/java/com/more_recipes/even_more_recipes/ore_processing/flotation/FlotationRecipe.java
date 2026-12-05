package com.more_recipes.even_more_recipes.ore_processing.flotation;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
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
 * Flotation: 1 to 9 item ingredients (a repeated entry is a count) and exactly one fluid in, up to 4 (optionally
 * chanced) items and 2 fluids out. Create's standard processing JSON; {@code processing_time} is in ticks at the
 * reference air speed of 64 RPM. The Flotation Cell matches it by its input slots and tank (see
 * {@link #matches(IItemHandler, FluidStack)}), not through the item-based {@code matches}.
 */
public class FlotationRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 200;

    public FlotationRecipe(ProcessingRecipeParams params) {
        super(BulkRecipeTypes.FLOTATION, params);
    }

    /** The Flotation Cell's input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** True if the tank content is this recipe's fluid and holds at least one run's worth. */
    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && input().test(stack);
    }

    /** True if the input slots and the tank hold everything one run needs. */
    public boolean matches(IItemHandler items, FluidStack fluid) {
        return matches(fluid) && plan(items) != null;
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
        int[] used = plan(items);
        if (used == null)
            return;
        for (int slot = 0; slot < used.length; slot++)
            if (used[slot] > 0)
                items.extractItem(slot, used[slot], false);
    }

    /** How many items each slot gives to the ingredients, or null if some ingredient can't be satisfied. */
    private int @Nullable [] plan(IItemHandler items) {
        int slots = items.getSlots();
        int[] left = new int[slots];
        int[] used = new int[slots];
        for (int slot = 0; slot < slots; slot++)
            left[slot] = items.getStackInSlot(slot).getCount();
        for (Ingredient ingredient : ingredients) {
            int found = -1;
            for (int slot = 0; slot < slots && found < 0; slot++)
                if (left[slot] > 0 && ingredient.test(items.getStackInSlot(slot)))
                    found = slot;
            if (found < 0)
                return null;
            left[found]--;
            used[found]++;
        }
        return used;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Flotation needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (ingredients.isEmpty())
            errors.add("Flotation needs at least one item ingredient.");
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
}
