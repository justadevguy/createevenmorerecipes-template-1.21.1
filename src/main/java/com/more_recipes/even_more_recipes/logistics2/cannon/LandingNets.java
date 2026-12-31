package com.more_recipes.even_more_recipes.logistics2.cannon;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.world.level.Level;

/**
 * The loaded Landing Nets of each level (server side), so a cannon looks through a handful of nets instead of the
 * blocks around it. A net adds itself when it loads and leaves when it unloads or breaks.
 */
public final class LandingNets {

    private static final Map<Level, Set<LandingNetBlockEntity>> NETS = new WeakHashMap<>();

    private LandingNets() {}

    static void add(LandingNetBlockEntity net) {
        NETS.computeIfAbsent(net.getLevel(), level -> new LinkedHashSet<>()).add(net);
    }

    static void remove(LandingNetBlockEntity net) {
        Set<LandingNetBlockEntity> nets = NETS.get(net.getLevel());
        if (nets != null)
            nets.remove(net);
    }

    static Collection<LandingNetBlockEntity> in(Level level) {
        Set<LandingNetBlockEntity> nets = NETS.get(level);
        return nets == null ? Collections.emptyList() : nets;
    }
}
