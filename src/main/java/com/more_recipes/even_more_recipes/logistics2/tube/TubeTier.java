package com.more_recipes.even_more_recipes.logistics2.tube;

/**
 * The Package Tube tiers. {@link #speed} caps how fast a package moves on a route through a tube of this tier (the
 * slowest tube on the route sets the launch speed). All of them stay below a Create chain conveyor at 256 RPM (0.71
 * blocks per tick), so long hauls still favour chains. Only the Cargo Tube carries Cargo Crates.
 */
public enum TubeTier {
    BRONZE("package_tube", 0.25f, false),
    STEEL("steel_package_tube", 0.4f, false),
    TITANIUM("titanium_package_tube", 0.6f, false),
    CARGO("cargo_tube", 0.4f, true);

    public final String id;
    /** Blocks per tick. */
    public final float speed;
    public final boolean crates;

    TubeTier(String id, float speed, boolean crates) {
        this.id = id;
        this.speed = speed;
        this.crates = crates;
    }
}
