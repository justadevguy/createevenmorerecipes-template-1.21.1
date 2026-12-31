package com.more_recipes.even_more_recipes.logistics2.cannon;

/**
 * The two Package Cannons. Range is the straight distance from muzzle to net, speed how far along the arc a shot travels
 * per tick, stress the impact per RPM. Only the Heavy one (Network tier) fires Cargo Crates.
 */
public enum CannonTier {
    STANDARD("package_cannon", 32, 1.0f, 4, false, 4, 4),
    HEAVY("heavy_package_cannon", 64, 1.6f, 8, true, 8, 8);

    public final String id;
    public final int range;
    public final float speed;
    public final double stress;
    public final boolean crates;
    /** Packages it can hold, loaded from its sides. */
    public final int slots;
    /** Most shots in the air at once. */
    public final int maxInFlight;

    CannonTier(String id, int range, float speed, double stress, boolean crates, int slots, int maxInFlight) {
        this.id = id;
        this.range = range;
        this.speed = speed;
        this.stress = stress;
        this.crates = crates;
        this.slots = slots;
        this.maxInFlight = maxInFlight;
    }

    /** Ticks between two shots: 10 at 256 RPM, longer as it turns slower (at most 200). */
    public static int reloadTicks(float rpm) {
        float speed = Math.abs(rpm);
        if (speed < 1)
            return 200;
        return Math.clamp((int) Math.ceil(2560 / speed), 10, 200);
    }
}
