package com.more_recipes.even_more_recipes.bitsbobs;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Worm Drive: a shaft passes straight through, the {@code FACING} end is the worm (input) and the opposite end the
 * wheel (output), which turns {@value WormDriveBlockEntity#RATIO} times slower. It cannot be driven backwards: power
 * arriving at the wheel end jams it (see {@link WormDriveBlockEntity}).
 */
public class WormDriveBlock extends DirectionalKineticBlock implements IBE<WormDriveBlockEntity> {

    public WormDriveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(FACING).getAxis();
    }

    @Override
    public Class<WormDriveBlockEntity> getBlockEntityClass() {
        return WormDriveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WormDriveBlockEntity> getBlockEntityType() {
        return BitsDrives.WORM_DRIVE_BE.get();
    }
}
