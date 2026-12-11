package com.more_recipes.even_more_recipes.ironworks.mechanics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStoreBlockEntity;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ironworks.radiator.CastIronRadiatorBlockEntity;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Shared heat-bus lookup between adjacent {@link CastIronRadiatorBlockEntity},
 * {@link ThermalStoreBlockEntity}, and {@link HeatDemander} blocks.
 */
public final class ThermalNetwork {

    public static final int MAX_BUS_BLOCKS = 32;

    private ThermalNetwork() {}

    /**
     * Collects all connected heat-bus block entities (radiators, thermal stores, and heat demanders)
     * reachable from {@code origin} within {@link #MAX_BUS_BLOCKS}.
     */
    public static List<BlockEntity> findConnectedNodes(Level level, BlockPos origin) {
        List<BlockEntity> nodes = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();

        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && nodes.size() < MAX_BUS_BLOCKS) {
            BlockPos current = queue.poll();
            BlockEntity be = level.getBlockEntity(current);
            if (isHeatBusNode(be)) {
                nodes.add(be);
            }
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (!visited.add(next)) {
                    continue;
                }
                BlockEntity nextBe = level.getBlockEntity(next);
                if (isHeatBusNode(nextBe)) {
                    queue.add(next);
                }
            }
        }
        return nodes;
    }

    /**
     * Returns true if any connected {@link HeatDemander} in the thermal network is currently demanding heat.
     */
    public static boolean hasActiveHeatDemand(Level level, BlockPos origin) {
        for (BlockEntity be : findConnectedNodes(level, origin)) {
            if (be instanceof HeatDemander demander && demander.heatDemand() != HeatCondition.NONE) {
                return true;
            }
        }
        return false;
    }

    public static boolean isHeatBusNode(BlockEntity be) {
        return be instanceof CastIronRadiatorBlockEntity
            || be instanceof ThermalStoreBlockEntity
            || be instanceof HeatDemander;
    }
}
