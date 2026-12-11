package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The fluids the Hydraulics machines accept, and the fill-only tank view pipes get. */
public final class HydraulicFluids {
    private HydraulicFluids() {}

    public static boolean isHydraulic(Fluid fluid) {
        return fluid.isSame(Fluids2.HYDRAULIC_FLUID.source().get());
    }

    public static boolean isSynthetic(Fluid fluid) {
        return fluid.isSame(Fluids2.SYNTHETIC_HYDRAULIC_FLUID.source().get());
    }

    /** Hydraulic Fluid or Synthetic Hydraulic Fluid. */
    public static boolean isAny(FluidStack stack) {
        return isHydraulic(stack.getFluid()) || isSynthetic(stack.getFluid());
    }

    /** A tank pipes can fill and nothing can drain: the working fluid never leaves a machine. */
    public static final class FillOnly implements IFluidHandler {
        private final FluidTank tank;

        public FillOnly(FluidTank tank) {
            this.tank = tank;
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
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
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
