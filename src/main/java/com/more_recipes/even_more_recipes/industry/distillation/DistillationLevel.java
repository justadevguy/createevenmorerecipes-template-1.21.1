package com.more_recipes.even_more_recipes.industry.distillation;

import org.jetbrains.annotations.Nullable;

import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * One level of a Distillation tower: a block entity stacked above a {@link DistillationColumnBlockEntity} base that
 * holds one fraction's output tank. The base counts consecutive implementors directly above it (at most
 * {@value DistillingRecipe#MAX_LEVELS}, stopping at the first block entity that isn't one or that doesn't
 * {@linkplain #fitsTower fit}), so a new kind of level (a Condenser Segment, a Draw-off Valve Segment, a Compressed
 * Segment) is just another implementor; level k of the tower is the k-th block above the base.
 * <p>
 * The base scans on lazy ticks and neighbour changes and caches the levels it found: implementors need not worry
 * about being looked up every tick, but must keep these methods cheap.
 */
public interface DistillationLevel {

    /** The tank this level's fraction goes into (the base fills it directly). */
    FluidTank outputTank();

    /**
     * The extra distillation speed this level gives while it works, as a fraction (0.25 = +25%). The base adds up the
     * bonus of every level and caps the sum at {@link DistillationColumnBlockEntity#MAX_LEVEL_BONUS}. It is read when
     * the tower is scanned (every 10 ticks), so it may change at any time.
     */
    default float speedBonus() {
        return 0;
    }

    /**
     * Called on every level of the tower after the base completes a cycle (one or more runs of a recipe).
     *
     * @param column the base that ran
     * @param runs   how many runs the cycle completed (at least 1)
     */
    default void onRunCompleted(DistillationColumnBlockEntity column, int runs) {}

    /**
     * True while this level holds the tower under vacuum (an Oil Works Vacuum Segment whose pump runs fast enough). It is
     * read when the tower is scanned; a recipe with {@code "vacuum": true} only runs while some level says yes.
     */
    default boolean providesVacuum() {
        return false;
    }

    /** True for a Reboiler Segment: Heated fuel under the column then also runs Superheated recipes, at a speed penalty. */
    default boolean reboils() {
        return false;
    }

    /** True while this level (a Column Controller with a redstone signal) halts the whole column. Read on every scan. */
    default boolean pausesColumn() {
        return false;
    }

    /** Extra reflux levels this level gives however short the tower is (a Pump-Around Segment: 2). Summed, capped by the column. */
    default int extraRefluxLevels() {
        return 0;
    }

    /**
     * Whether this level can sit in a tower whose base is compressed or not. A plain segment fits only a plain base
     * ({@code !compressedBase}); a Compressed Segment would only fit a compressed one.
     */
    boolean fitsTower(boolean compressedBase);

    /** The base this level belongs to (the column found by walking down through levels), or null if there is none. */
    @Nullable
    DistillationColumnBlockEntity base();
}
