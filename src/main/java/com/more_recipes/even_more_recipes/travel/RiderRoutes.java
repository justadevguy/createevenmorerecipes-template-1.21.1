package com.more_recipes.even_more_recipes.travel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;
import com.more_recipes.even_more_recipes.trolley.RailPartBlock;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Route finding for riders over the connected rail parts. Unlike trolleys, riders ignore switch filters, signals and
 * terminals: they go by the shortest way. Runs only on a click, never each tick.
 */
public final class RiderRoutes {

    private static final int MAX_PARTS = 4096;
    /** Longest free ride in rail parts. */
    private static final int MAX_FREE = 512;

    private RiderRoutes() {}

    /** A station reachable from the start, with the route to it. */
    public record Stop(BoardingStationBlockEntity station, byte[] route) {}

    private static boolean linked(Level level, BlockPos pos, BlockState state, Direction dir) {
        if (!PneumaticBlock.connected(state, dir))
            return false;
        BlockPos next = pos.relative(dir);
        if (!level.isLoaded(next))
            return false;
        BlockState other = level.getBlockState(next);
        return other.getBlock() instanceof RailPartBlock<?> && PneumaticBlock.connected(other, dir.getOpposite());
    }

    /** Every Boarding Station reachable from the rail part at {@code start} (not itself), nearest first. */
    public static List<Stop> stations(Level level, BlockPos start) {
        List<Stop> found = new ArrayList<>();
        Long2LongOpenHashMap parent = new Long2LongOpenHashMap();
        Long2ByteOpenHashMap via = new Long2ByteOpenHashMap();
        LongOpenHashSet seen = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        long startKey = start.asLong();
        seen.add(startKey);
        queue.add(start);
        while (!queue.isEmpty() && seen.size() < MAX_PARTS) {
            BlockPos pos = queue.poll();
            long key = pos.asLong();
            if (key != startKey && level.getBlockEntity(pos) instanceof BoardingStationBlockEntity station)
                found.add(new Stop(station, trace(startKey, key, parent, via)));
            BlockState state = level.getBlockState(pos);
            for (Direction dir : Direction.values()) {
                if (!linked(level, pos, state, dir))
                    continue;
                BlockPos next = pos.relative(dir);
                if (!seen.add(next.asLong()))
                    continue;
                parent.put(next.asLong(), key);
                via.put(next.asLong(), (byte) dir.get3DDataValue());
                queue.add(next);
            }
        }
        return found;
    }

    private static byte[] trace(long start, long end, Long2LongOpenHashMap parent, Long2ByteOpenHashMap via) {
        LongArrayList path = new LongArrayList();
        for (long cursor = end; cursor != start; cursor = parent.get(cursor))
            path.add(cursor);
        byte[] route = new byte[path.size()];
        for (int i = 0; i < route.length; i++)
            route[i] = via.get(path.getLong(route.length - 1 - i));
        return route;
    }

    /** The route from {@code start} to the station at {@code destination}, or null. */
    public static byte[] path(Level level, BlockPos start, BlockPos destination) {
        for (Stop stop : stations(level, start))
            if (stop.station().getBlockPos().equals(destination))
                return stop.route();
        return null;
    }

    /**
     * A ride from the rail at {@code start} the way {@code look} points: straight on where possible, else the branch
     * closest to the look, until a dead end, a Boarding Station, a Rider Switch or a loop. Empty when nothing is connected.
     */
    public static byte[] follow(Level level, BlockPos start, Vec3 look) {
        return follow(level, start, look, null);
    }

    /** As above, never going back through the part at {@code from}. */
    public static byte[] follow(Level level, BlockPos start, Vec3 look, BlockPos from) {
        LongOpenHashSet seen = new LongOpenHashSet();
        seen.add(start.asLong());
        if (from != null)
            seen.add(from.asLong());
        List<Direction> steps = new ArrayList<>();
        BlockPos pos = start;
        Direction heading = null;
        while (steps.size() < MAX_FREE) {
            BlockState state = level.getBlockState(pos);
            Direction next = null;
            double best = -Double.MAX_VALUE;
            for (Direction dir : Direction.values()) {
                if (!linked(level, pos, state, dir) || seen.contains(pos.relative(dir).asLong()))
                    continue;
                double score = dir.getStepX() * look.x + dir.getStepY() * look.y + dir.getStepZ() * look.z
                    + (dir == heading ? 10 : 0);
                if (score > best) {
                    best = score;
                    next = dir;
                }
            }
            if (next == null)
                break;
            steps.add(next);
            heading = next;
            pos = pos.relative(next);
            seen.add(pos.asLong());
            if (level.getBlockEntity(pos) instanceof BoardingStationBlockEntity
                    || level.getBlockState(pos).getBlock() instanceof RiderSwitchBlock)
                break;
        }
        byte[] route = new byte[steps.size()];
        for (int i = 0; i < route.length; i++)
            route[i] = (byte) steps.get(i).get3DDataValue();
        return route;
    }
}
