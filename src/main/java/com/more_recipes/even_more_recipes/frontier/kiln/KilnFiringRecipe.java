package com.more_recipes.even_more_recipes.frontier.kiln;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Kiln firing ({@code createevenmorerecipes:kiln_firing}): Create's standard processing JSON. The ingredients are the
 * <b>material</b> (the first entry; the same entry repeated is a count, e.g. four bricks for a Decorated Pot) and
 * optionally one more, different entry, the <b>glaze</b>, which sits in the Kiln's second input slot and is used up
 * one per run. Results: up to two items (chances allowed) and at most one fluid (Creosote). {@code processing_time}
 * is the length of a cycle in ticks at normal speed; a cycle fires up to 8 runs at once (Compressed: 32).
 */
public class KilnFiringRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    /** Cached by {@link #materialCount()} (0 until first asked, at run time, when tags are bound). */
    private int materialCount;

    public KilnFiringRecipe(ProcessingRecipeParams params) {
        super(PotteryKilns.KILN_FIRING, params);
    }

    /** How many of the first ingredient one run takes (its leading, identical entries). */
    public int materialCount() {
        if (materialCount > 0)
            return materialCount;
        int n = 1;
        if (!ingredients.isEmpty())
            while (n < ingredients.size() && same(ingredients.get(0), ingredients.get(n)))
                n++;
        return materialCount = n;
    }

    public Ingredient material() {
        return ingredients.get(0);
    }

    /** The glaze ingredient (one per run), or null if the recipe uses none. */
    public @Nullable Ingredient glaze() {
        int n = materialCount();
        return n < ingredients.size() ? ingredients.get(n) : null;
    }

    /** The fluid one run gives (Creosote; empty if none). */
    public FluidStack fluidResult() {
        return fluidResults.isEmpty() ? FluidStack.EMPTY : fluidResults.get(0);
    }

    private static boolean same(Ingredient a, Ingredient b) {
        ItemStack[] x = a.getItems(), y = b.getItems();
        if (x.length != y.length)
            return false;
        for (int i = 0; i < x.length; i++)
            if (!ItemStack.isSameItemSameComponents(x[i], y[i]))
                return false;
        return true;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Kiln firing needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty())
            errors.add("Kiln firing takes no fluid ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        // Up to 4 of the material and one glaze.
        return 5;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
