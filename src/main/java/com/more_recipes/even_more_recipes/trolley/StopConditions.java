package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.network.chat.Component;

/**
 * Stop conditions of a Route Card: what a trolley waits for at a stop before it is sent on. They are stored in the stop
 * ({@link RouteData.Stop#cond}) and enforced by the station the trolley arrives at ({@link LoadingStationBlockEntity},
 * {@link WaypointPostBlockEntity} for the wait); depots, buffers and Timetable Depots ignore them. Right-clicking a stop that
 * is on a Route Card cycles {@code none -> wait 5 s -> wait 30 s -> wait 2 min -> until loaded -> until empty -> none}.
 */
public final class StopConditions {

    public static final int NONE = 0;
    /** Stays at least {@code seconds} seconds. */
    public static final int WAIT = 1;
    /** Load station: leaves only when the trolley is full (no idle timeout). Ignored by an Unload station. */
    public static final int LOADED = 2;
    /** Unload station: leaves only when the trolley holds nothing. Ignored by a Load station. */
    public static final int EMPTY = 3;

    /** The waits the cycle offers, in seconds. */
    public static final int[] WAITS = {5, 30, 120};

    private StopConditions() {}

    /** The stop after one click: the next condition of the cycle. */
    public static RouteData.Stop cycle(RouteData.Stop stop) {
        switch (stop.cond()) {
            case WAIT:
                for (int i = 0; i < WAITS.length - 1; i++)
                    if (stop.seconds() <= WAITS[i])
                        return stop.withCondition(WAIT, WAITS[i + 1]);
                return stop.withCondition(LOADED, 0);
            case LOADED:
                return stop.withCondition(EMPTY, 0);
            case EMPTY:
                return stop.withCondition(NONE, 0);
            default:
                return stop.withCondition(WAIT, WAITS[0]);
        }
    }

    /** " - wait 30 s", " - until loaded", ... or null for no condition. */
    public static Component describe(RouteData.Stop stop) {
        return switch (stop.cond()) {
            case WAIT -> Component.translatable("createevenmorerecipes.trolley.cond.wait", stop.seconds());
            case LOADED -> Component.translatable("createevenmorerecipes.trolley.cond.loaded");
            case EMPTY -> Component.translatable("createevenmorerecipes.trolley.cond.empty");
            default -> null;
        };
    }
}
