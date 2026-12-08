package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The graph of one connected group of Pneumatic Tube parts, built by a breadth first search from any part and cached on
 * every block entity of the group ({@link PneumaticNodeBlockEntity#network()}). Anything that could change it (a part
 * placed, removed or changed, a neighbour of a part changing, a chunk loading or unloading) sets {@link #valid} to
 * false, and the next part to need it builds a new one: nothing scans the world each tick. It knows each part's
 * connections, the compressors and fans that power it and how many stacks are in flight, and plans routes.
 */
public final class PneumaticNetwork {

    /** Parts beyond this many are left out of the network (a guard against runaway searches). */
    private static final int MAX_NODES = 4096;
    private static final Direction[] DIRECTIONS = Direction.values();

    boolean valid = true;
    /** Stacks in flight (held by parts, including endpoints' blocked ones). */
    int inFlight;
    /** Part position (as a long) to its bit mask of connected sides. */
    private final Long2ByteOpenHashMap connections = new Long2ByteOpenHashMap();
    private final LongArrayList compressors = new LongArrayList();
    private final List<FanSource> fans = new ArrayList<>();
    private long speedTime = Long.MIN_VALUE;
    private float speed;

    private record FanSource(BlockPos pos, Direction toward) {}

    /** A planned route: the directions from the source to the destination endpoint, and how many items it will take. */
    public record Plan(byte[] route, BlockPos destination, int accepted) {}

    private PneumaticNetwork() {}

    /** Builds the network the part at {@code start} is in and gives it to every part of it. */
    static void build(Level level, BlockPos start) {
        PneumaticNetwork network = new PneumaticNetwork();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        LongOpenHashSet seen = new LongOpenHashSet();
        queue.add(start);
        seen.add(start.asLong());
        while (!queue.isEmpty() && network.connections.size() < MAX_NODES) {
            BlockPos pos = queue.poll();
            PneumaticNodeBlockEntity node = PneumaticNodeBlockEntity.at(level, pos);
            if (node == null)
                continue;
            node.network = network;
            network.inFlight += node.heldCount();
            BlockState state = node.getBlockState();
            int mask = 0;
            for (Direction dir : DIRECTIONS) {
                BlockPos next = pos.relative(dir);
                if (!level.isLoaded(next))
                    continue;
                if (!PneumaticBlock.connected(state, dir)) {
                    // An open end next to a fan: the fan powers the network when it blows into it.
                    if (level.getBlockEntity(next) instanceof EncasedFanBlockEntity)
                        network.fans.add(new FanSource(next, dir.getOpposite()));
                    continue;
                }
                BlockState nextState = level.getBlockState(next);
                if (nextState.getBlock() instanceof AirCompressorBlock) {
                    network.compressors.add(next.asLong());
                } else if (nextState.getBlock() instanceof PneumaticBlock<?> && PneumaticBlock.connected(nextState, dir.getOpposite())) {
                    mask |= 1 << dir.get3DDataValue();
                    if (seen.add(next.asLong())) {
                        queue.add(next);
                    }
                }
            }
            network.connections.put(pos.asLong(), (byte) mask);
        }
    }

    /** Whether the part at {@code pos} has a connection through {@code dir} to another part of the network. */
    private boolean linked(long pos, Direction dir) {
        return (connections.get(pos) & (1 << dir.get3DDataValue())) != 0;
    }

    // ---- Power --------------------------------------------------------------------------------------------------

    /**
     * Blocks per tick items are launched at: the best source. A compressor gives {@code |RPM| / 32} (cap 8, at least 32
     * RPM); an Encased Fan blowing into an open end gives {@code |RPM| / 64} (cap 4). Worked out once a game tick.
     */
    public float speed(Level level) {
        long now = level.getGameTime();
        if (now == speedTime)
            return speed;
        float best = 0;
        for (int i = 0; i < compressors.size(); i++) {
            BlockPos pos = BlockPos.of(compressors.getLong(i));
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AirCompressorBlockEntity compressor)
                best = Math.max(best, compressor.provided());
        }
        for (FanSource source : fans) {
            if (level.isLoaded(source.pos()) && level.getBlockEntity(source.pos()) instanceof EncasedFanBlockEntity fan
                && fan.getAirFlowDirection() == source.toward())
                best = Math.max(best, Math.min(4f, Math.abs(fan.getSpeed()) / 64f));
        }
        speed = best;
        speedTime = now;
        return best;
    }

    // ---- Routing ------------------------------------------------------------------------------------------------

    /**
     * Plans the route of {@code stack} from the endpoint {@code source}: a breadth first search over the cached graph
     * for the nearest insert endpoint that takes some of the stack. A junction with a filter sends a matching stack out
     * of its marked side only and the others out of its other sides; a stack never turns back. Ties go to the exit
     * the part's round robin counter points at (the counters of the parts on the chosen route advance). Null when
     * nothing takes the stack.
     */
    public Plan plan(Level level, PneumaticEndpointBlockEntity source, ItemStack stack) {
        BlockPos start = source.getBlockPos();
        long startKey = start.asLong();
        Long2LongOpenHashMap parent = new Long2LongOpenHashMap();
        Long2ByteOpenHashMap via = new Long2ByteOpenHashMap();
        Long2IntOpenHashMap seen = new Long2IntOpenHashMap();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.put(startKey, 0);
        queue.add(start);
        PneumaticEndpointBlockEntity found = null;
        int foundAccepted = 0;
        while (!queue.isEmpty() && found == null) {
            BlockPos pos = queue.poll();
            long key = pos.asLong();
            PneumaticNodeBlockEntity node = key == startKey ? source : PneumaticNodeBlockEntity.at(level, pos);
            if (node == null)
                continue;
            Direction from = null;
            if (key != startKey) {
                if (node instanceof PneumaticEndpointBlockEntity endpoint) {
                    int accepted = endpoint.acceptedCount(stack);
                    if (accepted > 0) {
                        found = endpoint;
                        foundAccepted = accepted;
                    }
                    continue;
                }
                from = Direction.from3DDataValue(via.get(key)).getOpposite();
            }
            int outputMask = exitMask(node, stack, from);
            int offset = Math.floorMod(node.rr, 6);
            for (int i = 0; i < 6; i++) {
                Direction dir = DIRECTIONS[(i + offset) % 6];
                if ((outputMask & (1 << dir.get3DDataValue())) == 0 || !linked(key, dir))
                    continue;
                BlockPos next = pos.relative(dir);
                long nextKey = next.asLong();
                if (seen.containsKey(nextKey))
                    continue;
                seen.put(nextKey, seen.get(key) + 1);
                parent.put(nextKey, key);
                via.put(nextKey, (byte) dir.get3DDataValue());
                queue.add(next);
            }
        }
        if (found == null)
            return null;
        LongArrayList path = new LongArrayList();
        long cursor = found.getBlockPos().asLong();
        while (cursor != startKey) {
            path.add(cursor);
            cursor = parent.get(cursor);
        }
        byte[] route = new byte[path.size()];
        for (int i = 0; i < route.length; i++)
            route[i] = via.get(path.getLong(route.length - 1 - i));
        // The parts on the route move their round robin on, so the next stack tries another branch first.
        source.rr++;
        for (int i = 0; i < path.size(); i++) {
            PneumaticNodeBlockEntity node = PneumaticNodeBlockEntity.at(level, BlockPos.of(path.getLong(i)));
            if (node instanceof PneumaticJunctionBlockEntity)
                node.rr++;
        }
        return new Plan(route, found.getBlockPos(), foundAccepted);
    }

    /** Bit mask of the sides {@code stack} may leave {@code node} through (never back through {@code from}). */
    private static int exitMask(PneumaticNodeBlockEntity node, ItemStack stack, Direction from) {
        int mask = 0b111111;
        if (from != null)
            mask &= ~(1 << from.get3DDataValue());
        if (node instanceof PneumaticJunctionBlockEntity junction && junction.hasFilter()) {
            int output = 1 << node.getBlockState().getValue(PneumaticJunctionBlock.OUTPUT).get3DDataValue();
            mask = junction.matches(stack) ? mask & output : mask & ~output;
        }
        return mask;
    }
}
