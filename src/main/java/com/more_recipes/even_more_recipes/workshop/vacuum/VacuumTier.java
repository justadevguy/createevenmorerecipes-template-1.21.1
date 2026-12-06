package com.more_recipes.even_more_recipes.workshop.vacuum;

import net.minecraft.util.Mth;

/**
 * The Item Vacuum tiers. Everything that differs between them is here: stress, the radius curve (linear in |RPM|),
 * the buffer size, how fast items are swallowed and whether the top face has a filter slot.
 * <ul>
 * <li>Andesite: 2 SU/RPM, radius 2 at 16 RPM to 8 at 256, 9 slots, one item per tick, no filter;</li>
 * <li>Brass: 4 SU/RPM, the Andesite radius, 9 slots, up to 8 stacks per tick, filter;</li>
 * <li>Galvanized: 6 SU/RPM, radius 3 at 16 RPM to 12 at 256, 18 slots, up to 8 stacks per tick, filter.</li>
 * </ul>
 */
public enum VacuumTier {
    ANDESITE(2, 2, 40.0, 1.8, 8, 9, 1, 1, false),
    BRASS(4, 2, 40.0, 1.8, 8, 9, 8, 64, true),
    GALVANIZED(6, 3, 240.0 / 9, 2.7, 12, 18, 8, 64, true);

    /** Below this speed an Item Vacuum does nothing. */
    public static final float MIN_RPM = 8;

    /** Stress per RPM. */
    public final double stress;
    /** Pull radius in blocks at 16 RPM. */
    private final double baseRadius;
    /** RPM above 16 that add one block of radius. */
    private final double rpmPerBlock;
    private final double minRadius;
    private final double maxRadius;
    /** Buffer slots. */
    public final int slots;
    /** Item entities (and orbs) absorbed per tick. */
    public final int perTick;
    /** Items taken from one entity per absorption. */
    public final int perAbsorb;
    /** Whether the top face has a Create filter slot. */
    public final boolean filter;

    VacuumTier(double stress, double baseRadius, double rpmPerBlock, double minRadius, double maxRadius, int slots,
               int perTick, int perAbsorb, boolean filter) {
        this.stress = stress;
        this.baseRadius = baseRadius;
        this.rpmPerBlock = rpmPerBlock;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.slots = slots;
        this.perTick = perTick;
        this.perAbsorb = perAbsorb;
        this.filter = filter;
    }

    /** Pull radius in blocks for a speed (the Andesite tier: 2 at 16 RPM to 8 at 256 RPM); 0 when too slow. */
    public double radiusFor(float rpm) {
        rpm = Math.abs(rpm);
        if (rpm < MIN_RPM)
            return 0;
        return Mth.clamp(baseRadius + (rpm - 16) / rpmPerBlock, minRadius, maxRadius);
    }
}
