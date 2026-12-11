package com.more_recipes.even_more_recipes.fluids2.fuels;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

/** Fluid Expansion II X7: the Combustion Engine and Burner fuel rows of the FE2 fluids (burn ticks per mB like {@code ExpansionFuels}). */
public final class Fe2Fuels {

    public static final int SOUL_OIL_BURN_PER_MB = 20;
    public static final int BUTANOL_BURN_PER_MB = 24;
    public static final int ALGAE_OIL_BURN_PER_MB = 12;
    public static final int BIO_JET_FUEL_BURN_PER_MB = 38;
    public static final int ROCKET_KEROSENE_BURN_PER_MB = 40;
    public static final int LIQUID_METHANE_BURN_PER_MB = 34;
    /** The best fuel of the mod. */
    public static final int LIQUID_HYDROGEN_BURN_PER_MB = 48;
    /** A poor fuel (a pulping by-product). */
    public static final int LIGNIN_LIQUOR_BURN_PER_MB = 4;

    public static final int BURNER_FUEL_AMOUNT = 100;
    /** 90 s per 1000 mB at the Burner's fuel use of 100 mB per refuel. */
    public static final int SOUL_OIL_BURNER_TICKS = 1800;

    /** Gas Turbine burn ticks per mB (Liquid Hydrogen is the best fuel of the Turbine). */
    public static final int BUTANOL_TURBINE_TICKS = 9;
    public static final int BIO_JET_FUEL_TURBINE_TICKS = 14;
    public static final int LIQUID_METHANE_TURBINE_TICKS = 12;
    public static final int ROCKET_KEROSENE_TURBINE_TICKS = 16;
    public static final int LIQUID_HYDROGEN_TURBINE_TICKS = 16;

    private Fe2Fuels() {}

    private static boolean is(net.minecraft.world.level.material.Fluid f, com.more_recipes.even_more_recipes.fluids.ExpansionFluid x) {
        return f == x.source().get() || f == x.flowing().get();
    }

    /** The Gas Turbine's burn ticks per mB of one of the FE2 fuels (0 if it is none). */
    public static int turbineTicks(net.minecraft.world.level.material.Fluid f) {
        if (is(f, Fluids2.BUTANOL)) return BUTANOL_TURBINE_TICKS;
        if (is(f, Fluids2.BIO_JET_FUEL)) return BIO_JET_FUEL_TURBINE_TICKS;
        if (is(f, Fluids2.LIQUID_METHANE)) return LIQUID_METHANE_TURBINE_TICKS;
        if (is(f, Fluids2.ROCKET_KEROSENE)) return ROCKET_KEROSENE_TURBINE_TICKS;
        if (is(f, Fluids2.LIQUID_HYDROGEN)) return LIQUID_HYDROGEN_TURBINE_TICKS;
        return 0;
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        CombustionFluidFuel.register(Fluids2.SOUL_OIL.source(), SOUL_OIL_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.BUTANOL.source(), BUTANOL_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.ALGAE_OIL.source(), ALGAE_OIL_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.BIO_JET_FUEL.source(), BIO_JET_FUEL_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.ROCKET_KEROSENE.source(), ROCKET_KEROSENE_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.LIQUID_METHANE.source(), LIQUID_METHANE_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.LIQUID_HYDROGEN.source(), LIQUID_HYDROGEN_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.LIGNIN_LIQUOR.source(), LIGNIN_LIQUOR_BURN_PER_MB, false);

        BurnerFluidFuel.register(Fluids2.SOUL_OIL.source(), BURNER_FUEL_AMOUNT, SOUL_OIL_BURNER_TICKS);
    }
}
