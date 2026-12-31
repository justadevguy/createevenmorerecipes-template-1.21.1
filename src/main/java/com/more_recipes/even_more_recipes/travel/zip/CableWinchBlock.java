package com.more_recipes.even_more_recipes.travel.zip;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Motorised Winch: beside a Cable Anchor, it hauls riders and parcels towards that anchor, even uphill. */
public class CableWinchBlock extends HorizontalKineticBlock implements IBE<CableWinchBlockEntity> {

    public CableWinchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<CableWinchBlockEntity> getBlockEntityClass() {
        return CableWinchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CableWinchBlockEntity> getBlockEntityType() {
        return Ziplines.WINCH_BE.get();
    }
}
