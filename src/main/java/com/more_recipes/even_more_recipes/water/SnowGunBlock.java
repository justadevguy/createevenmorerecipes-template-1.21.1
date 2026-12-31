package com.more_recipes.even_more_recipes.water;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

/** A device that faces the way the player who placed it looks. */
public class SnowGunBlock extends DeviceBlock<SnowGunBlockEntity> {
    public SnowGunBlock(Properties properties, Supplier<BlockEntityType<? extends SnowGunBlockEntity>> type) {
        super(properties, SnowGunBlockEntity.class, type);
        registerDefaultState(defaultBlockState().setValue(HorizontalFacingBlock.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(HorizontalFacingBlock.FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalFacingBlock.FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HorizontalFacingBlock.FACING, rotation.rotate(state.getValue(HorizontalFacingBlock.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HorizontalFacingBlock.FACING)));
    }
}
