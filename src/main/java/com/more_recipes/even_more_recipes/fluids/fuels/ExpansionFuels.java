package com.more_recipes.even_more_recipes.fluids.fuels;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

/**
 * Fluid Expansion F8b: the fuel tables of the new fluids (no blocks of their own), like {@code IndustryFuels}.
 * <ul>
 * <li>Combustion Engines ({@link CombustionFluidFuel}, burn ticks per mB before the engine's 1/4, normal RPM): Diesel
 * 30, Gasoline 36, LPG 32, Methanol 14, Fish Oil 10.</li>
 * <li>Heat Exchanger ({@link HeatExchangerFuel}, mB per 60 ticks of work, no byproduct): LPG Seething 25, Coal Gas
 * Heated 30, Wood Gas Heated 40, Diesel Heated 20.</li>
 * <li>Blaze Burners, Bellows, Kettle, Kiln, Pipe Heater ({@link BurnerFluidFuel}, 100 mB keep a burner Kindled for
 * N ticks): Diesel 1500, Methanol 700, Fish Oil 500, Wood Gas 600; regular fuel, never superheats.</li>
 * </ul>
 * The numbers are copied by hand into the lang (JEI info pages): update both together.
 */
public final class ExpansionFuels {

    public static final int DIESEL_BURN_PER_MB = 30;
    public static final int GASOLINE_BURN_PER_MB = 36;
    public static final int LPG_BURN_PER_MB = 32;
    public static final int METHANOL_BURN_PER_MB = 14;
    public static final int FISH_OIL_BURN_PER_MB = 10;

    public static final int LPG_EXCHANGER_DRAIN = 25;
    public static final int COAL_GAS_EXCHANGER_DRAIN = 30;
    public static final int WOOD_GAS_EXCHANGER_DRAIN = 40;
    public static final int DIESEL_EXCHANGER_DRAIN = 20;

    public static final int BURNER_FUEL_AMOUNT = 100;
    public static final int DIESEL_BURNER_TICKS = 1500;
    public static final int METHANOL_BURNER_TICKS = 700;
    public static final int FISH_OIL_BURNER_TICKS = 500;
    public static final int WOOD_GAS_BURNER_TICKS = 600;

    public static final int BUNKER_BURNER_TICKS = 1800;
    public static final int BUNKER_EXCHANGER_DRAIN = 15;

    private ExpansionFuels() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        CombustionFluidFuel.register(ExpansionFluids.DIESEL.source(), DIESEL_BURN_PER_MB, false);
        CombustionFluidFuel.register(ExpansionFluids.GASOLINE.source(), GASOLINE_BURN_PER_MB, false);
        CombustionFluidFuel.register(ExpansionFluids.LPG.source(), LPG_BURN_PER_MB, false);
        CombustionFluidFuel.register(ExpansionFluids.METHANOL.source(), METHANOL_BURN_PER_MB, false);
        CombustionFluidFuel.register(ExpansionFluids.FISH_OIL.source(), FISH_OIL_BURN_PER_MB, false);

        HeatExchangerFuel.register("lpg", HeatExchangerFuel.of(ExpansionFluids.LPG.source()), HeatLevel.SEETHING,
            LPG_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("coal_gas", HeatExchangerFuel.of(ExpansionFluids.COAL_GAS.source()),
            HeatLevel.KINDLED, COAL_GAS_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("wood_gas", HeatExchangerFuel.of(ExpansionFluids.WOOD_GAS.source()),
            HeatLevel.KINDLED, WOOD_GAS_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("diesel", HeatExchangerFuel.of(ExpansionFluids.DIESEL.source()),
            HeatLevel.KINDLED, DIESEL_EXCHANGER_DRAIN);

        HeatExchangerFuel.register("bunker_fuel", HeatExchangerFuel.of(ExpansionFluids.BUNKER_FUEL.source()),
            HeatLevel.KINDLED, BUNKER_EXCHANGER_DRAIN);
        BurnerFluidFuel.register(ExpansionFluids.BUNKER_FUEL.source(), BURNER_FUEL_AMOUNT, BUNKER_BURNER_TICKS);
        BurnerFluidFuel.register(ExpansionFluids.DIESEL.source(), BURNER_FUEL_AMOUNT, DIESEL_BURNER_TICKS);
        BurnerFluidFuel.register(ExpansionFluids.METHANOL.source(), BURNER_FUEL_AMOUNT, METHANOL_BURNER_TICKS);
        BurnerFluidFuel.register(ExpansionFluids.FISH_OIL.source(), BURNER_FUEL_AMOUNT, FISH_OIL_BURNER_TICKS);
        BurnerFluidFuel.register(ExpansionFluids.WOOD_GAS.source(), BURNER_FUEL_AMOUNT, WOOD_GAS_BURNER_TICKS);
    }
}
