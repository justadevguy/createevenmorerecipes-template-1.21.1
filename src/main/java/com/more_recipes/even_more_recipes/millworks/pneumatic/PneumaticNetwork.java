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
    /** Most stacks in flight (from the lane of the part the network was built from). */
    int maxInFlight = PneumaticNodeBlockEntity.MAX_IN_FLIGHT;
    /** Part position (as a long) to its bit mask of connected sides. */
    private final Long2ByteOpenHashMap connections = new Long2ByteOpenHashMap();
    private final LongArrayList compressors = new LongArrayList();
    private final List<FanSource> fans = new ArrayList<>();
    private long speedTime = Long.MIN_VALUE;
    private float speed;

    private record FanSource(BlockPos pos, Direction toward) {}

    /**
     * A planned route: the directions from the source to the destination endpoint, how many items it will take, and
     * the lowest {@link PneumaticNodeBlockEntity#speedCap()} along it (the launch speed is never above it).
     */
    public record Plan(byte[] route, BlockPos destination, int accepted, float cap) {}

    public int inFlight() {
        return inFlight;
    }

    public int maxInFlight() {
        return maxInFlight;
    }

    /** Whether another stack may be launched now. */
    public boolean hasRoom() {
        return inFlight < maxInFlight;
    }

    /** Counts a stack in ({@code +1}, launched) or out ({@code -1}, delivered or dropped). */
    public void addFlight(int delta) {
        inFlight = Math.max(0, inFlight + delta);
    }

    /** Positions (as longs) of every part of this network, for tools that look for one kind of part on a click; never scan this each tick. */
    public it.unimi.dsi.fastutil.longs.LongSet partPositions() {
        return connections.keySet();
    }

    /** Arrivals counted per bucket of {@value #BUCKET_TICKS} ticks over {@value #BUCKETS} buckets (one minute): the Line Monitor's throughput. A rebuilt network starts counting again. */
    private static final int BUCKET_TICKS = 100;
    private static final int BUCKETS = 12;
    private final int[] arrivals = new int[BUCKETS];
    private long arrivalBucket = Long.MIN_VALUE;

    /** Counts a stack that reached the end of its route now (trolleys: taken in by a station, depot or post). */
    public void recordArrival(long gameTime) {
        roll(gameTime);
        arrivals[(int) Math.floorMod(gameTime / BUCKET_TICKS, (long) BUCKETS)]++;
    }

    /** Arrivals during the last minute (the current bucket included), per minute. */
    public int arrivalsPerMinute(long gameTime) {
        roll(gameTime);
        int total = 0;
        for (int count : arrivals)
            total += count;
        return total;
    }

    /** Empties the buckets that have passed since the last count. */
    private void roll(long gameTime) {
        long bucket = gameTime / BUCKET_TICKS;
        if (arrivalBucket == Long.MIN_VALUE || bucket - arrivalBucket >= BUCKETS) {
            java.util.Arrays.fill(arrivals, 0);
        } else {
            for (long b = arrivalBucket + 1; b <= bucket; b++)
                arrivals[(int) Math.floorMod(b, (long) BUCKETS)] = 0;
        }
        arrivalBucket = Math.max(arrivalBucket, bucket);
    }

    private PneumaticNetwork() {}

    /** Builds the network the part at {@code start} is in and gives it to every part of it. */
    static void build(Level level, BlockPos start) {
        PneumaticNetwork network = new PneumaticNetwork();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        LongOpenHashSet seen = new LongOpenHashSet();
        queue.add(start);
        seen.add(start.asLong());
        int lane = 0;
        if (level.getBlockState(start).getBlock() instanceof PneumaticBlock<?> startBlock) {
            lane = startBlock.lane();
            // Trolley lines take the lowest limit of their parts (rails limit, other parts do not); the others the start part's.
            network.maxInFlight = lane == PneumaticBlock.TROLLEY_LANE ? Integer.MAX_VALUE : startBlock.maxInFlight();
        }
        while (!queue.isEmpty() && network.connections.size() < MAX_NODES) {
            BlockPos pos = queue.poll();
            PneumaticNodeBlockEntity node = PneumaticNodeBlockEntity.at(level, pos);
            if (node == null)
                continue;
            node.network = network;
            network.inFlight += node.heldCount();
            BlockState state = node.getBlockState();
            if (lane == PneumaticBlock.TROLLEY_LANE && state.getBlock() instanceof PneumaticBlock<?> part)
                network.maxInFlight = Math.min(network.maxInFlight, part.maxInFlight());
            int mask = 0;
            for (Direction dir : DIRECTIONS) {
                BlockPos next = pos.relative(dir);
                if (!level.isLoaded(next))
                    continue;
                if (!PneumaticBlock.connected(state, dir)) {
                    // An open end next to a fan: the fan powers the network when it blows into it.
                    if (lane != PneumaticBlock.TROLLEY_LANE && level.getBlockEntity(next) instanceof EncasedFanBlockEntity)
                        network.fans.add(new FanSource(next, dir.getOpposite()));
                    continue;
                }
                BlockState nextState = level.getBlockState(next);
                if (nextState.getBlock() instanceof AirCompressorBlock compressor) {
                    if (compressor.powersLane(lane))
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
        if (network.maxInFlight == Integer.MAX_VALUE) // a trolley line with no rail: the Frontier number
            network.maxInFlight = PneumaticBlock.TROLLEY_BASE_IN_FLIGHT;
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

    /** {@link #plan(Level, PneumaticNodeBlockEntity, ItemStack, int)} with no range limit (Millworks item tubes). */
    public Plan plan(Level level, PneumaticNodeBlockEntity source, ItemStack stack) {
        return plan(level, source, stack, Integer.MAX_VALUE);
    }

    /**
     * Plans the route of {@code stack} from the part {@code source}: a breadth first search over the cached graph for
     * the nearest terminal ({@link PneumaticNodeBlockEntity#isTerminal()}) that takes some of the stack. Each part
     * says which sides the stack may leave it through ({@link PneumaticNodeBlockEntity#exitMask}, never back) and
     * whether it carries the stack at all; a stack never runs more than {@code maxRun} parts after the source or the
     * last part that {@link PneumaticNodeBlockEntity#resetsRange() resets the range} (only the first, shortest way to
     * each part is tried). A fallback terminal ({@link PneumaticNodeBlockEntity#isFallback()}) is used only when no
     * other terminal takes the stack (the nearest one). A terminal that {@link PneumaticNodeBlockEntity#passThrough() passes through} lets the search
     * (and the stack) go on beyond it when it does not take the stack. Ties go to the exit the part's round robin counter points at
     * (the counters of the source and the junctions on the chosen route advance). Null when nothing takes the stack.
     */
    public Plan plan(Level level, PneumaticNodeBlockEntity source, ItemStack stack, int maxRun) {
        BlockPos start = source.getBlockPos();
        long startKey = start.asLong();
        Long2LongOpenHashMap parent = new Long2LongOpenHashMap();
        Long2ByteOpenHashMap via = new Long2ByteOpenHashMap();
        // Parts run since the source or the last range reset, per visited part.
        Long2IntOpenHashMap run = new Long2IntOpenHashMap();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        run.put(startKey, 0);
        queue.add(start);
        PneumaticNodeBlockEntity found = null;
        int foundAccepted = 0;
        PneumaticNodeBlockEntity fallback = null;
        int fallbackAccepted = 0;
        while (!queue.isEmpty() && found == null) {
            BlockPos pos = queue.poll();
            long key = pos.asLong();
            PneumaticNodeBlockEntity node = key == startKey ? source : PneumaticNodeBlockEntity.at(level, pos);
            if (node == null)
                continue;
            Direction from = null;
            if (key != startKey) {
                if (node.isTerminal()) {
                    int accepted = node.acceptedCount(stack);
                    if (accepted > 0) {
                        if (!node.isFallback()) {
                            found = node;
                            foundAccepted = accepted;
                        } else if (fallback == null) {
                            fallback = node;
                            fallbackAccepted = accepted;
                        }
                    }
                    if (found != null || !node.passThrough())
                        continue;
                }
                from = Direction.from3DDataValue(via.get(key)).getOpposite();
            }
            int outputMask = node.exitMask(stack, from);
            int offset = Math.floorMod(node.rr, 6);
            int nextRun = node.resetsRange() ? 1 : run.get(key) + 1;
            if (nextRun > maxRun)
                continue;
            for (int i = 0; i < 6; i++) {
                Direction dir = DIRECTIONS[(i + offset) % 6];
                if ((outputMask & (1 << dir.get3DDataValue())) == 0 || !linked(key, dir))
                    continue;
                BlockPos next = pos.relative(dir);
                long nextKey = next.asLong();
                if (run.containsKey(nextKey))
                    continue;
                PneumaticNodeBlockEntity nextNode = PneumaticNodeBlockEntity.at(level, next);
                if (nextNode == null || !nextNode.carries(stack))
                    continue;
                run.put(nextKey, nextRun);
                parent.put(nextKey, key);
                via.put(nextKey, (byte) dir.get3DDataValue());
                queue.add(next);
            }
        }
        if (found == null) {
            found = fallback;
            foundAccepted = fallbackAccepted;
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
        float cap = source.speedCap();
        for (int i = 0; i < path.size(); i++) {
            PneumaticNodeBlockEntity node = PneumaticNodeBlockEntity.at(level, BlockPos.of(path.getLong(i)));
            if (node == null)
                continue;
            if (node.advancesRoundRobin())
                node.rr++;
            node.onRouted();
            cap = Math.min(cap, node.speedCap());
        }
        return new Plan(route, found.getBlockPos(), foundAccepted, cap);
    }

    /** Nested {@link #reaches} searches running (an overflow switch asking about a line that holds another one). */
    private static int reachDepth;

    /**
     * Whether a terminal that takes {@code stack} now can be reached from the part at {@code start} by going out of it
     * through {@code first}: the same search as {@link #plan} (exit masks, carries, pass-through terminals, fallbacks count)
     * without choosing anything or moving any round robin counter. Used by the trolley Overflow and Ratio Switches while a
     * route is being planned, so it runs only at launch. A switch nested more than 3 deep answers true.
     */
    public boolean reaches(Level level, BlockPos start, Direction first, ItemStack stack) {
        long startKey = start.asLong();
        if (!linked(startKey, first))
            return false;
        if (reachDepth >= 3)
            return true;
        reachDepth++;
        try {
            Long2ByteOpenHashMap via = new Long2ByteOpenHashMap();
            LongOpenHashSet seen = new LongOpenHashSet();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            seen.add(startKey);
            BlockPos firstPos = start.relative(first);
            PneumaticNodeBlockEntity firstNode = PneumaticNodeBlockEntity.at(level, firstPos);
            if (firstNode == null || !firstNode.carries(stack))
                return false;
            seen.add(firstPos.asLong());
            via.put(firstPos.asLong(), (byte) first.get3DDataValue());
            queue.add(firstPos);
            while (!queue.isEmpty()) {
                BlockPos pos = queue.poll();
                long key = pos.asLong();
                PneumaticNodeBlockEntity node = PneumaticNodeBlockEntity.at(level, pos);
                if (node == null)
                    continue;
                if (node.isTerminal()) {
                    if (node.acceptedCount(stack) > 0)
                        return true;
                    if (!node.passThrough())
                        continue;
                }
                Direction from = Direction.from3DDataValue(via.get(key)).getOpposite();
                int mask = node.exitMask(stack, from);
                for (Direction dir : DIRECTIONS) {
                    if ((mask & (1 << dir.get3DDataValue())) == 0 || !linked(key, dir))
                        continue;
                    BlockPos next = pos.relative(dir);
                    if (!seen.add(next.asLong()))
                        continue;
                    PneumaticNodeBlockEntity nextNode = PneumaticNodeBlockEntity.at(level, next);
                    if (nextNode == null || !nextNode.carries(stack))
                        continue;
                    via.put(next.asLong(), (byte) dir.get3DDataValue());
                    queue.add(next);
                }
            }
            return false;
        } finally {
            reachDepth--;
        }
    }
}
