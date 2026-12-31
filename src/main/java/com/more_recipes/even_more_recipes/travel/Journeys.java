package com.more_recipes.even_more_recipes.travel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Journeys over more than one rail line: Boarding Stations within {@link #TRANSFER_RANGE} blocks of each other are an
 * interchange, where riders change lines on their own. Runs only on a click and at the end of a leg, never each tick.
 */
public final class Journeys {

    public static final int TRANSFER_RANGE = 10;
    public static final int MAX_CHANGES = 3;

    private Journeys() {}

    /** A station that can be reached, with the rail distance and the number of line changes. */
    public record Reach(BoardingStationBlockEntity station, int blocks, int changes) {}

    /** The next ride: get on at {@code board} (walking there first if needed) and ride {@code route} to {@code end}. */
    public record Leg(BlockPos board, byte[] route, BlockPos end) {}

    /** One connected rail line, entered at {@code entry} from the station {@code exit} of {@code parent}. */
    private record Line(BlockPos entry, BlockPos exit, Line parent, int blocks, int changes) {}

    private record Found(Line line, Reach reach) {}

    private static Map<BlockPos, Found> explore(Level level, BlockPos start) {
        Map<BlockPos, Found> found = new LinkedHashMap<>();
        Set<BlockPos> pending = new HashSet<>();
        ArrayDeque<Line> queue = new ArrayDeque<>();
        queue.add(new Line(start, null, null, 0, 0));
        pending.add(start);
        while (!queue.isEmpty()) {
            Line line = queue.poll();
            if (found.containsKey(line.entry()) || !(level.getBlockEntity(line.entry()) instanceof BoardingStationBlockEntity entry))
                continue;
            List<BlockPos> members = new ArrayList<>(List.of(line.entry()));
            found.put(line.entry(), new Found(line, new Reach(entry, line.blocks(), line.changes())));
            for (RiderRoutes.Stop stop : RiderRoutes.stations(level, line.entry())) {
                BlockPos pos = stop.station().getBlockPos();
                if (found.containsKey(pos))
                    continue;
                members.add(pos);
                found.put(pos, new Found(line, new Reach(stop.station(), line.blocks() + stop.route().length, line.changes())));
            }
            if (line.changes() >= MAX_CHANGES)
                continue;
            for (BlockPos member : members)
                for (BlockPos near : nearby(level, member))
                    if (!found.containsKey(near) && pending.add(near))
                        queue.add(new Line(near, member, line, found.get(member).reach().blocks(), line.changes() + 1));
        }
        return found;
    }

    /** The other Boarding Stations in walking range, read from the loaded chunks around {@code pos}. */
    public static List<BlockPos> nearby(Level level, BlockPos pos) {
        List<BlockPos> near = new ArrayList<>();
        for (int x = pos.getX() - TRANSFER_RANGE >> 4; x <= pos.getX() + TRANSFER_RANGE >> 4; x++)
            for (int z = pos.getZ() - TRANSFER_RANGE >> 4; z <= pos.getZ() + TRANSFER_RANGE >> 4; z++) {
                if (!level.hasChunk(x, z))
                    continue;
                for (BlockEntity be : level.getChunk(x, z).getBlockEntities().values()) {
                    BlockPos other = be.getBlockPos();
                    if (be instanceof BoardingStationBlockEntity && !other.equals(pos)
                            && other.distSqr(pos) <= TRANSFER_RANGE * TRANSFER_RANGE && SableCompat.sameFrame(level, pos, other))
                        near.add(other);
                }
            }
        return near;
    }

    /** Every station that can be reached from the one at {@code start}, fewest changes first. */
    public static List<Reach> destinations(Level level, BlockPos start) {
        return explore(level, start).entrySet().stream()
            .filter(entry -> !entry.getKey().equals(start))
            .map(entry -> entry.getValue().reach())
            .sorted(Comparator.comparingInt(Reach::changes).thenComparingInt(Reach::blocks))
            .toList();
    }

    /**
     * The first leg from the station at {@code start} to the one at {@code goal}, or null. An empty route means the goal is
     * only a walk away.
     */
    public static Leg plan(Level level, BlockPos start, BlockPos goal) {
        Found found = explore(level, start).get(goal);
        if (found == null)
            return null;
        List<Line> changes = new ArrayList<>();
        for (Line line = found.line(); line.parent() != null; line = line.parent())
            changes.add(0, line);
        BlockPos board = start;
        int next = 0;
        while (next < changes.size() && changes.get(next).exit().equals(board))
            board = changes.get(next++).entry();
        BlockPos end = next < changes.size() ? changes.get(next).exit() : goal;
        byte[] route = board.equals(end) ? new byte[0] : RiderRoutes.path(level, board, end);
        return route == null ? null : new Leg(board, route, end);
    }
}
