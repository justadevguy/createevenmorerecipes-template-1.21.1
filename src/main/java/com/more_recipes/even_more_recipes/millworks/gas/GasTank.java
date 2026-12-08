package com.more_recipes.even_more_recipes.millworks.gas;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A tank that only holds {@code #createevenmorerecipes:lamp_gases} and tells its owner when the contents change. */
public class GasTank extends FluidTank {

    private final Runnable onChange;

    public GasTank(int capacity, Runnable onChange) {
        super(capacity, stack -> stack.is(GasWorks.LAMP_GASES));
        this.onChange = onChange;
    }

    @Override
    protected void onContentsChanged() {
        onChange.run();
    }

    /** Pipes and automation may fill it but never take the gas back out (the lamp burns it). */
    public static final class FillOnly implements IFluidHandler {
        private final IFluidHandler inner;

        public FillOnly(IFluidHandler inner) {
            this.inner = inner;
        }

        @Override
        public int getTanks() {
            return inner.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return inner.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return inner.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return inner.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return inner.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
