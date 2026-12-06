package com.more_recipes.even_more_recipes.infrastructure.water;

/** The two sprinkler tiers: range, timer, fluid use and tank (see guide/systems/infrastructure.md). */
public enum SprinklerTier {
    BRONZE(3, 40, 1, 2, 1000, false),
    STEEL(5, 20, 2, 4, 2000, true);

    /** Horizontal radius in blocks. */
    public final int radius;
    /** Ticks between runs. */
    public final int interval;
    /** mB per tick with water / with a potion fluid. */
    public final int waterPerTick, potionPerTick;
    public final int capacity;
    /** Has the Always / Redstone / Fire mode. */
    public final boolean hasMode;

    SprinklerTier(int radius, int interval, int waterPerTick, int potionPerTick, int capacity, boolean hasMode) {
        this.radius = radius;
        this.interval = interval;
        this.waterPerTick = waterPerTick;
        this.potionPerTick = potionPerTick;
        this.capacity = capacity;
        this.hasMode = hasMode;
    }
}
