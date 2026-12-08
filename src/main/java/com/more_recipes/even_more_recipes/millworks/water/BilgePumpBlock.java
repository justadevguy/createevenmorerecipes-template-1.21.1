package com.more_recipes.even_more_recipes.millworks.water;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Bilge Pump. FACING is the side it sucks from; the shaft input is on the opposite face. */
public class BilgePumpBlock extends DirectionalKineticBlock implements IBE<BilgePumpBlockEntity> {

    public BilgePumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        Direction preferred = getPreferredFacing(context);
        if (preferred != null && !sneaking)
            return defaultBlockState().setValue(FACING, preferred.getOpposite());
        Direction look = context.getNearestLookingDirection();
        return defaultBlockState().setValue(FACING, sneaking ? look.getOpposite() : look);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<BilgePumpBlockEntity> getBlockEntityClass() {
        return BilgePumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BilgePumpBlockEntity> getBlockEntityType() {
        return WaterWorks.BILGE_PUMP.type().get();
    }
}
