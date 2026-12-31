package com.more_recipes.even_more_recipes.fluids3.chem;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.level.material.Fluid;

/**
 * Fluid Expansion III chat 2: Syngas and Carbon Monoxide as fuels. Heat Exchanger (Heated, mB per 60 ticks of work), Gas
 * Turbine (ticks of work per mB, hooked from GasTurbineBlockEntity.ticksPerMb) and the fluid-fed Workshop burners (100 mB per
 * fill). The numbers are copied by hand into the lang (info pages) and the guide.
 */
public final class ChemFuels {

    public static final int SYNGAS_EXCHANGER_DRAIN = 35;
    public static final int CARBON_MONOXIDE_EXCHANGER_DRAIN = 45;
    public static final int SYNGAS_TURBINE_TICKS = 5;
    public static final int CARBON_MONOXIDE_TURBINE_TICKS = 4;
    public static final int BURNER_FUEL_AMOUNT = 100;
    public static final int SYNGAS_BURNER_TICKS = 600;
    /** Synthetic Crude (chat 4): burners like a light fuel oil, Heated in the Heat Exchanger. */
    public static final int SYNTHETIC_CRUDE_BURNER_TICKS = 1200;
    public static final int SYNTHETIC_CRUDE_EXCHANGER_DRAIN = 22;

    private ChemFuels() {}

    private static boolean is(Fluid f, com.more_recipes.even_more_recipes.fluids.ExpansionFluid fluid) {
        return f == fluid.source().get() || f == fluid.flowing().get();
    }

    /** Gas Turbine ticks of work per mB, or 0 if the fluid isn't one of ours. */
    public static int turbineTicks(Fluid f) {
        if (is(f, Fluids3.SYNGAS)) return SYNGAS_TURBINE_TICKS;
        if (is(f, Fluids3.CARBON_MONOXIDE)) return CARBON_MONOXIDE_TURBINE_TICKS;
        return 0;
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        HeatExchangerFuel.register("syngas", HeatExchangerFuel.of(Fluids3.SYNGAS.source()), HeatLevel.KINDLED, SYNGAS_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("carbon_monoxide", HeatExchangerFuel.of(Fluids3.CARBON_MONOXIDE.source()), HeatLevel.KINDLED,
            CARBON_MONOXIDE_EXCHANGER_DRAIN);
        BurnerFluidFuel.register(Fluids3.SYNGAS.source(), BURNER_FUEL_AMOUNT, SYNGAS_BURNER_TICKS);
        BurnerFluidFuel.register(Fluids3.SYNTHETIC_CRUDE.source(), BURNER_FUEL_AMOUNT, SYNTHETIC_CRUDE_BURNER_TICKS);
        HeatExchangerFuel.register("synthetic_crude", HeatExchangerFuel.of(Fluids3.SYNTHETIC_CRUDE.source()), HeatLevel.KINDLED,
            SYNTHETIC_CRUDE_EXCHANGER_DRAIN);
    }
}
