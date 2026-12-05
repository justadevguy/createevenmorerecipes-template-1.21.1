package com.more_recipes.even_more_recipes.ore_processing;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Output room checks shared by the machines with the Centrifuge's stall rule (Centrifuge, Flotation Cell): a run
 * completes only if ALL of its results fit, otherwise the machine stalls without consuming anything.
 */
public final class ProcessingOutputs {

    private ProcessingOutputs() {}

    /**
     * Where the fluid results would end up: the new contents of the two output tanks, or null if they don't all fit.
     * A result goes into the tank that already holds that fluid, else into an empty one.
     */
    public static @Nullable FluidStack[] routeFluids(FluidTank outputA, FluidTank outputB, List<FluidStack> results) {
        FluidStack[] tanks = {outputA.getFluid().copy(), outputB.getFluid().copy()};
        int capacity = outputA.getCapacity();
        for (FluidStack result : results) {
            int target = -1;
            for (int i = 0; i < 2 && target < 0; i++)
                if (!tanks[i].isEmpty() && FluidStack.isSameFluidSameComponents(tanks[i], result))
                    target = i;
            for (int i = 0; i < 2 && target < 0; i++)
                if (tanks[i].isEmpty())
                    target = i;
            if (target < 0 || tanks[target].getAmount() + result.getAmount() > capacity)
                return null;
            if (tanks[target].isEmpty())
                tanks[target] = result.copy();
            else
                tanks[target].grow(result.getAmount());
        }
        return tanks;
    }

    /** True if every stack fits into the inventory together (nothing is inserted). */
    public static boolean itemsFit(ItemStackHandler inventory, List<ItemStack> items) {
        ItemStackHandler test = new ItemStackHandler(inventory.getSlots());
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            test.setStackInSlot(slot, inventory.getStackInSlot(slot).copy());
        for (ItemStack stack : items)
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copy(), false).isEmpty())
                return false;
        return true;
    }
}
