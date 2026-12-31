package com.more_recipes.even_more_recipes.workshop.generator;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** An engine's two tanks from outside: fluid goes into the fuel tank (if it burns fluid), out of the exhaust tank. */
record FuelAndExhaust(FluidTank fuel, FluidTank exhaust, boolean burnsFluid) implements IFluidHandler {

    @Override
    public int getTanks() {
        return burnsFluid ? 2 : 1;
    }

    private FluidTank tank(int index) {
        return burnsFluid && index == 0 ? fuel : exhaust;
    }

    @Override
    public FluidStack getFluidInTank(int index) {
        return tank(index).getFluid();
    }

    @Override
    public int getTankCapacity(int index) {
        return tank(index).getCapacity();
    }

    @Override
    public boolean isFluidValid(int index, FluidStack stack) {
        return burnsFluid && index == 0 && fuel.isFluidValid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return burnsFluid ? fuel.fill(resource, action) : 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return exhaust.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return exhaust.drain(maxDrain, action);
    }
}
