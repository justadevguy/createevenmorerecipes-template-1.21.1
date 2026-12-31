package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Who asks a cold source for cold: the {@link ColdDemander}s next to it, and the ones next to the Cold Manifolds that carry
 * its cold. The Cold Plate and the Ice Chest call {@link #demanded} on their (cached) check, never per tick.
 */
public final class ColdNetwork {
    /** Upper bound of manifolds one source walks (a line is at most {@link ColdManifoldBlock#MAX_HOPS} long, but it may branch). */
    private static final int MAX_NODES = 96;

    private ColdNetwork() {}

    /**
     * True if a machine next to {@code source} or next to a manifold chain that shows {@code mine} (the source's own level)
     * asks for cold that {@code mine} satisfies.
     */
    public static boolean demanded(Level level, BlockPos source, ColdLevel mine) {
        ArrayDeque<BlockPos> queue = null;
        Set<BlockPos> seen = null;
        for (Direction side : Direction.values()) {
            BlockPos next = source.relative(side);
            if (asks(level, next, mine))
                return true;
            if (isCarrier(level.getBlockState(next), mine)) {
                if (queue == null) {
                    queue = new ArrayDeque<>();
                    seen = new HashSet<>();
                    seen.add(source);
                }
                if (seen.add(next))
                    queue.add(next);
            }
        }
        // Flood the chain: only manifolds showing exactly this source's level, so a weaker plate does not drain for a
        // chain a stronger one feeds.
        while (queue != null && !queue.isEmpty()) {
            BlockPos node = queue.poll();
            for (Direction side : Direction.values()) {
                BlockPos next = node.relative(side);
                if (seen.contains(next))
                    continue;
                if (asks(level, next, mine))
                    return true;
                if (seen.size() < MAX_NODES && isCarrier(level.getBlockState(next), mine)) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    private static boolean isCarrier(BlockState state, ColdLevel mine) {
        return state.getBlock() instanceof ColdManifoldBlock && state.getValue(ColdManifoldBlock.COLD) == mine;
    }

    private static boolean asks(Level level, BlockPos pos, ColdLevel mine) {
        if (!(level.getBlockEntity(pos) instanceof ColdDemander demander))
            return false;
        ColdLevel need = demander.coldDemand();
        return need != ColdLevel.NONE && mine.satisfies(need);
    }
}
