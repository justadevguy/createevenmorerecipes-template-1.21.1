package com.more_recipes.even_more_recipes.oilworks.fuel;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

/**
 * Oil Works S3: the fuel grades of the new fuels, registered next to {@code ExpansionFuels}.
 * <ul>
 * <li>Combustion Engines ({@link CombustionFluidFuel}, burn ticks per mB before the engine's 1/4, normal RPM): Premium
 * Gasoline 44, Jet Fuel 40, Biodiesel 24 (renewable). Gasoline stays 36.</li>
 * <li>Heat Exchanger ({@link HeatExchangerFuel}, mB per 60 ticks of work, Heated, no byproduct): Premium Gasoline 25,
 * Jet Fuel 25, Natural Gas 35.</li>
 * <li>No Blaze Burner fuel: {@code ExpansionFuels} gives none to Gasoline either.</li>
 * </ul>
 * The Gas Turbine's grades (Natural Gas 8, Jet Fuel 14, Kerosene 11, LPG 10 ticks per mB) are in
 * {@code GasTurbineBlockEntity.ticksPerMb}. The numbers are copied by hand into the lang and the guide.
 */
public final class FuelGrades {

    public static final int PREMIUM_GASOLINE_BURN_PER_MB = 44;
    public static final int JET_FUEL_BURN_PER_MB = 40;
    public static final int BIODIESEL_BURN_PER_MB = 24;

    public static final int PREMIUM_GASOLINE_EXCHANGER_DRAIN = 25;
    public static final int JET_FUEL_EXCHANGER_DRAIN = 25;
    public static final int NATURAL_GAS_EXCHANGER_DRAIN = 35;

    private FuelGrades() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        CombustionFluidFuel.register(ExpansionFluids.PREMIUM_GASOLINE.source(), PREMIUM_GASOLINE_BURN_PER_MB, false);
        CombustionFluidFuel.register(ExpansionFluids.JET_FUEL.source(), JET_FUEL_BURN_PER_MB, false);
        CombustionFluidFuel.register(ExpansionFluids.BIODIESEL.source(), BIODIESEL_BURN_PER_MB, false);

        HeatExchangerFuel.register("premium_gasoline", HeatExchangerFuel.of(ExpansionFluids.PREMIUM_GASOLINE.source()),
            HeatLevel.KINDLED, PREMIUM_GASOLINE_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("jet_fuel", HeatExchangerFuel.of(ExpansionFluids.JET_FUEL.source()),
            HeatLevel.KINDLED, JET_FUEL_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("natural_gas", HeatExchangerFuel.of(ExpansionFluids.NATURAL_GAS.source()),
            HeatLevel.KINDLED, NATURAL_GAS_EXCHANGER_DRAIN);
    }
}
