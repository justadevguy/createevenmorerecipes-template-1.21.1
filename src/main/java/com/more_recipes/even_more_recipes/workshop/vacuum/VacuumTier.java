package com.more_recipes.even_more_recipes.workshop.vacuum;

import net.minecraft.util.Mth;

/**
 * The Item Vacuum tiers. Everything that differs between them is here: stress, the radius curve (linear in |RPM|),
 * the buffer size, how fast items are swallowed and whether the top face has a filter slot.
 * <ul>
 * <li>Andesite: 2 SU/RPM, radius 2 at 16 RPM to 8 at 256, 9 slots, one item per tick, no filter;</li>
 * <li>Brass: 4 SU/RPM, the Andesite radius, 9 slots, up to 8 stacks per tick, filter;</li>
 * <li>Calloy: 5 SU/RPM, radius 3 at 16 RPM to 10 at 256, 12 slots, up to 8 stacks per tick, filter;</li>
 * <li>Galvanized: 6 SU/RPM, radius 3 at 16 RPM to 12 at 256, 18 slots, up to 8 stacks per tick, filter, magnet reach 2.5;</li>
 * <li>Compressed: 12 SU/RPM, radius 4 at 16 RPM to 16 at 256, 27 slots, up to 16 stacks per tick, filter, magnet reach 4;</li>
 * <li>Supercompressed: 48 SU/RPM (4x), radius 5 at 16 RPM to 20 at 256, 54 slots (2x), up to 24 stacks per tick (1.5x), filter, magnet reach 5.</li>
 * </ul>
 * <b>Magnet reach</b>: items (and orbs) this close to the block are swallowed without needing a clear path, so the
 * Galvanized and Compressed tiers also take loot lying behind a wall or a pane of glass. <b>On a contraption</b> the
 * tier works at the constant {@link #MOVING_RPM} (a moving block has no shaft speed), plus a bonus for how fast the
 * contraption itself moves ({@link #movingRadius}).
 */
public enum VacuumTier {
    ANDESITE(2, 2, 40.0, 1.8, 8, 9, 1, 1, false, 1.1),
    BRASS(4, 2, 40.0, 1.8, 8, 9, 8, 64, true, 1.1),
    CALLOY(5, 3, 240.0 / 7, 2.7, 10, 12, 8, 64, true, 1.1),
    GALVANIZED(6, 3, 240.0 / 9, 2.7, 12, 18, 8, 64, true, 2.5),
    COMPRESSED(12, 4, 20.0, 3.6, 16, 27, 16, 64, true, 4.0),
    SUPER(48, 5, 16.0, 4.5, 20, 54, 24, 64, true, 5.0);

    /** Below this speed an Item Vacuum does nothing. */
    public static final float MIN_RPM = 8;
    /** The speed a vacuum on a moving contraption works at (it has no shaft there). */
    public static final float MOVING_RPM = 64;
    /** Blocks of extra radius a contraption gains per block/tick of its own speed, and the most it can gain. */
    public static final double MOVING_BONUS_PER_SPEED = 10;
    public static final double MOVING_BONUS_MAX = 2;
    /** Items ahead of a moving contraption (within 60 degrees of its motion) are reached this many times further. */
    public static final double FORWARD_FACTOR = 1.5;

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
    /** Entities this close to the block are swallowed without a clear path (the magnet reach). */
    public final double absorbRange;

    VacuumTier(double stress, double baseRadius, double rpmPerBlock, double minRadius, double maxRadius, int slots,
               int perTick, int perAbsorb, boolean filter, double absorbRange) {
        this.stress = stress;
        this.baseRadius = baseRadius;
        this.rpmPerBlock = rpmPerBlock;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.slots = slots;
        this.perTick = perTick;
        this.perAbsorb = perAbsorb;
        this.filter = filter;
        this.absorbRange = absorbRange;
    }

    /** Pull radius in blocks for a speed (the Andesite tier: 2 at 16 RPM to 8 at 256 RPM); 0 when too slow. */
    public double radiusFor(float rpm) {
        rpm = Math.abs(rpm);
        if (rpm < MIN_RPM)
            return 0;
        return Mth.clamp(baseRadius + (rpm - 16) / rpmPerBlock, minRadius, maxRadius);
    }

    /** Radius on a contraption moving at {@code speed} blocks per tick: the constant moving RPM plus the speed bonus. */
    public double movingRadius(double speed) {
        double radius = radiusFor(MOVING_RPM);
        return radius + Math.min(MOVING_BONUS_MAX, speed * MOVING_BONUS_PER_SPEED);
    }
}
