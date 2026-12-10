package com.more_recipes.even_more_recipes.oilworks.pig;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.more_recipes.even_more_recipes.fluids.mechanics.CorrosionData;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidDecay;
import net.createmod.catnip.math.BlockFace;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;

/**
 * A Pipeline Pig run: flood-fills the connected pipes from the launcher (at most {@link #LIMIT}), lowers each pipe's
 * corrosion stage by one and marks the pipes scrubbed for {@link #DURATION} ticks, during which
 * {@code FluidViscosity} applies neither the viscosity divisor nor the leak slowdown. In-memory only (a restart
 * simply ends the effect).
 */
public final class PigScrub {
    public static final int LIMIT = 64;
    public static final int DURATION = 1200;

    /** Per dimension: packed pipe position to the game time its scrub ends. */
    private static final Map<Level, Long2LongOpenHashMap> SCRUBBED = new ConcurrentHashMap<>();

    private PigScrub() {}

    /** Runs a pig from {@code start}; returns the number of pipes it scrubbed. */
    public static int run(ServerLevel level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        if (!isPipe(level.getBlockState(start)))
            return 0;
        queue.add(start);
        seen.add(start);
        CorrosionData corrosion = CorrosionData.get(level);
        Long2LongOpenHashMap map = SCRUBBED.computeIfAbsent(level, l -> new Long2LongOpenHashMap());
        long until = level.getGameTime() + DURATION;
        int count = 0;
        while (!queue.isEmpty() && count < LIMIT) {
            BlockPos pos = queue.poll();
            count++;
            corrosion.reduce(pos);
            synchronized (map) {
                map.put(pos.asLong(), until);
            }
            for (Direction d : Direction.values()) {
                BlockPos next = pos.relative(d);
                if (!seen.contains(next) && level.isLoaded(next) && isPipe(level.getBlockState(next))) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return count;
    }

    private static boolean isPipe(BlockState state) {
        return FluidDecay.handles(state.getBlock()) && !(state.getBlock() instanceof FluidTankBlock);
    }

    /** Whether the network's start or any visited pipe is currently scrubbed (cheap: the map is usually empty). */
    public static boolean anyScrubbed(ServerLevel level, BlockFace start, Set<BlockPos> visited) {
        Long2LongOpenHashMap map = SCRUBBED.get(level);
        if (map == null)
            return false;
        synchronized (map) {
            if (map.isEmpty())
                return false;
            long now = level.getGameTime();
            map.values().removeIf(end -> end <= now);
            if (map.isEmpty())
                return false;
            if (start != null && map.containsKey(start.getPos().asLong()))
                return true;
            for (BlockPos pos : visited)
                if (map.containsKey(pos.asLong()))
                    return true;
        }
        return false;
    }

    public static void clearAll() {
        SCRUBBED.clear();
    }
}
