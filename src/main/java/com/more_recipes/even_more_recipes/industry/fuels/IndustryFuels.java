package com.more_recipes.even_more_recipes.industry.fuels;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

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
 * </ul>
 * The numbers are copied by hand into the lang (engine tooltip, JEI info pages): update both together.
 */
public final class IndustryFuels {

    public static final int ETHANOL_BURN_PER_MB = 16;
    public static final int NAPHTHA_BURN_PER_MB = 30;
    public static final int BURNER_FUEL_AMOUNT = 100;
    public static final int ETHANOL_BURNER_TICKS = 600;
    public static final int NAPHTHA_BURNER_TICKS = 1000;
    /** mB of boiler water supply each mB of Distilled Water counts as. */
    public static final int DISTILLED_WATER_SUPPLY = 2;

    private IndustryFuels() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        CombustionFluidFuel.register(IndustryFluids.ETHANOL.source(), ETHANOL_BURN_PER_MB, false);
        CombustionFluidFuel.register(IndustryFluids.NAPHTHA.source(), NAPHTHA_BURN_PER_MB, false);
        BurnerFluidFuel.register(IndustryFluids.ETHANOL.source(), BURNER_FUEL_AMOUNT, ETHANOL_BURNER_TICKS);
        BurnerFluidFuel.register(IndustryFluids.NAPHTHA.source(), BURNER_FUEL_AMOUNT, NAPHTHA_BURNER_TICKS);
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
