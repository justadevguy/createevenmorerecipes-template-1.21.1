package com.more_recipes.even_more_recipes.fluids2.agro;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.ChemRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.osmosis.Osmosis;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * The recipe class of the X4 Kettle-family types ({@code digesting}, {@code osmosis}, {@code algae_growing},
 * {@code hydrolyzing}): a {@link ChemRecipe} that may have two fluid results (Biogas + Digestate, Water + Brine) and
 * whose Membrane ingredient is kept by the machine and worn down (1 durability per 8 mB of input fluid) instead.
 */
public class AgroRecipe extends ChemRecipe {

    /** One Membrane lasts 1000 / (1/8) = 8000 mB. */
    public static final int MB_PER_WEAR = 8;

    private final boolean twoOutputs;

    public AgroRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params, boolean heated, boolean twoOutputs) {
        super(type, params, heated);
        this.twoOutputs = twoOutputs;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return twoOutputs ? 2 : 1;
    }

    /** True if every option of this ingredient is a Membrane (kept by the machine, worn down). */
    public static boolean isMembrane(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0)
            return false;
        for (ItemStack stack : items)
            if (!stack.is(Osmosis.MEMBRANE.get()))
                return false;
        return true;
    }

    /** Takes one run's inputs: the fluids, every item but a Membrane, and wears the Membrane. */
    public static void consumeWearing(KettleBlockEntity machine, BrewingRecipe recipe) {
        int[] plan = machine.fluidPlan(recipe);
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        int fluid = 0;
        if (plan != null)
            for (int i = 0; i < plan.length; i++) {
                machine.inputs[plan[i]].drain(wanted.get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
                fluid += wanted.get(i).amount();
            }
        List<Ingredient> used = new ArrayList<>();
        boolean membrane = false;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (isMembrane(ingredient))
                membrane = true;
            else
                used.add(ingredient);
        }
        ProcessingInputs.consume(used, machine.inputInv);
        if (!membrane)
            return;
        int wear = Math.max(1, fluid / MB_PER_WEAR);
        for (int slot = 0; slot < machine.inputInv.getSlots(); slot++) {
            ItemStack stack = machine.inputInv.getStackInSlot(slot);
            if (!stack.is(Osmosis.MEMBRANE.get()))
                continue;
            int damage = stack.getDamageValue() + wear;
            if (damage >= stack.getMaxDamage())
                machine.inputInv.setStackInSlot(slot, ItemStack.EMPTY);
            else
                stack.setDamageValue(damage);
            break;
        }
    }
}
