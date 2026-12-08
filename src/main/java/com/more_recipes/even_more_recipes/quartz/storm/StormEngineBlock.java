package com.more_recipes.even_more_recipes.quartz.storm;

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
 * The Storm Engine: a steel casing around a flawless Storm Quartz, on a shaft ({@code AXIS}). It draws charge from
 * Storm Collectors on any of its six sides (see {@link StormEngineBlockEntity}).
 */
public class StormEngineBlock extends RotatedPillarKineticBlock implements IBE<StormEngineBlockEntity> {

    public StormEngineBlock(Properties properties) {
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
    public Class<StormEngineBlockEntity> getBlockEntityClass() {
        return StormEngineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StormEngineBlockEntity> getBlockEntityType() {
        return QuartzStorm.STORM_ENGINE_BE.get();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
