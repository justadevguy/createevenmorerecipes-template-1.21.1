package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pyro chat 6, Heat Conduit + Vent: walks a line of Heat Conduits (any face-touching conduits, at most {@value #MAX_CONDUITS}). The
 * heater sits right under a conduit, the Heat Vent right on top of one; the vent copies the heater's heat (Seething drops to Kindled
 * after {@value #SEETHING_REACH} conduits, Ultra never passes) and the heater gets the vent's demand through
 * {@code HeatDemand.required}, so a Coke Firebox, Lava Heater or Pyro burner under a conduit only burns while the machine on the vent
 * works. One heater per vent and one vent per heater: a heater serves only the vent nearest to it, and a vent draws from the nearest
 * heater that serves it, so a second vent never gives heat nobody burns for.
 */
public final class HeatConduits {

    public static final int MAX_CONDUITS = 16;
    public static final int SEETHING_REACH = 8;
    /** Conduits one search looks at, so a solid mass of conduits stays cheap. */
    private static final int MAX_VISITED = 64;

    /** Nesting guard: vent -> conduit -> vent chains are allowed, loops are cut here. */
    private static final ThreadLocal<int[]> DEPTH = ThreadLocal.withInitial(() -> new int[1]);
    private static final int MAX_DEPTH = 4;

    private HeatConduits() {}

    public static boolean isConduit(BlockState state) {
        return state.getBlock() instanceof HeatConduitBlock;
    }

    /** A block a conduit can draw heat from: anything with Create's heat property, or a passive heater (campfire, lava). */
    public static boolean isHeater(BlockState state) {
        return !isConduit(state) && (state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) || BasinBlockEntity.getHeatLevelOf(state) != HeatLevel.NONE);
    }

    /** The heater feeding the vent at {@code vent} and how many conduits away it is. */
    private static int reach(BlockState conduit) {
        return conduit.getBlock() instanceof HeatConduitBlock block ? block.reach() : 0;
    }

    /** Most positions one search looks at. */
    private static int limit(BlockState first) {
        return Math.max(MAX_VISITED, 4 * reach(first));
    }

    public record Source(BlockPos pos, int conduits) {}

    /** The nearest heater under the line that starts right below the vent and that serves this vent ({@link #findVent}), or null. */
    public static @Nullable Source findSource(Level level, BlockPos vent) {
        BlockPos start = vent.below();
        if (!isConduit(level.getBlockState(start)))
            return null;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        ArrayDeque<Integer> depth = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(start);
        depth.add(1);
        seen.add(start);
        for (int visited = 0; visited < limit(level.getBlockState(start)) && !queue.isEmpty(); visited++) {
            BlockPos at = queue.poll();
            int d = depth.poll();
            BlockPos below = at.below();
            if (!below.equals(vent) && isHeater(level.getBlockState(below)) && vent.equals(findVent(level, below)))
                return new Source(below.immutable(), d);
            if (d >= reach(level.getBlockState(at)))
                continue;
            for (Direction dir : Direction.values()) {
                BlockPos next = at.relative(dir);
                if (seen.add(next) && level.isLoaded(next) && isConduit(level.getBlockState(next))) {
                    queue.add(next);
                    depth.add(d + 1);
                }
            }
        }
        return null;
    }

    /** The vent nearest to {@code heater} on the line that starts right above it (the one it serves), or null. */
    public static @Nullable BlockPos findVent(Level level, BlockPos heater) {
        BlockPos start = heater.above();
        if (!isConduit(level.getBlockState(start)))
            return null;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        ArrayDeque<Integer> depth = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(start);
        depth.add(1);
        seen.add(start);
        for (int visited = 0; visited < limit(level.getBlockState(start)) && !queue.isEmpty(); visited++) {
            BlockPos at = queue.poll();
            int d = depth.poll();
            BlockPos above = at.above();
            if (level.getBlockState(above).getBlock() instanceof HeatVentBlock)
                return above.immutable();
            if (d >= reach(level.getBlockState(at)))
                continue;
            for (Direction dir : Direction.values()) {
                BlockPos next = at.relative(dir);
                if (seen.add(next) && level.isLoaded(next) && isConduit(level.getBlockState(next))) {
                    queue.add(next);
                    depth.add(d + 1);
                }
            }
        }
        return null;
    }

    /** The heat a vent shows for a source: Seething cools to Kindled past the reach, smouldering stays smouldering. */
    public static HeatLevel carried(HeatLevel source, int conduits, int superheatReach) {
        if (source == HeatLevel.SEETHING && conduits > superheatReach)
            return HeatLevel.KINDLED;
        return source == HeatLevel.FADING ? HeatLevel.SMOULDERING : source;
    }

    /**
     * Called by {@code HeatDemand.required} when a conduit sits on the heater: the demand of the work on the vent at the line's
     * end, but only if that vent draws from this heater. {@link HeatCondition#NONE} otherwise.
     */
    public static HeatCondition demandThrough(Level level, BlockPos heater) {
        int[] depth = DEPTH.get();
        if (depth[0] >= MAX_DEPTH)
            return HeatCondition.NONE;
        depth[0]++;
        try {
            BlockPos vent = findVent(level, heater);
            if (vent == null || !(level.getBlockEntity(vent) instanceof HeatVentBlockEntity be) || !heater.equals(be.sourcePos()))
                return HeatCondition.NONE;
            return HeatWork.condition(HeatWork.find(level, vent));
        } finally {
            depth[0]--;
        }
    }
}
