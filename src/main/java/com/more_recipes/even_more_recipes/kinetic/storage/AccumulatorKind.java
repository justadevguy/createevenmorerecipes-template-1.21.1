package com.more_recipes.even_more_recipes.kinetic.storage;

/**
 * The three stress stores. Storage is in SU·ticks: an accumulator holding 3,072,000 can cover 256 SU for ten minutes.
 * Rates are total SU (not per RPM), whatever the shaft's speed.
 * <ul>
 * <li>Flywheel Accumulator: 3,072,000 SU·ticks, charges at up to 512 SU, discharges at up to 1024 SU.</li>
 * <li>Compressed Flywheel Accumulator: 10x the storage, 8x both rates.</li>
 * <li>Clockwork Spring: 1/8 of the Accumulator. Manual: it only winds (charges) while unpowered and only releases
 * (discharges) while it has a redstone signal.</li>
 * </ul>
 */
public enum AccumulatorKind {
    ACCUMULATOR(3_072_000L, 512, 1024, false),
    COMPRESSED(30_720_000L, 4096, 8192, false),
    SPRING(384_000L, 64, 128, true),
    /** Pumped Storage: the reservoir above sets how much of this it holds, and only 70% of the charge comes back. */
    PUMPED(6_144_000L, 1024, 1024, false);

    /** The RPM the item tooltips quote capacity at (a nominal value: the accumulator runs at any speed). */
    public static final int NOMINAL_RPM = 32;

    public final long capacity;
    public final int maxCharge;
    public final int maxDischarge;
    /** Redstone decides the direction (the Clockwork Spring). */
    public final boolean manual;

    AccumulatorKind(long capacity, int maxCharge, int maxDischarge, boolean manual) {
        this.capacity = capacity;
        this.maxCharge = maxCharge;
        this.maxDischarge = maxDischarge;
        this.manual = manual;
    }

    /** The share of the charge drawn that is stored. */
    public float efficiency() {
        return this == PUMPED ? 0.7f : 1f;
    }

    /** The smallest step a charge or discharge rate moves in (keeps network updates from churning on tiny changes). */
    public float step() {
        return Math.max(1, maxDischarge / 128f);
    }

    /** Stored SU·ticks as SU·minutes. */
    public static double suMinutes(long stored) {
        return stored / 1200.0;
    }
}
