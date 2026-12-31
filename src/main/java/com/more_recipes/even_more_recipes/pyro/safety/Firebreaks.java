package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.Map;
import java.util.WeakHashMap;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

/**
 * The loaded Firebreak blocks of each level (server side), filled by {@link FirebreakBlockEntity} on load and emptied on removal or
 * chunk unload. {@link #protects} is asked by {@code FireBlockFirebreakMixin} on every fire tick, burn-out and spread check, so it
 * is one map lookup plus a loop over the (few) firebreaks of that level.
 */
public final class Firebreaks {

    /** A Firebreak guards the cube of this radius around itself (13 x 13 x 13). */
    public static final int RADIUS = 6;

    private static final Map<Level, LongOpenHashSet> BREAKS = new WeakHashMap<>();

    private Firebreaks() {}

    public static void add(Level level, BlockPos pos) {
        if (!level.isClientSide)
            BREAKS.computeIfAbsent(level, l -> new LongOpenHashSet()).add(pos.asLong());
    }

    public static void remove(Level level, BlockPos pos) {
        if (level.isClientSide)
            return; // the map belongs to the server thread
        LongOpenHashSet set = BREAKS.get(level);
        if (set != null)
            set.remove(pos.asLong());
    }

    /** Whether {@code pos} lies within {@link #RADIUS} of a loaded Firebreak (server levels only). */
    public static boolean protects(LevelReader reader, BlockPos pos) {
        if (!(reader instanceof Level level) || level.isClientSide)
            return false;
        LongOpenHashSet set = BREAKS.get(level);
        if (set == null || set.isEmpty())
            return false;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        for (LongIterator it = set.iterator(); it.hasNext(); ) {
            long p = it.nextLong();
            if (Math.abs(BlockPos.getX(p) - x) <= RADIUS && Math.abs(BlockPos.getY(p) - y) <= RADIUS && Math.abs(BlockPos.getZ(p) - z) <= RADIUS)
                return true;
        }
        return false;
    }
}
