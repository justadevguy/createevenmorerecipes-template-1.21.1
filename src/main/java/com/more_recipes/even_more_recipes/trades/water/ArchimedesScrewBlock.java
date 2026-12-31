package com.more_recipes.even_more_recipes.trades.water;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Archimedes Screw (chat 7, Andesite): a kinetic water lift. A shaft through the block (the facing axis) turns it; it draws
 * water from the source (or waterlogged block) straight below and pushes it into the fluid container above.
 */
public class ArchimedesScrewBlock extends HorizontalKineticBlock implements IBE<ArchimedesScrewBlockEntity> {

    public ArchimedesScrewBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<ArchimedesScrewBlockEntity> getBlockEntityClass() {
        return ArchimedesScrewBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ArchimedesScrewBlockEntity> getBlockEntityType() {
        return Waterworks.ARCHIMEDES_SCREW_BE.get();
    }
}
