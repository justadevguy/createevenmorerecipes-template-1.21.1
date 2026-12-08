package com.more_recipes.even_more_recipes.millworks.water.fountain;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Water Propeller. FACING is where it pushes; the shaft input is on the opposite face. */
public class WaterPropellerBlock extends DirectionalKineticBlock implements IBE<WaterPropellerBlockEntity> {

    public WaterPropellerBlock(Properties properties) {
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
    public Class<WaterPropellerBlockEntity> getBlockEntityClass() {
        return WaterPropellerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WaterPropellerBlockEntity> getBlockEntityType() {
        return FountainWorks.WATER_PROPELLER.type().get();
    }
}
