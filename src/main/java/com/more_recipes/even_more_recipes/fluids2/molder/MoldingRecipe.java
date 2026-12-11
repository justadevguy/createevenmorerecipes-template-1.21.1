package com.more_recipes.even_more_recipes.fluids2.molder;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Injection molding ({@code createevenmorerecipes:injection_molding}, Injection Molder) and layup
 * ({@code createevenmorerecipes:layup}, Fiberglass Layup Table): fluid and item ingredients in, ITEMS out (no fluid
 * result). Create's standard processing JSON like {@link BrewingRecipe}. An item ingredient that is a mould
 * ({@link Molding#isMould}) is needed but never used up.
 */
public class MoldingRecipe extends BrewingRecipe {

    public MoldingRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params) {
        super(type, params);
    }

    @Override
    protected boolean needsFluidResult() {
        return false;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    /** True if this item ingredient is a mould (kept by the machine). */
    public static boolean isMouldIngredient(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0)
            return false;
        for (ItemStack stack : items)
            if (!Molding.isMould(stack))
                return false;
        return true;
    }

    /** The item ingredients one run uses up (every one but the moulds). */
    public List<Ingredient> consumedIngredients() {
        List<Ingredient> out = new ArrayList<>();
        for (Ingredient ingredient : getIngredients())
            if (!isMouldIngredient(ingredient))
                out.add(ingredient);
        return out;
    }
}
