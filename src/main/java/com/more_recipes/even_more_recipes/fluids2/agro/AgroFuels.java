package com.more_recipes.even_more_recipes.fluids2.agro;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;

/**
 * The renewable fuel rows of the Biorefinery (Fluid Expansion II X4), all one line each in their registries:
 * <ul>
 * <li>Gas Turbine ({@code GasTurbineBlockEntity.ticksPerMb} calls {@link #turbineTicks}, burn ticks per mB): Biogas 5, Butanol 12, Bio Jet Fuel 14 (as Jet Fuel).</li>
 * <li>Combustion Engine (burn ticks per mB before the engine's quarter): Bio Jet Fuel 38, Butanol 30 (Jet Fuel is 40).</li>
 * <li>Heat Exchanger (mB per 60 ticks of work, Kindled, no byproduct): Bio Jet Fuel 28 (Jet Fuel is 25), Butanol 30.</li>
 * </ul>
 */
public final class AgroFuels {

    public static final int BIOGAS_TURBINE_TICKS = 5;
    public static final int BUTANOL_TURBINE_TICKS = 12;
    public static final int BIO_JET_TURBINE_TICKS = 14;
    public static final int BIO_JET_BURN_PER_MB = 38;
    public static final int BUTANOL_BURN_PER_MB = 30;
    public static final int BIO_JET_EXCHANGER_DRAIN = 28;
    public static final int BUTANOL_EXCHANGER_DRAIN = 30;

    private AgroFuels() {}

    /** Gas Turbine burn ticks per mB of an Agro fuel, 0 if it is none. */
    public static int turbineTicks(Fluid fluid) {
        String path = BuiltInRegistries.FLUID.getKey(fluid).getPath();
        if (path.startsWith("flowing_"))
            path = path.substring("flowing_".length());
        return switch (path) {
            case "biogas" -> BIOGAS_TURBINE_TICKS;
            case "butanol" -> BUTANOL_TURBINE_TICKS;
            case "bio_jet_fuel" -> BIO_JET_TURBINE_TICKS;
            default -> 0;
        };
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        CombustionFluidFuel.register(Fluids2.BIO_JET_FUEL.source(), BIO_JET_BURN_PER_MB, false);
        CombustionFluidFuel.register(Fluids2.BUTANOL.source(), BUTANOL_BURN_PER_MB, false);
        HeatExchangerFuel.register("bio_jet_fuel", HeatExchangerFuel.of(Fluids2.BIO_JET_FUEL.source()), HeatLevel.KINDLED,
            BIO_JET_EXCHANGER_DRAIN);
        HeatExchangerFuel.register("butanol", HeatExchangerFuel.of(Fluids2.BUTANOL.source()), HeatLevel.KINDLED,
            BUTANOL_EXCHANGER_DRAIN);
    }
}
