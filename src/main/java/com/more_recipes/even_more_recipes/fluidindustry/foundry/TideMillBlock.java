package com.more_recipes.even_more_recipes.fluidindustry.foundry;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A shaft runs straight through, along the facing. */
public class TideMillBlock extends HorizontalKineticBlock implements IBE<TideMillBlockEntity> {

    public TideMillBlock(Properties properties) {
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
    public Class<TideMillBlockEntity> getBlockEntityClass() {
        return TideMillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TideMillBlockEntity> getBlockEntityType() {
        return BronzeFoundry.TIDE_MILL.type().get();
    }
}
