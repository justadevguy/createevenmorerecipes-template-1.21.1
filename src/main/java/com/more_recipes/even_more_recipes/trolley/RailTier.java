package com.more_recipes.even_more_recipes.trolley;

/**
 * The material ladder of the Overhead Rail. A rail caps the speed of every route through it (blocks per tick) and the
 * trolleys in flight on its line; a line takes the lowest value of its rails. Other rail parts (switches, stations, ...)
 * do not cap anything. A trolley may need a minimum tier (see {@link TrolleyItem#minTier()}).
 */
public enum RailTier {
    FRONTIER("overhead_rail", 1.0f, 8),
    BRONZE("bronze_overhead_rail", 1.5f, 12),
    STEEL("steel_overhead_rail", 2.0f, 16),
    TITANIUM("titanium_overhead_rail", 3.0f, 24),
    /** Titanium speed, twice the trolleys per line (Trolley Expansion chat 7): a rail for busy lines, not for fast ones. */
    COMPRESSED("compressed_overhead_rail", 3.0f, 48),
    BLAZESTEEL("blazesteel_overhead_rail", 4.0f, 32),
    CRYOSTEEL("cryosteel_overhead_rail", 5.0f, 40);

    public final String id;
    /** Fastest a trolley runs on this rail, in blocks per tick. */
    public final float speed;
    /** Most trolleys in flight on a line made of this rail. */
    public final int trolleys;

    RailTier(String id, float speed, int trolleys) {
        this.id = id;
        this.speed = speed;
        this.trolleys = trolleys;
    }

    /** Whether a trolley that needs {@code needed} may ride this rail. */
    public boolean atLeast(RailTier needed) {
        return ordinal() >= needed.ordinal();
    }
}
