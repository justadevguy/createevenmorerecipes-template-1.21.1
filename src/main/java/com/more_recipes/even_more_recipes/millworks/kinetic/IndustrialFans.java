package com.more_recipes.even_more_recipes.millworks.kinetic;

import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;

/**
 * Industrial Fan numbers and helpers. The Industrial Fan is Create's Encased Fan under its own block entity type with
 * {@value #RANGE_PERCENT} percent of the range, {@value #PROCESSING_MULTIPLIER}x processing speed and
 * {@value #STRESS_MULTIPLIER}x the stress. The processing speed is applied through
 * {@code FanBoost.multiplierFor} (this mod's own Fan Extension hook), so no Create method is patched.
 */
public final class IndustrialFans {

    /** Percent of a fan's range (push and pull). Quoted in lang text. */
    public static final int RANGE_PERCENT = 150;
    /** Items in the current process this many times as fast (multiplied with a Fan Extension's boost). */
    public static final int PROCESSING_MULTIPLIER = 2;
    /** Stress impact compared with Create's Encased Fan. */
    public static final int STRESS_MULTIPLIER = 2;

    private IndustrialFans() {}

    /** The processing multiplier of an air current source: 2 for an Industrial Fan, else 1. */
    public static int processingMultiplier(IAirCurrentSource source) {
        return source instanceof IndustrialFanBlockEntity ? PROCESSING_MULTIPLIER : 1;
    }
}
