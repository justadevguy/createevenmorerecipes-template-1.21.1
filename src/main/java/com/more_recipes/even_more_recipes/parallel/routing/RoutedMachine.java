package com.more_recipes.even_more_recipes.parallel.routing;

import net.minecraft.network.chat.Component;

/**
 * A block entity whose lanes (or, on the Routed Dual Arm, output points) each have a {@link LaneRoute}, edited in the
 * Logistics Node screen. Implemented by every tier of the Parallel machines; only Routed and Compressed Parallel ones
 * ({@link #isRouted()}) can be configured or act on their routes.
 */
public interface RoutedMachine {

    boolean isRouted();

    int routeCount();

    LaneRoute route(int index);

    /** Stores a route edited by a player (server side); the block entity saves and syncs it. */
    void setRoute(int index, LaneRoute route);

    /** What the screen calls route {@code index}. */
    default Component routeName(int index) {
        return Component.translatable("gui.createevenmorerecipes.routed.lane", index + 1, routeCount());
    }

    /** Whether routes have a "send output to" address (the arm only sorts, so it doesn't). */
    default boolean routesOutput() {
        return true;
    }

    /** Whether routes pick the item a lane makes (the Assembly Station's lanes). */
    default boolean routesResult() {
        return false;
    }
}
