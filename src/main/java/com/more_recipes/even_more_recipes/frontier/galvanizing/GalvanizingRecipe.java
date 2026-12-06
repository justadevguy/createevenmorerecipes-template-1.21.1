package com.more_recipes.even_more_recipes.frontier.galvanizing;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Galvanizing ({@code createevenmorerecipes:galvanizing}) in the Galvanizing Vat: ONE item ingredient, ONE fluid
 * ingredient (molten zinc; its amount is the bath used PER ITEM dipped) and ONE item result. Create's standard
 * processing JSON; {@code processing_time} is the length of a dipping cycle in ticks, however many items (up to
 * {@value GalvanizingVatBlockEntity#MAX_BATCH}) are dipped together. The vat matches by its own slots and tank.
 */
public class GalvanizingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public GalvanizingRecipe(ProcessingRecipeParams params) {
        super(GalvanizingVats.GALVANIZING, params);
    }

    /** The vat matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Galvanizing needs exactly one item ingredient.");
        if (fluidIngredients.size() != 1)
            errors.add("Galvanizing needs exactly one fluid ingredient (molten zinc).");
        if (!fluidResults.isEmpty())
            errors.add("Galvanizing has no fluid results.");
        if (getRollableResults().size() != 1)
            errors.add("Galvanizing needs exactly one item result.");
        return errors;
    }

    public Ingredient ingredient() {
        return ingredients.get(0);
    }

    public SizedFluidIngredient bath() {
        return fluidIngredients.get(0);
    }

    /** Millibuckets of molten zinc one dipped item uses. */
    public int bathPerItem() {
        return fluidIngredients.get(0).amount();
    }

    public ItemStack result() {
        return getRollableResults().get(0).getStack();
    }

    /** Ticks one dipping cycle takes. */
    public int time() {
        return processingDuration > 0 ? processingDuration : GalvanizingVatBlockEntity.DEFAULT_TIME;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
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
}
