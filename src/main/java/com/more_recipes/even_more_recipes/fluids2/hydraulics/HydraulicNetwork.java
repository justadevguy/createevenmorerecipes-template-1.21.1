package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids2.hydraulics.press.HydrostaticPressBlockEntity;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One connected group of Hydraulic Lines and machines. The topology (members, size, distances from the Power Units) is
 * fixed when the group is built; the power is worked out once per tick by {@link #update}.
 *
 * <p>Power: every driving Power Unit adds {@code impact x rpm}. The group is summed up as an equivalent unit speed
 * {@link #rpm()} (power / total impact) and the total impact {@link #impact()}, so a Motor turns at {@code rpm x ratio}
 * and offers {@code impact x efficiency / consumers / ratio} SU per RPM: its power is the group's power times its
 * efficiency, divided by the consumers (Motors, and Presses that worked in the last 5 seconds).
 *
 * <p>Hold: when the drive stops (no fluid, a stalled unit) and Accumulators hold fluid, up to
 * {@value #MAX_ACCUMULATORS} of them each spend {@value #HOLD_COST} mB for {@value #HOLD_TICKS} ticks during which the
 * speed falls linearly to zero.
 */
public final class HydraulicNetwork {

    public static final int HARD_MAX = 160;
    public static final int MAX_ACCUMULATORS = 4;
    public static final int HOLD_TICKS = 100;
    public static final int HOLD_COST = 100;
    /** A Press counts as a consumer for this many ticks after it last worked. */
    public static final int PRESS_ACTIVE_TICKS = 100;
    /** SU per equivalent RPM a Hydrostatic Press takes. */
    public static final int PRESS_IMPACT = 20;
    public static final float SYNTHETIC_BONUS = 0.03f;
    public static final int DISTANCE_PER_PERCENT = 16;

    private final long[] nodes;
    private final Long2IntOpenHashMap distance;
    private final List<PowerUnitBlockEntity> units = new ArrayList<>();
    private final List<MotorBlockEntity> motors = new ArrayList<>();
    private final List<HydrostaticPressBlockEntity> presses = new ArrayList<>();
    private final List<AccumulatorBlockEntity> accumulators = new ArrayList<>();
    private final int lines;
    private final HydraulicTier lineTier;
    private final boolean oversize;
    private boolean stale;
    private boolean partial;
    private long builtAt;

    private long updatedAt = -1;
    private float rpm;
    private float impact;
    private float synth;
    private int consumers = 1;
    /** The counted Motors and working Presses, without the floor of one. */
    private int rawConsumers;
    private boolean holding;
    private int holdLeft;
    private int holdTotal;
    private float lastRpm;
    private float lastImpact;
    private float lastSynth;

    private HydraulicNetwork(long[] nodes, Long2IntOpenHashMap distance, int lines, HydraulicTier lineTier, boolean oversize) {
        this.nodes = nodes;
        this.distance = distance;
        this.lines = lines;
        this.lineTier = lineTier;
        this.oversize = oversize;
    }

    // ---- Building -----------------------------------------------------------------------------------------------

    private static boolean isNode(BlockState state) {
        return state.getBlock() instanceof HydraulicLineBlock || state.getBlock() instanceof HydraulicPort;
    }

    /** Whether the node {@code a} (state {@code aState}) and its neighbour {@code b} in direction {@code d} are joined. */
    private static boolean joined(BlockState aState, Direction d, BlockState bState) {
        boolean aLine = aState.getBlock() instanceof HydraulicLineBlock;
        boolean bLine = bState.getBlock() instanceof HydraulicLineBlock;
        if (!aLine && !bLine)
            return false;
        if (aLine && aState.getValue(HydraulicLineBlock.prop(d)) != HydraulicLineBlock.Connection.LINK)
            return false;
        if (bLine && bState.getValue(HydraulicLineBlock.prop(d.getOpposite())) != HydraulicLineBlock.Connection.LINK)
            return false;
        return isNode(bState);
    }

    @Nullable
    static HydraulicNetwork build(Level level, BlockPos start) {
        if (!isNode(level.getBlockState(start)))
            return null;
        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayList order = new LongArrayList();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start.asLong());
        order.add(start.asLong());
        queue.add(start);
        boolean tooBig = false;
        while (!queue.isEmpty() && !tooBig) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            for (Direction d : Direction.values()) {
                BlockPos next = pos.relative(d);
                if (seen.contains(next.asLong()) || !level.isLoaded(next))
                    continue;
                if (!joined(state, d, level.getBlockState(next)))
                    continue;
                if (order.size() >= HARD_MAX) {
                    tooBig = true;
                    break;
                }
                seen.add(next.asLong());
                order.add(next.asLong());
                queue.add(next);
            }
        }

        boolean partial = false;
        for (long node : order) {
            BlockPos pos = BlockPos.of(node);
            for (Direction d : Direction.values())
                if (!level.isLoaded(pos.relative(d))) {
                    partial = true;
                    break;
                }
            if (partial)
                break;
        }
        int lineCount = 0;
        boolean castIron = false;
        boolean steel = false;
        List<BlockEntity> machines = new ArrayList<>();
        for (long node : order) {
            BlockPos pos = BlockPos.of(node);
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof HydraulicLineBlock line) {
                lineCount++;
                if (line.tier() == HydraulicTier.CAST_IRON)
                    castIron = true;
                else
                    steel = true;
            } else {
                BlockEntity be = level.getBlockEntity(pos);
                if (be != null)
                    machines.add(be);
            }
        }
        HydraulicTier tier = castIron || !steel ? HydraulicTier.CAST_IRON : HydraulicTier.STEEL;
        boolean oversize = tooBig || order.size() > tier.maxNetwork;

        // Distances from the nearest driving unit's position (any unit), in blocks along the lines.
        Long2IntOpenHashMap dist = new Long2IntOpenHashMap();
        dist.defaultReturnValue(0);
        ArrayDeque<BlockPos> frontier = new ArrayDeque<>();
        for (BlockEntity be : machines)
            if (be instanceof PowerUnitBlockEntity) {
                dist.put(be.getBlockPos().asLong(), 0);
                frontier.add(be.getBlockPos());
            }
        LongOpenHashSet members = new LongOpenHashSet(order);
        while (!frontier.isEmpty()) {
            BlockPos pos = frontier.poll();
            BlockState state = level.getBlockState(pos);
            int here = dist.get(pos.asLong());
            for (Direction d : Direction.values()) {
                BlockPos next = pos.relative(d);
                if (!members.contains(next.asLong()) || dist.containsKey(next.asLong()))
                    continue;
                if (!joined(state, d, level.getBlockState(next)))
                    continue;
                dist.put(next.asLong(), here + 1);
                frontier.add(next);
            }
        }

        HydraulicNetwork net = new HydraulicNetwork(order.toLongArray(), dist, lineCount, tier, oversize);
        net.partial = partial;
        net.builtAt = level.getGameTime();
        for (BlockEntity be : machines) {
            if (be instanceof PowerUnitBlockEntity u)
                net.units.add(u);
            else if (be instanceof MotorBlockEntity m)
                net.motors.add(m);
            else if (be instanceof HydrostaticPressBlockEntity p)
                net.presses.add(p);
            else if (be instanceof AccumulatorBlockEntity a)
                net.accumulators.add(a);
        }
        net.accumulators.sort(Comparator.comparingLong(a -> a.getBlockPos().asLong()));
        return net;
    }

    // ---- Topology ----------------------------------------------------------------------------------------------

    long[] nodes() {
        return nodes;
    }

    void markStale() {
        stale = true;
    }

    /** A group that touches an unloaded chunk is looked at again after 5 seconds, as nothing tells it the chunk loaded. */
    boolean needsRecheck(long now) {
        return partial && now - builtAt >= 100;
    }

    /** True once a block of the group changed: ask {@link HydraulicNetworks#get} again. */
    public boolean isStale() {
        return stale;
    }

    public int size() {
        return nodes.length;
    }

    public int lineCount() {
        return lines;
    }

    /** The most blocks this group may have: the weakest line grade in it decides. */
    public int maxSize() {
        return lineTier.maxNetwork;
    }

    public int baseEfficiency() {
        return lineTier.baseEfficiency;
    }

    /** Too big (or a hard limit hit): nothing in the group works. */
    public boolean isOversize() {
        return oversize;
    }

    public int unitCount() {
        return units.size();
    }

    public int accumulatorCount() {
        return Math.min(MAX_ACCUMULATORS, accumulators.size());
    }

    // ---- Power -------------------------------------------------------------------------------------------------

    /** Works the power out for the tick {@code now}; the first member to ask each tick does the work. */
    public void update(long now) {
        if (updatedAt == now)
            return;
        int dt = updatedAt < 0 ? 1 : (int) Math.max(1, now - updatedAt);
        updatedAt = now;

        int counted = 0;
        for (MotorBlockEntity m : motors)
            if (!m.isRemoved())
                counted++;
        for (HydrostaticPressBlockEntity p : presses)
            if (!p.isRemoved() && p.isCounted(now))
                counted++;
        rawConsumers = counted;
        consumers = Math.max(1, counted);

        if (oversize || lines == 0) {
            rpm = impact = synth = 0;
            holding = false;
            lastRpm = lastImpact = 0;
            return;
        }

        float power = 0;
        float sumImpact = 0;
        float synthPower = 0;
        for (PowerUnitBlockEntity u : units) {
            if (u.isRemoved() || !u.isDriving())
                continue;
            float p = u.tier().unitImpact * Math.abs(u.getSpeed());
            power += p;
            sumImpact += u.tier().unitImpact;
            if (u.isSynthetic())
                synthPower += p;
        }
        if (power > 0) {
            holding = false;
            lastRpm = power / sumImpact;
            lastImpact = sumImpact;
            lastSynth = synthPower / power;
            rpm = lastRpm;
            impact = lastImpact;
            synth = lastSynth;
            return;
        }

        if (!holding && lastImpact > 0) {
            int charged = 0;
            for (int i = 0; i < accumulatorCount(); i++)
                if (accumulators.get(i).spend(HOLD_COST))
                    charged++;
            if (charged > 0) {
                holding = true;
                holdTotal = holdLeft = charged * HOLD_TICKS;
            } else {
                lastRpm = lastImpact = 0;
            }
        }
        if (holding) {
            holdLeft -= dt;
            if (holdLeft <= 0) {
                holding = false;
                lastRpm = lastImpact = 0;
                rpm = impact = synth = 0;
                return;
            }
            rpm = lastRpm * holdLeft / holdTotal;
            impact = lastImpact;
            synth = lastSynth;
            return;
        }
        rpm = impact = synth = 0;
    }

    /** Equivalent unit speed: what a Motor with ratio 1 turns at. 0 without a drive. */
    public float rpm() {
        return rpm;
    }

    /** Total impact (SU per RPM) of the driving units. */
    public float impact() {
        return impact;
    }

    public boolean isHolding() {
        return holding;
    }

    /** Ticks of hold left (0 when not holding). */
    public int holdTicksLeft() {
        return holding ? holdLeft : 0;
    }

    public int consumers() {
        return consumers;
    }

    /** Efficiency (0.1 to 1) of the power delivered to the block at {@code pos}. */
    public float efficiencyAt(BlockPos pos) {
        float percent = lineTier.baseEfficiency - distance.get(pos.asLong()) / DISTANCE_PER_PERCENT
            + 100 * SYNTHETIC_BONUS * synth;
        return Mth.clamp(percent / 100f, 0.1f, 1f);
    }

    /** The speed a Press at {@code pos} would work at, in equivalent Mechanical Press RPM (before its tier multiplier). */
    public float pressRpm(HydrostaticPressBlockEntity press, long now) {
        if (oversize || impact <= 0 || rpm <= 0)
            return 0;
        int n = Math.max(1, rawConsumers + (press.isCounted(now) ? 0 : 1));
        return rpm * impact * efficiencyAt(press.getBlockPos()) / n / PRESS_IMPACT;
    }
}
