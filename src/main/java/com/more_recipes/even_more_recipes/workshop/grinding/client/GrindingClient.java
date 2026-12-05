package com.more_recipes.even_more_recipes.workshop.grinding.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/**
 * Partials of the Grinding Wheel head. {@code GRINDING_HEAD} replaces the hammer head partial (pole and yoke, drops
 * with the stroke); {@code GRINDING_WHEEL} is the stone wheel, modelled centred in the block and spun about the
 * hammer's shaft axis (model Z) by {@code TripHammerRenderer} / {@code TripHammerVisual}, lowered {@link #WHEEL_DROP}
 * blocks onto the yoke.
 */
public final class GrindingClient {

    public static final PartialModel GRINDING_HEAD = SpinningPartRenderer.partial("trip_hammer/grinding_head");
    public static final PartialModel GRINDING_WHEEL = SpinningPartRenderer.partial("trip_hammer/grinding_wheel");
    /** The wheel is modelled with its axle at the block centre (y 8/16); it hangs with the axle at y 5.5/16. */
    public static final float WHEEL_DROP = 2.5f / 16f;

    private GrindingClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}
}
