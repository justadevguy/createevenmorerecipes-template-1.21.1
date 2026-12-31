package com.more_recipes.even_more_recipes.logistics2.fluid;

import org.jetbrains.annotations.Nullable;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** A block that reads a tank: the Fluid Packager, the Tank Port and the Tank Level Gauge (for the Display Source). */
public interface TankReadout {

    @Nullable
    IFluidHandler tank();

    /** The first non-empty tank's fluid, and the amount and capacity summed over every tank of the handler. */
    record Reading(FluidStack fluid, long amount, long capacity) {
        public static final Reading NONE = new Reading(FluidStack.EMPTY, 0, 0);

        /** 0-100, rounded down; 100 only when full. */
        public int percent() {
            return capacity <= 0 ? 0 : (int) Math.min(100, amount * 100 / capacity);
        }
    }

    static Reading read(@Nullable IFluidHandler handler) {
        if (handler == null)
            return Reading.NONE;
        FluidStack fluid = FluidStack.EMPTY;
        long amount = 0;
        long capacity = 0;
        for (int i = 0; i < handler.getTanks(); i++) {
            FluidStack inTank = handler.getFluidInTank(i);
            capacity += handler.getTankCapacity(i);
            amount += inTank.getAmount();
            if (fluid.isEmpty() && !inTank.isEmpty())
                fluid = inTank.copy();
        }
        return new Reading(fluid, amount, capacity);
    }

    static String mb(long amount) {
        return String.format("%,d", amount);
    }
}
