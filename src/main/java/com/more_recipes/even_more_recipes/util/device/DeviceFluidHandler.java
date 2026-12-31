package com.more_recipes.even_more_recipes.util.device;

import java.util.List;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Fills only the input tanks (one tank per fluid) and drains only the output tanks. */
record DeviceFluidHandler(List<FluidTank> inputs, List<FluidTank> outputs) implements IFluidHandler {
    private FluidTank tank(int index) {
        return index < inputs.size() ? inputs.get(index) : outputs.get(index - inputs.size());
    }

    @Override
    public int getTanks() {
        return inputs.size() + outputs.size();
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
        return index < inputs.size() && inputs.get(index).isFluidValid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        for (FluidTank tank : inputs)
            if (FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                return tank.fill(resource, action);
        for (FluidTank tank : inputs)
            if (tank.isEmpty() && tank.isFluidValid(resource))
                return tank.fill(resource, action);
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        for (FluidTank tank : outputs)
            if (FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                return tank.drain(resource, action);
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (FluidTank tank : outputs)
            if (!tank.isEmpty())
                return tank.drain(maxDrain, action);
        return FluidStack.EMPTY;
    }
}
