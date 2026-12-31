package com.more_recipes.even_more_recipes.travel.water;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Tow Winch: beside a Cable Anchor, it tows the boats under that cable away from the winch. */
public class TowWinchBlock extends HorizontalKineticBlock implements IBE<TowWinchBlockEntity> {

    public TowWinchBlock(Properties properties) {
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
    public Class<TowWinchBlockEntity> getBlockEntityClass() {
        return TowWinchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TowWinchBlockEntity> getBlockEntityType() {
        return Waterways.TOW_BE.get();
    }
}
