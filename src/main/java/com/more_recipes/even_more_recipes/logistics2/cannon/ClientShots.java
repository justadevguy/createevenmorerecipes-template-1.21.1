package com.more_recipes.even_more_recipes.logistics2.cannon;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side copy of the cannon shots in the air, each drawn along its arc from the game time it arrived at. Plain data
 * only (the renderer is in {@code client/CannonClient}); emptied when the player leaves a world.
 */
public final class ClientShots {

    private static final Map<Long, Flying> SHOTS = new ConcurrentHashMap<>();

    private ClientShots() {}

    public record Flying(CannonPackets.Shot shot, CannonArc arc, long start) {
        /** 0 at the muzzle, 1 at the net. */
        public float progress(long now, float partialTick) {
            return (now - start + partialTick) / shot.ticks();
        }
    }

    static void add(CannonPackets.Shot shot, long now) {
        SHOTS.put(shot.id(), new Flying(shot, new CannonArc(shot.from(), shot.to(), shot.height()), now));
    }

    public static void clear() {
        SHOTS.clear();
    }

    public static boolean isEmpty() {
        return SHOTS.isEmpty();
    }

    /** Drops the shots that have landed. Called once a client tick. */
    public static void expire(long now) {
        for (Iterator<Flying> it = SHOTS.values().iterator(); it.hasNext();)
            if (it.next().progress(now, 0) > 1.05f)
                it.remove();
    }

    public static Iterable<Flying> all() {
        return SHOTS.values();
    }
}
