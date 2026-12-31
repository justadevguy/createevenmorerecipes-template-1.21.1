package com.more_recipes.even_more_recipes.fluidindustry.heat;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Two tanks as one handler on every side: pipes fill the input (tank 0) and drain the output (tank 1). */
record LoopFluidHandler(FluidTank in, FluidTank out) implements IFluidHandler {

    @Override
    public int getTanks() {
        return 2;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return (tank == 0 ? in : out).getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return (tank == 0 ? in : out).getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && in.isFluidValid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return in.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return out.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return out.drain(maxDrain, action);
    }
}
