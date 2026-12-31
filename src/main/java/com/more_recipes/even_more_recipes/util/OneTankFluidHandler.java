package com.more_recipes.even_more_recipes.util;

import java.util.function.Predicate;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The outside fluid view of a one-tank block: either fill-only (pipes put fluid in) or drain-only (pipes take it out).
 * The tank keeps its own validator, so {@code fill} also respects it.
 */
public final class OneTankFluidHandler implements IFluidHandler {

    /** Report the tank's own capacity. */
    private static final int TANK_SIZE = -1;

    private final FluidTank tank;
    private final int capacity;
    private final Predicate<FluidStack> valid;
    private final boolean fillable;

    private OneTankFluidHandler(FluidTank tank, int capacity, Predicate<FluidStack> valid, boolean fillable) {
        this.tank = tank;
        this.capacity = capacity;
        this.valid = valid;
        this.fillable = fillable;
    }

    public static OneTankFluidHandler fillOnly(FluidTank tank) {
        return new OneTankFluidHandler(tank, TANK_SIZE, tank::isFluidValid, true);
    }

    public static OneTankFluidHandler fillOnly(FluidTank tank, Predicate<FluidStack> valid) {
        return new OneTankFluidHandler(tank, TANK_SIZE, valid, true);
    }

    public static OneTankFluidHandler fillOnly(FluidTank tank, int capacity) {
        return new OneTankFluidHandler(tank, capacity, tank::isFluidValid, true);
    }

    public static OneTankFluidHandler fillOnly(FluidTank tank, int capacity, Predicate<FluidStack> valid) {
        return new OneTankFluidHandler(tank, capacity, valid, true);
    }

    public static OneTankFluidHandler drainOnly(FluidTank tank) {
        return new OneTankFluidHandler(tank, TANK_SIZE, stack -> false, false);
    }

    public static OneTankFluidHandler drainOnly(FluidTank tank, int capacity) {
        return new OneTankFluidHandler(tank, capacity, stack -> false, false);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int index) {
        return tank.getFluid();
    }

    @Override
    public int getTankCapacity(int index) {
        return capacity == TANK_SIZE ? tank.getCapacity() : capacity;
    }

    @Override
    public boolean isFluidValid(int index, FluidStack stack) {
        return valid.test(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return fillable ? tank.fill(resource, action) : 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return fillable ? FluidStack.EMPTY : tank.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return fillable ? FluidStack.EMPTY : tank.drain(maxDrain, action);
    }
}
