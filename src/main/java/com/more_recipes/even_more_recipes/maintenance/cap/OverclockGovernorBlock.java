package com.more_recipes.even_more_recipes.maintenance.cap;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** Overclock Governor: a steel-cased block on a shaft ({@code AXIS}) that lifts its network's speed cap. */
public class OverclockGovernorBlock extends RotatedPillarKineticBlock implements IBE<OverclockGovernorBlockEntity> {

    private final Supplier<BlockEntityType<OverclockGovernorBlockEntity>> type;

    public OverclockGovernorBlock(Properties properties) {
        this(properties, () -> CapRaisers.GOVERNOR_BE.get());
    }

    public OverclockGovernorBlock(Properties properties, Supplier<BlockEntityType<OverclockGovernorBlockEntity>> type) {
        super(properties);
        this.type = type;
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
    public Class<OverclockGovernorBlockEntity> getBlockEntityClass() {
        return OverclockGovernorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OverclockGovernorBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
