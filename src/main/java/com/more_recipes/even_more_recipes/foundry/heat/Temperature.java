package com.more_recipes.even_more_recipes.foundry.heat;

/**
 * The Foundry's temperature numbers, shared by every hot machine. All in degrees C. Numbers here are copied by hand
 * into lang, JEI info pages and {@code guide/systems/foundry.md}: change them together.
 */
public final class Temperature {

    public static final int AMBIENT = 20;
    /** Band starts (see {@link TemperatureBand}). HOT is about Create's Heated, WHITE_HOT about Superheated. */
    public static final int WARM = 400;
    public static final int HOT = 800;
    public static final int BLASTING = 1100;
    public static final int WHITE_HOT = 1400;
    /** Nothing goes above this. */
    public static final int MAX = 1700;

    /** Machines update their temperature every this many ticks (never every tick). */
    public static final int UPDATE_INTERVAL = 10;
    /** A Bellows or hot blast value older than this many ticks counts as gone. */
    public static final int AIR_TIMEOUT = 20;

    /** Moves {@code current} toward {@code target}: 5% of the gap per update when heating, 3% when cooling, at least 1. */
    public static int step(int current, int target) {
        if (current == target)
            return current;
        int gap = target - current;
        int move = gap > 0 ? Math.max(1, gap * 5 / 100) : Math.min(-1, gap * 3 / 100);
        return current + move;
    }

    private Temperature() {}
}
