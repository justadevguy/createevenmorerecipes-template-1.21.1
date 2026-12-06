package com.more_recipes.even_more_recipes.foundry.gas;

import com.more_recipes.even_more_recipes.foundry.FoundryFluids;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

/**
 * Coke Oven Gas (Foundry F11): the second output of the Coke Oven. Besides the Hot Blast Stove (which takes it by id) it
 * is regular Blaze Burner / Bellows fuel (100 mB = 300 ticks, never Superheated) and burns in the Flare Stack (fluid tag
 * {@code createevenmorerecipes:flare_fuels}). The numbers are copied by hand into the lang and the guide.
 */
public final class CokeOvenGas {

    public static final int BURNER_FUEL_AMOUNT = 100;
    public static final int BURNER_TICKS = 300;

    private CokeOvenGas() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        BurnerFluidFuel.register(FoundryFluids.COKE_OVEN_GAS.source(), BURNER_FUEL_AMOUNT, BURNER_TICKS);
    }
}
