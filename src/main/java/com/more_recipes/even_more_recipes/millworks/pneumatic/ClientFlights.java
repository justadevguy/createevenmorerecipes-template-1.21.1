package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side copy of the flights in the network: each one is advanced locally ({@code d0 + speed * time}), so the
 * server only sends a flight when it starts ({@link PneumaticPackets}) and when a block entity holding stacks is
 * synced (chunk load). Holds plain data only (the renderer is in {@code client/}); the map is emptied when the
 * player leaves a world.
 */
public final class ClientFlights {

    private static final Map<Long, Flight> FLIGHTS = new ConcurrentHashMap<>();

    private ClientFlights() {}

    /** A server stack as the client sees it: at {@code item.d} when the game time was {@code time}. */
    public record Flight(TubeItem item, float d0, long time) {
        public float at(long now, float partialTick) {
            return d0 + item.speed * (now - time + partialTick);
        }
    }

    /** Adds the flight, or corrects it when it has drifted more than a block from the server's. */
    public static void sync(TubeItem item, long now) {
        Flight old = FLIGHTS.get(item.id);
        if (old != null && old.item.speed == item.speed && Math.abs(old.at(now, 0f) - item.d) < 1f)
            return;
        FLIGHTS.put(item.id, new Flight(item, item.d, now));
    }

    /** Replaces the flight with the server's record (a part changed its speed or held it). */
    public static void replace(TubeItem item, long now) {
        FLIGHTS.put(item.id, new Flight(item, item.d, now));
    }

    public static void remove(long id) {
        FLIGHTS.remove(id);
    }

    public static void clear() {
        FLIGHTS.clear();
    }

    public static boolean isEmpty() {
        return FLIGHTS.isEmpty();
    }

    /** Drops the flights that have arrived (their last block is the destination's centre). Called once a client tick. */
    public static void expire(long now) {
        for (Iterator<Flight> it = FLIGHTS.values().iterator(); it.hasNext();) {
            Flight flight = it.next();
            if (flight.at(now, 0f) > flight.item().length() + 1f)
                it.remove();
        }
    }

    public static Iterable<Flight> all() {
        return FLIGHTS.values();
    }
}
