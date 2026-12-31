package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Polls adjacent Frogports on {@code lazyTick} to emit backpressure redstone signals when full. */
public class CastIronFrogportDockBlockEntity extends SmartBlockEntity {

    private int fillLevel;

    public CastIronFrogportDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int fillComparator() {
        return fillLevel;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        int measured = CastIronFrogportDockBlock.measureAdjacentFill(level, worldPosition);
        if (measured != fillLevel) {
            fillLevel = measured;
            BlockState state = getBlockState();
            boolean full = fillLevel >= 15;
            if (state.hasProperty(CastIronFrogportDockBlock.FULL)
                && state.getValue(CastIronFrogportDockBlock.FULL) != full) {
                level.setBlock(worldPosition, state.setValue(CastIronFrogportDockBlock.FULL, full), Block.UPDATE_ALL);
            }
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }
}
