package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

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
}
