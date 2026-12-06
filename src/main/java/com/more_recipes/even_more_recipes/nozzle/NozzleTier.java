package com.more_recipes.even_more_recipes.nozzle;

/**
 * The two nozzle tiers. The Extension Nozzle loses the range the air already travelled; the Pressurized Nozzle
 * (Thermal-gated) passes on its feed's full range and chains further.
 */
public enum NozzleTier {
    EXTENSION(3, false),
    PRESSURIZED(8, true);

    /** Smallest outlet range of an Extension Nozzle, the same as a slow Encased Fan's. */
    public static final float MIN_RANGE = 3;

    /** Most nozzles allowed between the fan and this one, counting this one (a fan feeds hop 1). */
    public final int hopLimit;
    /** True: outlets keep the feed's full range. False: they lose the blocks travelled to reach the nozzle. */
    public final boolean lossless;

    NozzleTier(int hopLimit, boolean lossless) {
        this.hopLimit = hopLimit;
        this.lossless = lossless;
    }

    /** Outlet range for a feed of {@code feedRange} that travelled {@code travelled} blocks to reach the nozzle. */
    public float outletRange(float feedRange, int travelled) {
        return lossless ? feedRange : Math.max(MIN_RANGE, feedRange - travelled);
    }
}
