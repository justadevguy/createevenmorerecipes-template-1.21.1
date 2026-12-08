package com.more_recipes.even_more_recipes.quartz.onyx;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A per-level list of block positions (loaded dampeners, wards, running null fields). There are few of them, so a plain
 * list is scanned; levels are weak keys so a closed world leaves nothing behind. Distances go through
 * {@link SableCompat}, as the blocks may sit on a Sable sub-level.
 */
public final class PosRegistry {

    private final Map<Level, List<BlockPos>> byLevel = new WeakHashMap<>();

    public synchronized void add(Level level, BlockPos pos) {
        List<BlockPos> list = byLevel.computeIfAbsent(level, l -> new ArrayList<>());
        BlockPos fixed = pos.immutable();
        if (!list.contains(fixed))
            list.add(fixed);
    }

    public synchronized void remove(Level level, BlockPos pos) {
        List<BlockPos> list = byLevel.get(level);
        if (list == null)
            return;
        list.remove(pos);
        if (list.isEmpty())
            byLevel.remove(level);
    }

    /** True when nothing is registered in {@code level} (the fast exit of every event handler). */
    public synchronized boolean isEmpty(Level level) {
        return !byLevel.containsKey(level);
    }

    /** Whether any registered block in {@code level} is within {@code radius} blocks of {@code point}. */
    public synchronized boolean anyWithin(Level level, Vec3 point, double radius) {
        List<BlockPos> list = byLevel.get(level);
        if (list == null)
            return false;
        double radiusSqr = radius * radius;
        for (BlockPos pos : list)
            if (SableCompat.distanceSqr(level, point, Vec3.atCenterOf(pos)) <= radiusSqr)
                return true;
        return false;
    }
}
