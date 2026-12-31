package com.more_recipes.even_more_recipes.gasworks;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.level.material.Fluid;

/**
 * Propane, Butane and Isobutane as Combustion Engine (burn ticks per mB) and Heat Exchanger (mB per 60 ticks) fuel.
 * The Gas Turbine grades are in {@link #turbineTicks}.
 */
public final class GasFuels {

    private GasFuels() {}

    static void register() {
        fuel("propane", ExpansionFluids.PROPANE, 24, 38);
        fuel("butane", ExpansionFluids.BUTANE, 28, 34);
        fuel("isobutane", ExpansionFluids.ISOBUTANE, 30, 32);
    }

    private static void fuel(String id, ExpansionFluid fluid, int engineTicks, int exchangerDrain) {
        CombustionFluidFuel.register(fluid.source(), engineTicks, false);
        HeatExchangerFuel.register(id, HeatExchangerFuel.of(fluid.source()), HeatLevel.KINDLED, exchangerDrain);
    }

    /** Gas Turbine ticks per mB of a light gas, or 0. */
    public static int turbineTicks(Fluid f) {
        if (is(f, ExpansionFluids.METHANE))
            return 7;
        if (is(f, ExpansionFluids.ETHANE))
            return 8;
        if (is(f, ExpansionFluids.PROPANE))
            return 10;
        if (is(f, ExpansionFluids.BUTANE) || is(f, ExpansionFluids.ISOBUTANE))
            return 11;
        return 0;
    }

    private static boolean is(Fluid f, ExpansionFluid fluid) {
        return f == fluid.source().get() || f == fluid.flowing().get();
    }
}
