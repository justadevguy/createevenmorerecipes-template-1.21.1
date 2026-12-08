package com.more_recipes.even_more_recipes.quartz.ender;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Ender Relay (see {@link EnderRelayBlockEntity}). FACING is the side it works on (the inventory or tank it
 * reads from or writes to); the shaft input is on the opposite face. Placed against a block it faces that block, so
 * click the chest or tank you want to serve. Wrench it to turn it.
 */
public class EnderRelayBlock extends DirectionalKineticBlock implements IBE<EnderRelayBlockEntity> {

    public EnderRelayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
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
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, EnderRelayBlockEntity::updateSignal);
    }

    @Override
    public Class<EnderRelayBlockEntity> getBlockEntityClass() {
        return EnderRelayBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EnderRelayBlockEntity> getBlockEntityType() {
        return Ender.RELAY.type().get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
