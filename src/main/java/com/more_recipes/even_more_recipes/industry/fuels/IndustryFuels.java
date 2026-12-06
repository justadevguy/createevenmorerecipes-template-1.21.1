package com.more_recipes.even_more_recipes.industry.fuels;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.level.material.Fluid;

/**
 * Industry stage 2's fuels and boosts (no blocks of their own):
 * <ul>
 * <li>Naphtha and Ethanol burn in Combustion Engines ({@link CombustionFluidFuel}: Ethanol 16, Naphtha 30 burn ticks
 * per mB before the engine's 1/4, both at normal RPM) and in Blaze Burners and the Bellows ({@link BurnerFluidFuel}:
 * 100 mB keep a burner Kindled 600 / 1000 ticks).</li>
 * <li>Coolant boosts Combustion Engines (in the engine's own classes).</li>
 * <li>Distilled Water counts double in a boiler ({@link #DISTILLED_WATER_SUPPLY}, applied by
 * {@code mixin/BoilerFluidHandlerMixin}).</li>
 * <li>The Distillation fuels: Fuel Oil (Combustion 24, Burner 1400 ticks per 100 mB), Kerosene (40, 1600) and Fuel Gas
 * (20, 800), all normal-RPM, regular burner fuel. In the Heat Exchanger Fuel Oil is Heated (25 mB per 60 ticks of work,
 * no byproduct) and Fuel Gas Superheated (30 mB, deliberately expensive, no byproduct); Kerosene is no exchanger
 * fuel ({@link HeatExchangerFuel}).</li>
 * </ul>
 * The numbers are copied by hand into the lang (engine tooltip, JEI info pages): update both together.
 */
public final class IndustryFuels {

    public static final int ETHANOL_BURN_PER_MB = 16;
    public static final int NAPHTHA_BURN_PER_MB = 30;
    public static final int FUEL_OIL_BURN_PER_MB = 24;
    public static final int KEROSENE_BURN_PER_MB = 40;
    public static final int FUEL_GAS_BURN_PER_MB = 20;
    public static final int BURNER_FUEL_AMOUNT = 100;
    public static final int ETHANOL_BURNER_TICKS = 600;
    public static final int NAPHTHA_BURNER_TICKS = 1000;
    public static final int FUEL_OIL_BURNER_TICKS = 1400;
    public static final int KEROSENE_BURNER_TICKS = 1600;
    public static final int FUEL_GAS_BURNER_TICKS = 800;
    /** Heat Exchanger: mB drained per 60 ticks of work. */
    public static final int FUEL_OIL_EXCHANGER_DRAIN = 25;
    public static final int FUEL_GAS_EXCHANGER_DRAIN = 30;
    /** mB of boiler water supply each mB of Distilled Water counts as. */
    public static final int DISTILLED_WATER_SUPPLY = 2;

    private IndustryFuels() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        CombustionFluidFuel.register(IndustryFluids.ETHANOL.source(), ETHANOL_BURN_PER_MB, false);
        CombustionFluidFuel.register(IndustryFluids.NAPHTHA.source(), NAPHTHA_BURN_PER_MB, false);
        BurnerFluidFuel.register(IndustryFluids.ETHANOL.source(), BURNER_FUEL_AMOUNT, ETHANOL_BURNER_TICKS);
        BurnerFluidFuel.register(IndustryFluids.NAPHTHA.source(), BURNER_FUEL_AMOUNT, NAPHTHA_BURNER_TICKS);

        CombustionFluidFuel.register(IndustryFluids.FUEL_OIL.source(), FUEL_OIL_BURN_PER_MB, false);
        CombustionFluidFuel.register(IndustryFluids.KEROSENE.source(), KEROSENE_BURN_PER_MB, false);
        CombustionFluidFuel.register(IndustryFluids.FUEL_GAS.source(), FUEL_GAS_BURN_PER_MB, false);
        BurnerFluidFuel.register(IndustryFluids.FUEL_OIL.source(), BURNER_FUEL_AMOUNT, FUEL_OIL_BURNER_TICKS);
        BurnerFluidFuel.register(IndustryFluids.KEROSENE.source(), BURNER_FUEL_AMOUNT, KEROSENE_BURNER_TICKS);
        BurnerFluidFuel.register(IndustryFluids.FUEL_GAS.source(), BURNER_FUEL_AMOUNT, FUEL_GAS_BURNER_TICKS);

        HeatExchangerFuel.register("fuel_oil", HeatExchangerFuel.of(IndustryFluids.FUEL_OIL.source()), HeatLevel.KINDLED,
            FUEL_OIL_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("fuel_gas", HeatExchangerFuel.of(IndustryFluids.FUEL_GAS.source()), HeatLevel.SEETHING,
            FUEL_GAS_EXCHANGER_DRAIN);
    }

    /** True for Distilled Water (which a boiler takes as double water). */
    public static boolean isDistilledWater(Fluid fluid) {
        return fluid.isSame(IndustryFluids.DISTILLED_WATER.source().get());
    }

    /** True for Coolant (a Combustion Engine's coolant tank takes only this). */
    public static boolean isCoolant(Fluid fluid) {
        return fluid.isSame(IndustryFluids.COOLANT.source().get());
    }
}
