package com.more_recipes.even_more_recipes.fluids.cylinder;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/** The item fluid handler of a Gas Cylinder: the Canisters' component, but only gases go in. */
public class GasCylinderHandler extends FluidHandlerItemStack {

    public GasCylinderHandler(ItemStack container, int capacity) {
        super(Canisters.FLUID_CONTENT, container, capacity);
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return !fluid.isEmpty() && FluidHazards.isGas(fluid);
    }
}
