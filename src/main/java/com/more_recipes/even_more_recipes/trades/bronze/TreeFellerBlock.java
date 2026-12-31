package com.more_recipes.even_more_recipes.trades.bronze;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Tree Feller (chat 9): a bronze saw that faces the way the player looked when placing it and the shaft runs sideways through
 * it (so a belt or shaft can reach it from the left or right). The block entity looks at the one block in front.
 */
public class TreeFellerBlock extends HorizontalKineticBlock implements IBE<TreeFellerBlockEntity> {

    public TreeFellerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection());
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getClockWise().getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<TreeFellerBlockEntity> getBlockEntityClass() {
        return TreeFellerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TreeFellerBlockEntity> getBlockEntityType() {
        return Bronzeworks.TREE_FELLER_BE.get();
    }
}
