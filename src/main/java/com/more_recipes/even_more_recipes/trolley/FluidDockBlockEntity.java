package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Fluid Dock: the Fluid Station's rules, {@link Trolleys#FLUID_DOCK_PER_ROUND} mB every {@link Trolleys#FLUID_DOCK_INTERVAL} ticks. */
public class FluidDockBlockEntity extends FluidStationBlockEntity {

    public FluidDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int interval() {
        return Trolleys.FLUID_DOCK_INTERVAL;
    }

    @Override
    protected int perRound() {
        return Trolleys.FLUID_DOCK_PER_ROUND;
    }
}
