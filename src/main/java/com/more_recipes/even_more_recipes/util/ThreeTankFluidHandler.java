package com.more_recipes.even_more_recipes.util;

import java.util.function.Predicate;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The outside view of a machine with three tanks: [0] input (fill only, and only a fluid a recipe uses, or the one
 * already inside), [1] and [2] outputs (drain only). An input no recipe takes (e.g. after a reload) can be drained so
 * it never jams.
 */
public final class ThreeTankFluidHandler implements IFluidHandler {

    private final FluidTank input;
    private final FluidTank outputA;
    private final FluidTank outputB;
    private final Predicate<FluidStack> isRecipeFluid;

    public ThreeTankFluidHandler(FluidTank input, FluidTank outputA, FluidTank outputB,
                                 Predicate<FluidStack> isRecipeFluid) {
        this.input = input;
        this.outputA = outputA;
        this.outputB = outputB;
        this.isRecipeFluid = isRecipeFluid;
    }

    private boolean accepts(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        FluidTank in = input;
        if (!in.isEmpty())
            return FluidStack.isSameFluidSameComponents(in.getFluid(), stack);
        return isRecipeFluid.test(stack);
    }

    private boolean inputStuck() {
        FluidTank in = input;
        return !in.isEmpty() && !isRecipeFluid.test(in.getFluid());
    }

    @Override
    public int getTanks() {
        return 3;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return (tank == 0 ? input : tank == 1 ? outputA : outputB).getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return input.getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && accepts(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return accepts(resource) ? input.fill(resource, action) : 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty())
            return FluidStack.EMPTY;
        for (int i = 1; i <= 2; i++) {
            FluidStack drained = (i == 1 ? outputA : outputB).drain(resource, action);
            if (!drained.isEmpty())
                return drained;
        }
        return inputStuck() ? input.drain(resource, action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (int i = 1; i <= 2; i++) {
            FluidStack drained = (i == 1 ? outputA : outputB).drain(maxDrain, action);
            if (!drained.isEmpty())
                return drained;
        }
        return inputStuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
    }
}
