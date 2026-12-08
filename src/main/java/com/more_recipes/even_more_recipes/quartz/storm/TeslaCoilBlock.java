package com.more_recipes.even_more_recipes.quartz.storm;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Tesla Coil: a steel casing wound with copper wire, on a shaft ({@code AXIS}). It is a consumer that needs a
 * fast shaft (64 RPM, Create's {@code FAST} level) and zaps hostile mobs around it (see {@link TeslaCoilBlockEntity}).
 */
public class TeslaCoilBlock extends RotatedPillarKineticBlock implements IBE<TeslaCoilBlockEntity> {

    public TeslaCoilBlock(Properties properties) {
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
    public IRotate.SpeedLevel getMinimumRequiredSpeedLevel() {
        return IRotate.SpeedLevel.FAST;
    }

    @Override
    public Class<TeslaCoilBlockEntity> getBlockEntityClass() {
        return TeslaCoilBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TeslaCoilBlockEntity> getBlockEntityType() {
        return QuartzStorm.TESLA_COIL_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
