package com.more_recipes.even_more_recipes.maintenance;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * What a fluid grade gives back when it is paid (B12): cutting fluids return Spent Oil (x0.5), Coolant and Cryo
 * Coolant Spent Coolant (x1), Chilled Brine Brine (x1), Liquid Nitrogen Nitrogen gas (x4). Registered in common setup;
 * attachments and the Service Bay put it into a return tank and stop granting that grade while the tank can't take it.
 * Oil Cans and mounted Service Bays return nothing. Numbers hand-copied into lang, JEI and the guide.
 */
public final class BuffReturns {

    public record Return(Supplier<Fluid> fluid, float ratio) {}

    private static final Map<BuffGrade, Return> RETURNS = new IdentityHashMap<>();

    private BuffReturns() {}

    public static void register(BuffGrade grade, Supplier<Fluid> fluid, float ratio) {
        RETURNS.put(grade, new Return(fluid, ratio));
    }

    public static @Nullable Return of(@Nullable BuffGrade grade) {
        return grade == null ? null : RETURNS.get(grade);
    }

    /** Whether {@code fluid} is what some grade gives back (the return tanks' filter). */
    public static boolean isReturnFluid(Fluid fluid) {
        for (Return ret : RETURNS.values())
            if (ret.fluid().get() == fluid)
                return true;
        return false;
    }

    /**
     * Whether {@code tank} can take what paying {@code cost} mB of {@code grade} gives back on top of {@code carry}
     * (always true when the grade gives nothing back or there is no tank).
     */
    public static boolean room(@Nullable FluidTank tank, float carry, BuffGrade grade, int cost) {
        Return ret = of(grade);
        if (ret == null || tank == null)
            return true;
        if (!tank.isEmpty() && tank.getFluid().getFluid() != ret.fluid().get())
            return false;
        return tank.getSpace() >= Math.ceil(carry + cost * ret.ratio());
    }

    /** Fills {@code tank} with what paying {@code cost} mB of {@code grade} gives back; returns the new fraction carried. */
    public static float give(@Nullable FluidTank tank, float carry, BuffGrade grade, int cost) {
        Return ret = of(grade);
        if (ret == null || tank == null)
            return carry;
        carry += cost * ret.ratio();
        int whole = (int) carry;
        if (whole > 0) {
            carry -= whole;
            tank.fill(new FluidStack(ret.fluid().get(), whole), IFluidHandler.FluidAction.EXECUTE);
        }
        return carry;
    }
}
