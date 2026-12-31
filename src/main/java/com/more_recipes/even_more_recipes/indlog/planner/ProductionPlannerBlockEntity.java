package com.more_recipes.even_more_recipes.indlog.planner;

import com.more_recipes.even_more_recipes.network.dispatch.DispatchCoreBlockEntity;
import com.more_recipes.even_more_recipes.network.dispatch.DispatchPlanner;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Production Planner: the Dispatch Core's screen, goals, Display Source and ports, but it breaks a goal into
 * sub-goals one level deeper ({@link #DEPTH} instead of {@link DispatchPlanner#MAX_DEPTH}) and re-plans every
 * {@link #PLAN_INTERVAL} ticks instead of 100. A goal like "Steel Gear" can reach back to the ore a port is
 * crushing. One planner (or core) per network.
 */
public class ProductionPlannerBlockEntity extends DispatchCoreBlockEntity {

    public static final int DEPTH = DispatchPlanner.MAX_DEPTH + 1;
    public static final int PLAN_INTERVAL = 60;

    public ProductionPlannerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int planDepth() {
        return DEPTH;
    }

    @Override
    protected int interval() {
        return PLAN_INTERVAL;
    }
}
