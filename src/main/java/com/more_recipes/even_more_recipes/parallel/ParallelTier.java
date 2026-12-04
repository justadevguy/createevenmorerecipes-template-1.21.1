package com.more_recipes.even_more_recipes.parallel;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;

/**
 * The tiers of the Parallel machines: Parallel (red), Routed (magenta: per-lane package routing) and Compressed Parallel
 * (dark crimson: Routed plus the Compressed machines' speed and bulk). Each tier is the same block and block entity
 * classes under its own block entity types; every tier has every feature of the ones below it.
 */
public enum ParallelTier {

    PARALLEL(1),
    /** 1.5x the Parallel machine's stress. */
    ROUTED(1.5),
    /** The Compressed machines' stress multiplier on top of the Parallel machine's. */
    COMPRESSED(CompressedMachine.STRESS_MULTIPLIER);

    /** Stress per RPM compared to the Parallel version. */
    public final double stressMultiplier;

    ParallelTier(double stressMultiplier) {
        this.stressMultiplier = stressMultiplier;
    }

    /** Whether lanes route packages by address (Routed and Compressed Parallel). */
    public boolean routed() {
        return this != PARALLEL;
    }

    /** Whether the machine runs at the Compressed machines' speed and bulk. */
    public boolean compressed() {
        return this == COMPRESSED;
    }

    /** Picks the value for this tier. */
    public <T> T pick(T parallel, T routed, T compressed) {
        return switch (this) {
            case PARALLEL -> parallel;
            case ROUTED -> routed;
            case COMPRESSED -> compressed;
        };
    }
}
