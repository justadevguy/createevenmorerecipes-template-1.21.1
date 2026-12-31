package com.more_recipes.even_more_recipes.travel.water;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Current Jet and Express Jet: they push boats the way they face; the shaft goes in at the back. */
public class CurrentJetBlock extends HorizontalKineticBlock implements IBE<CurrentJetBlockEntity> {

    final int range;
    final double perRpm;
    final double cap;

    public CurrentJetBlock(Properties properties, int range, double perRpm, double cap) {
        super(properties);
        this.range = range;
        this.perRpm = perRpm;
        this.cap = cap;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown())
            facing = facing.getOpposite();
        return defaultBlockState().setValue(HORIZONTAL_FACING, facing);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING).getOpposite();
    }

    @Override
    public Class<CurrentJetBlockEntity> getBlockEntityClass() {
        return CurrentJetBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CurrentJetBlockEntity> getBlockEntityType() {
        return Waterways.JET_BE.get();
    }
}
