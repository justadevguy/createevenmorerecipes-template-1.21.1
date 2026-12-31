package com.more_recipes.even_more_recipes.parallel.routing;

import org.jetbrains.annotations.Nullable;

/**
 * A {@link RoutedMachine} whose routes live on the master block entity of a lane group: any lane reads and edits the
 * master's {@link LaneRoutes}. The block entity only supplies {@link #master()}, {@link #routes()} and
 * {@link #routeCount()}; {@code notifyUpdate()} is Create's own (every implementer is a {@code SmartBlockEntity}).
 *
 * @param <M> the block entity itself (the master has the same class)
 */
public interface MasterRoutedMachine<M extends MasterRoutedMachine<M>> extends RoutedMachine {

    /** The master of this lane group, or null when it isn't loaded or doesn't exist. */
    @Nullable M master();

    /** The routes this block entity holds (only the master's are used). */
    LaneRoutes routes();

    /** Create's {@code SmartBlockEntity.notifyUpdate()}: save and sync the block entity. */
    void notifyUpdate();

    @Override
    default LaneRoute route(int index) {
        M master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    default void setRoute(int index, LaneRoute route) {
        M master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }
}
