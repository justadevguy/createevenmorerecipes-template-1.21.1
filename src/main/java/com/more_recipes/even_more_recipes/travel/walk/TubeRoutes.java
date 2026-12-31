package com.more_recipes.even_more_recipes.travel.walk;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Breadth-first search through joined tubes, run only when a rider clicks a station. */
final class TubeRoutes {

    static final int MAX_BLOCKS = 1024;

    private TubeRoutes() {}

    /** A path to every other station on the tube, nearest first; each path runs from {@code start} to the station. */
    static List<List<BlockPos>> from(Level level, BlockPos start) {
        Map<BlockPos, BlockPos> cameFrom = new HashMap<>();
        cameFrom.put(start, start);
        ArrayDeque<BlockPos> open = new ArrayDeque<>(List.of(start));
        List<List<BlockPos>> paths = new ArrayList<>();
        while (!open.isEmpty() && cameFrom.size() < MAX_BLOCKS) {
            BlockPos pos = open.poll();
            BlockState state = level.getBlockState(pos);
            boolean station = state.getBlock() instanceof TubeStationBlock;
            if (station && !pos.equals(start)) {
                List<BlockPos> path = new ArrayList<>();
                for (BlockPos step = pos; !step.equals(start); step = cameFrom.get(step))
                    path.add(step);
                path.add(start);
                Collections.reverse(path);
                paths.add(path);
                continue;
            }
            for (Direction side : Direction.values()) {
                if (station && side == Direction.DOWN)
                    continue;
                BlockPos next = pos.relative(side);
                if (cameFrom.containsKey(next) || !level.isLoaded(next))
                    continue;
                BlockState neighbour = level.getBlockState(next);
                // Stations only join each other through at least one tube block.
                if (!PassengerTubeBlock.joins(neighbour, side) || station && neighbour.getBlock() instanceof TubeStationBlock)
                    continue;
                cameFrom.put(next.immutable(), pos);
                open.add(next);
            }
        }
        return paths;
    }
}
