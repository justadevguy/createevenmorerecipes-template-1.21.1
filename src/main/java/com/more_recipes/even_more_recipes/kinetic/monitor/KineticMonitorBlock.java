package com.more_recipes.even_more_recipes.kinetic.monitor;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * Kinetic Monitor: a steel-cased gauge on a shaft ({@code AXIS}) that measures its own network, for goggles, a
 * comparator (usage x 15) and a Display Link ({@link KineticMonitorDisplaySource}).
 */
public class KineticMonitorBlock extends RotatedPillarKineticBlock implements IBE<KineticMonitorBlockEntity> {

    public KineticMonitorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof KineticMonitorBlockEntity be ? be.comparatorLevel() : 0;
    }

    @Override
    public Class<KineticMonitorBlockEntity> getBlockEntityClass() {
        return KineticMonitorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KineticMonitorBlockEntity> getBlockEntityType() {
        return KineticTier.KINETIC_MONITOR_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
