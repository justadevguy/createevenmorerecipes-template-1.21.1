package com.more_recipes.even_more_recipes.parallel.routing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

/** A fixed number of {@link LaneRoute}s, saved under {@code Routes} (empty routes are saved as empty entries). */
public final class LaneRoutes {

    private static final String KEY = "Routes";

    private final LaneRoute[] routes;

    public LaneRoutes(int count) {
        routes = new LaneRoute[count];
        Arrays.fill(routes, LaneRoute.EMPTY);
    }

    public int size() {
        return routes.length;
    }

    public LaneRoute get(int index) {
        return index >= 0 && index < routes.length ? routes[index] : LaneRoute.EMPTY;
    }

    public void set(int index, LaneRoute route) {
        if (index >= 0 && index < routes.length)
            routes[index] = route;
    }

    /** Whether any lane accepts packages at all. */
    public boolean anyConfigured() {
        for (LaneRoute route : routes)
            if (!route.filter().isEmpty())
                return true;
        return false;
    }

    public void write(CompoundTag tag) {
        if (Arrays.stream(routes).allMatch(LaneRoute::isEmpty))
            return;
        LaneRoute.CODEC.listOf().encodeStart(NbtOps.INSTANCE, List.of(routes)).ifSuccess(nbt -> tag.put(KEY, nbt));
    }

    public void read(CompoundTag tag) {
        Arrays.fill(routes, LaneRoute.EMPTY);
        if (!tag.contains(KEY))
            return;
        List<LaneRoute> read = LaneRoute.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get(KEY)).result().orElse(new ArrayList<>());
        for (int i = 0; i < Math.min(read.size(), routes.length); i++)
            routes[i] = read.get(i);
    }
}
